package noa;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.impl.campaign.LeashScript;
import com.fs.starfarer.api.impl.campaign.rulecmd.AddRemoveCommodity;

/** Sigrid leaves the fleet because the independents have become hostile to the player (E9). */
public class DepartureDialog implements InteractionDialogPlugin {
	/** Seconds without anything else going on before the popup may open. */
	private static final int QUIET_CHECKS = 3;
	private static int quietChecks;

	private InteractionDialogAPI dialog;

	/** Called about once a second while the campaign runs. If something else is going on, it simply tries again later. */
	static void check() {
		if (!Sigrid.wantsToLeave() || !isQuiet()) {
			quietChecks = 0;
			return;
		}
		if (++quietChecks < QUIET_CHECKS) return;
		quietChecks = 0;
		// returns false if another dialog got there first; she only leaves once this one is open
		Global.getSector().getCampaignUI().showInteractionDialog(new DepartureDialog(), null);
	}

	/** For a newly loaded game. */
	static void reset() {
		quietChecks = 0;
	}

	private static boolean isQuiet() {
		CampaignUIAPI ui = Global.getSector().getCampaignUI();
		if (ui.isShowingDialog() || ui.isShowingMenu() || ui.getCurrentCoreTab() != null) return false;
		if (Global.getSector().isPaused() || Global.getSector().isInFastAdvance()) return false;
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (!fleet.isValidPlayerFleet() || fleet.getBattle() != null || fleet.isInHyperspaceTransition()) return false;
		// a timed wait, such as a customs inspection, is cancelled when any other dialog opens
		for (EveryFrameScript script : Global.getSector().getScripts()) {
			if (script instanceof LeashScript && !script.isDone()) return false;
		}
		return true;
	}

	public void init(InteractionDialogAPI dialog) {
		this.dialog = dialog;
		PersonAPI sigrid = Sigrid.get();
		TextPanelAPI text = dialog.getTextPanel();
		dialog.getVisualPanel().showPersonInfo(sigrid, true, true);
		text.addPara("Sigrid Krieger is waiting in front of a shuttle with a packed bag.");
		text.addPara("\"The independents took me in, Captain. I won't fight them. I'm going back to Nortia. Make peace with them, "
			+ "and we'll talk. Auf Wiedersehen.\"");
		Sigrid.leaveFleet();
		AddRemoveCommodity.addOfficerLossText(sigrid, text);
		dialog.getOptionPanel().addOption("Let her go", "leave");
		dialog.getOptionPanel().setShortcut("leave", Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	public void optionSelected(String optionText, Object optionData) {
		dialog.dismiss();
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
