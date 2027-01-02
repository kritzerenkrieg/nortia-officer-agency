package noa;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.util.Misc;

/** Sigrid asks to command the Sunder (Obst), once per campaign (K1 to K7). */
public class OberstDialog implements InteractionDialogPlugin {
	private static final String ANSWERED = "noa_oberstAnswered";
	private static final int QUIET_CHECKS = 3;
	private static int quietChecks;
	/** She was in the fleet before the ship was, so it has just been recovered. Unknown after loading a game. */
	private static boolean shipWasMissing;

	private final FleetMemberAPI ship;
	private final boolean justRecovered;
	private InteractionDialogAPI dialog;

	private OberstDialog(FleetMemberAPI ship, boolean justRecovered) {
		this.ship = ship;
		this.justRecovered = justRecovered;
	}

	/** Called about once a second while the campaign runs. If something else is going on, it simply tries again later. */
	static void check() {
		if (Global.getSector().getPersistentData().containsKey(ANSWERED)) return;
		if (!Sigrid.isServing()) {
			shipWasMissing = false;
			quietChecks = 0;
			return;
		}
		FleetMemberAPI ship = SunderObst.inPlayerFleet();
		if (ship == null) {
			shipWasMissing = true;
			quietChecks = 0;
			return;
		}
		if (ship.getCaptain() == Sigrid.get()) { // the player thought of it first
			setAnswered();
			return;
		}
		if (isTaken(ship) || Sigrid.wantsToLeave() || !DepartureDialog.isQuiet()) {
			quietChecks = 0;
			return;
		}
		if (++quietChecks < QUIET_CHECKS) return;
		quietChecks = 0;
		Global.getSector().getCampaignUI().showInteractionDialog(new OberstDialog(ship, shipWasMissing), null);
	}

	/** For a newly loaded game. */
	static void reset() {
		quietChecks = 0;
		shipWasMissing = false;
	}

	/** While the player flies it, or it is mothballed, she waits. */
	private static boolean isTaken(FleetMemberAPI ship) {
		return ship.isFlagship() || ship.getCaptain() != null && ship.getCaptain().isPlayer() || ship.isMothballed();
	}

	private static void setAnswered() {
		Global.getSector().getPersistentData().put(ANSWERED, true);
	}

	/** The ship's captain, if it has one, gets the ship she commanded until now, if she had one (K3). */
	static void giveShip(FleetDataAPI fleet, FleetMemberAPI ship, PersonAPI sigrid) {
		FleetMemberAPI oldShip = fleet.getMemberWithCaptain(sigrid);
		PersonAPI other = ship.getCaptain();
		if (oldShip != null) oldShip.setCaptain(null);
		ship.setCaptain(sigrid);
		if (oldShip != null && other != null && !other.isDefault()) oldShip.setCaptain(other);
	}

	public void init(InteractionDialogAPI dialog) {
		this.dialog = dialog;
		dialog.getVisualPanel().showPersonInfo(Sigrid.get(), true, true);
		say(justRecovered
			? "As you recover the SDS Oberst, an incoming comm from Sigrid rings. She stands still, gazing at the recently recovered ship."
			: "An incoming comm from Sigrid rings. She stands still, gazing at the SDS Oberst.");
		say("\"SDS Oberst. I designed that ship, Captain. Replacing the energy systems with more conventional ballistics was never an "
			+ "easy feat.\"");
		say("\"I thought she was gone, like the rest of my battlegroup.\" She sighs, and the comm goes silent for a while. "
			+ "\"Let me sail her.\"");
		dialog.getOptionPanel().addOption("\"She's yours, Sigrid.\"", "yes");
		dialog.getOptionPanel().addOption("\"I have other plans for her.\"", "no");
	}

	public void optionSelected(String optionText, Object optionData) {
		if ("leave".equals(optionData)) {
			dialog.dismiss();
			return;
		}
		dialog.getTextPanel().addPara(optionText, Global.getSettings().getColor("buttonText"));
		setAnswered();
		if ("yes".equals(optionData)) {
			giveShip(Global.getSector().getPlayerFleet().getFleetData(), ship, Sigrid.get());
			say("For a moment she says nothing, then she gazes at the floor. \"This means a lot to me... just so you know.\"");
			dialog.getTextPanel().setFontSmallInsignia();
			dialog.getTextPanel().addPara("Sigrid Krieger now commands the " + ship.getShipName(),
				Misc.getPositiveHighlightColor());
			dialog.getTextPanel().setFontInsignia();
			Sigrid.gotOberst(dialog.getTextPanel());
		} else {
			say("\"I see.\" She looks at the ship a little longer, then closes the comm.");
		}
		dialog.getOptionPanel().clearOptions();
		dialog.getOptionPanel().addOption("Continue", "leave");
		dialog.getOptionPanel().setShortcut("leave", Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void say(String text) {
		dialog.getTextPanel().addPara(text);
	}

	public void optionMousedOver(String optionText, Object optionData) {
	}

	public void advance(float amount) {
	}

	public void backFromEngagement(EngagementResultAPI battleResult) {
	}

	public Object getContext() {
		return null;
	}

	public Map<String, MemoryAPI> getMemoryMap() {
		return null;
	}
}
