package noa;

import java.util.HashMap;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.util.Misc;

/**
 * The one order the player can have open (D4). Saved as a map of plain values, never as a mod class,
 * so the mod can be removed from a save.
 */
public class OpenOrder {
	private static final String KEY = "noa_openOrder";
	private static final String PLACED = "placedAt";
	private static final String CONTACTED = "contacted";
	private static final String IMPORTANT = "intelImportant";

	@SuppressWarnings("unchecked")
	private static Map<String, Object> data() {
		return (Map<String, Object>) Global.getSector().getPersistentData().get(KEY);
	}

	public static boolean exists() {
		return data() != null;
	}

	/** Takes payment, starts the clock and adds the intel entry, which is also noted in the dialog's text. */
	public static void place(Order order, TextPanelAPI text) {
		Map<String, Object> data = new HashMap<>(order.toMap());
		data.put(PLACED, Global.getSector().getClock().getTimestamp());
		Global.getSector().getPlayerFleet().getCargo().getCredits().subtract(order.price());
		Global.getSector().getPersistentData().put(KEY, data);
		Global.getSector().getIntelManager().addIntel(new OrderIntel(), false, text);
	}

	public static Order get() {
		return Order.fromMap(data());
	}

	public static int contactAfterDays() {
		return Global.getSettings().getInt("noa_contactAfterDays");
	}

	private static float daysSinceOrder() {
		return Global.getSector().getClock().getElapsedDaysSince((Long) data().get(PLACED));
	}

	public static Timing.Status status() {
		return Timing.status(daysSinceOrder(), contactAfterDays());
	}

	public static int daysLeft() {
		return Timing.daysLeft(daysSinceOrder(), contactAfterDays());
	}

	/** Moves the order along: contacts the player when the officer is ready, closes the order when the offer runs out. */
	public static void update() {
		if (!exists()) return;
		Timing.Status status = status();
		if (status == Timing.Status.READY && !data().containsKey(CONTACTED)) {
			data().put(CONTACTED, true);
			restoreIntel(); // in case the entry is missing
			OrderIntel intel = (OrderIntel) Global.getSector().getIntelManager().getFirstIntel(OrderIntel.class);
			intel.setNew(true);
			intel.sendUpdateIfPlayerHasIntel(CONTACTED, false);
		} else if (status == Timing.Status.EXPIRED) {
			String name = get().name.trim();
			close();
			Global.getSector().getCampaignUI().addMessage("Nortia Officer Agency: the offer for " + name
				+ " has expired.", Misc.getNegativeHighlightColor());
			Sigrid.contractEnded(false, null);
		}
	}

	public static void close() {
		hideIntel();
		Global.getSector().getPersistentData().remove(KEY);
	}

	/** Takes the intel entry out of the game before saving, so no mod class ends up in the save. */
	public static void hideIntel() {
		OrderIntel intel = (OrderIntel) Global.getSector().getIntelManager().getFirstIntel(OrderIntel.class);
		if (intel == null) return;
		if (exists()) data().put(IMPORTANT, intel.isImportant());
		Global.getSector().getIntelManager().removeIntel(intel);
	}

	/** Puts the entry back after saving or loading, without a new message. */
	public static void restoreIntel() {
		if (!exists() || status() == Timing.Status.EXPIRED) return;
		if (Global.getSector().getIntelManager().hasIntelOfClass(OrderIntel.class)) return;
		OrderIntel intel = new OrderIntel();
		Global.getSector().getIntelManager().addIntel(intel, true);
		intel.setNew(false);
		intel.setImportant(Boolean.TRUE.equals(data().get(IMPORTANT)));
	}
}
