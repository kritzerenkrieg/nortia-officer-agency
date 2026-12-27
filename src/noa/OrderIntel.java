package noa;

import java.awt.Color;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

/** Tracks the open order from payment to sign-on. Holds no state of its own; everything comes from OpenOrder. */
public class OrderIntel extends BaseIntelPlugin {
	@Override
	protected String getName() {
		return "Nortia Officer Agency: " + (waiting() ? "Officer on Order" : "Officer Ready");
	}

	private static boolean waiting() {
		return OpenOrder.exists() && OpenOrder.status() == Timing.Status.WAITING;
	}

	@Override
	protected void addBulletPoints(TooltipMakerAPI info, ListInfoMode mode, boolean isUpdate, Color tc, float initPad) {
		if (!OpenOrder.exists()) return;
		Order order = OpenOrder.get();
		info.addPara("%s, level %s", initPad, tc, Misc.getHighlightColor(), order.name.trim(), "" + order.getLevel());
		info.addPara(waiting() ? "%s until the agency contacts you" : "%s left to sign them on at Nortia", 3f, tc, Misc.getHighlightColor(), Timing.days(OpenOrder.daysLeft()));
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		if (!OpenOrder.exists()) return;
		Order order = OpenOrder.get();
		info.addImage(getIcon(), width, 128, 10f);
		info.addPara(waiting()
			? "You have paid the agency on Nortia for an officer. They will contact you once the officer is ready."
			: "The agency on Nortia has found the officer you ordered. They are paid for and waiting for you to "
				+ "sign them on in person.", 10f);
		addBulletPoints(info, ListInfoMode.IN_DESC);
		info.addPara("If you don't return in time, the officer takes another contract and the fee is not refunded.", 10f);
		if (OfficerBuilder.atOfficerCap()) {
			info.addPara("Your fleet is at its officer limit. You will need a free berth.", Misc.getNegativeHighlightColor(), 10f);
		}
	}

	@Override
	public String getIcon() {
		return OpenOrder.exists() ? Catalog.usablePortrait(OpenOrder.get().portrait) : super.getIcon();
	}

	@Override
	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
		tags.add(Tags.INTEL_ACCEPTED);
		return tags;
	}

	@Override
	public SectorEntityToken getMapLocation(SectorMapAPI map) {
		MarketAPI nortia = Global.getSector().getEconomy().getMarket("nortia");
		return nortia == null ? null : nortia.getPrimaryEntity();
	}
}
