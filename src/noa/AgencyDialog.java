package noa;

import java.util.Map;

import org.lwjgl.input.Keyboard;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.campaign.rules.MemKeys;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.AddRemoveCommodity;
import com.fs.starfarer.api.impl.campaign.rulecmd.EndConversation;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireAll;
import com.fs.starfarer.api.impl.campaign.rulecmd.SetStoryOption;
import com.fs.starfarer.api.util.Misc;

/** The agency's conversation: order form and payment, then signing the officer on. Gives the port dialog back on leaving. */
public class AgencyDialog implements InteractionDialogPlugin {
	private enum Option { FORM, ORDER, HIRE, TALK, BUSINESS, CONVINCE, LEAVE, CLOSE }

	private final InteractionDialogPlugin portDialog;
	private final Map<String, MemoryAPI> memoryMap;
	/** Calling Sigrid through the comm directory instead of visiting the office. */
	private final boolean viaComms;
	private InteractionDialogAPI dialog;
	/** The order being filled in, before it is paid for. */
	private Order order;

	public AgencyDialog(InteractionDialogPlugin portDialog, Map<String, MemoryAPI> memoryMap, boolean viaComms) {
		this.viaComms = viaComms;
		this.portDialog = portDialog;
		this.memoryMap = memoryMap;
	}

	public void init(InteractionDialogAPI dialog) {
		this.dialog = dialog;
		Sigrid.update();
		OpenOrder.update();
		TextPanelAPI text = dialog.getTextPanel();
		if (viaComms) {
			showAgent();
			text.addPara(Sigrid.hasJoined()
				? "John Nortia answers from Sigrid's old desk."
				: "Sigrid Krieger answers from her desk at the agency, chin propped on one glove.");
		} else {
			dialog.getVisualPanel().saveCurrentVisual();
			if (Sigrid.hasJoined()) {
				showAgent(); // the office picture shows Sigrid
			} else {
				dialog.getVisualPanel().showImagePortion("illustrations", "noa_agency", 480, 300, 0, 0, 480, 300);
			}
			text.addPara("You visit the office in the port. As you enter the lobby, a showcase of service records and photos of "
				+ "fleet officers floods the walls. You enter the room, and inside " + (Sigrid.hasJoined()
				? "sits John Nortia, running the place since Sigrid left with you." : "awaits Sigrid Krieger, who runs the place."));
		}
		if (Sigrid.firstMeetingWithJohn()) {
			text.addPara("\"Yeah, ever since Sigrid left, I took her place. Thanks, I had to work overtime for that,\" he says, and taps "
				+ "the nameplate on the desk: John Nortia. \"And don't even ask about my name.\"");
		} else if (Sigrid.firstMeeting()) {
			text.addPara("\"Sigrid Krieger. I run this agency,\" she says, and looks you over. \"And you must be Captain " + playerName() + ".\"");
		}
		if (!OpenOrder.exists() && viaComms) {
			text.addPara("\"Captain. Looking for an officer?\" says " + speaker() + ".");
		} else if (!OpenOrder.exists()) {
			text.addPara("\"Captain. Tell me what you need and I'll find you the officer,\" says " + speaker()
				+ ", sliding a datapad across the desk. \"Payment up front, and give me %s to find them.\"",
				Misc.getHighlightColor(), Timing.days(Settings.contactAfterDays()));
		} else if (OpenOrder.status() == Timing.Status.WAITING) {
			text.addPara("\"Still looking, Captain. Good people take time" + german(", ja?", ",") + "\" says " + speaker()
				+ ". \"I'll contact you in about %s.\"", Misc.getHighlightColor(), Timing.days(OpenOrder.daysLeft()));
		} else {
			Order ready = OpenOrder.get();
			text.addPara("\"" + german("Ah, Captain " + playerName().replace("%", "%%"), "Captain") + ". %s is ready to ship out,\" says " + speaker() + ". \"The offer stands for another %s.\"",
				Misc.getHighlightColor(), ready.name.trim(), Timing.days(OpenOrder.daysLeft()));
			if (OfficerBuilder.atOfficerCap()) sayAtCap();
		}
		if (viaComms) { // whatever the state of the order
			text.addPara("\"I don't do business over comms" + german(", verstanden? ", ". ") + "Orders, sign-ons, anything else: %s.\"",
				Misc.getHighlightColor(), "meet me at the agency in person");
		}
		showOptions();
	}

	public void optionSelected(String optionText, Object optionData) {
		if (optionText != null) dialog.addOptionSelectedText(optionData);
		if (optionData != Option.LEAVE && optionData != Option.CLOSE) showAgent();
		if (optionData == Option.FORM) {
			if (order == null) order = CounterPanel.newOrder();
			CounterPanel panel = new CounterPanel(order, this::formSigned);
			dialog.showCustomDialog(CounterPanel.WIDTH, CounterPanel.HEIGHT, panel);
		} else if (optionData == Option.ORDER) {
			placeOrder();
		} else if (optionData == Option.HIRE) {
			hire();
		} else if (optionData == Option.TALK) {
			talk();
		} else if (optionData instanceof SigridStory) {
			tell((SigridStory) optionData);
		} else if (optionData == Option.BUSINESS) {
			showOptions();
		} else if (optionData == Option.CONVINCE) {
			convince();
		} else if (optionData == Option.CLOSE) {
			closePort();
		} else if (optionData == Option.LEAVE) {
			leave();
		}
	}

	private void formSigned(Order signed) {
		order = signed;
		String problem = order.problem();
		if (problem != null) {
			dialog.getTextPanel().addPara("\"Not quite finished,\" " + speaker() + " says. \"" + problem + "\"");
		} else {
			String unspecified = order.unspecifiedSkillsNote();
			if (unspecified != null) dialog.getTextPanel().addPara(unspecified, Misc.getHighlightColor());
			dialog.getTextPanel().addPara(speaker() + " reads the form back: level " + order.getLevel() + ", name of "
				+ "%s. \"That comes to %s, in advance. Once I contact you, you have %s to come and sign them on. After that "
				+ "they're gone, and so is the fee.\"", Misc.getHighlightColor(), order.name.trim(),
				Misc.getDGSCredits(Settings.price(order)), Timing.days(Settings.offerLastsDays()));
			if (OfficerBuilder.atOfficerCap()) sayAtCap();
		}
		showOptions();
	}

	private void placeOrder() {
		if (!OpenOrder.exists() && order != null && order.problem() == null && OfficerBuilder.canAfford(order)) {
			AddRemoveCommodity.addCreditsLossText(Settings.price(order), dialog.getTextPanel());
			OpenOrder.place(order, dialog.getTextPanel());
			dialog.getTextPanel().addPara("\"" + german("Danke", "A pleasure") + ", Captain. You'll hear from me in %s.\"", Misc.getHighlightColor(),
				Timing.days(Settings.contactAfterDays()));
			order = null;
		}
		showOptions();
	}

	private void hire() {
		if (!canSignOn()) {
			showOptions();
			return;
		}
		Order ready = OpenOrder.get();
		TextPanelAPI text = dialog.getTextPanel();
		PersonAPI officer;
		try {
			officer = OfficerBuilder.hire(ready);
		} catch (RuntimeException e) {
			Global.getLogger(AgencyDialog.class).error("Hiring failed", e);
			text.addPara("\"The records office rejected the file,\" " + speaker() + " says. \"Your order stays open.\" "
				+ "(Nortia Officer Agency error: see starsector.log.)", Misc.getNegativeHighlightColor());
			showOptions();
			return;
		}
		AddRemoveCommodity.addOfficerGainText(officer, text);
		if (ready.personality == null) {
			text.addPara("\"You left the personality open, so here's what you get: %s.\"", Misc.getHighlightColor(),
				Misc.lcFirst(officer.getPersonalityAPI().getDisplayName()));
		}
		text.addSkillPanel(officer, false);
		Sigrid.contractEnded(true, text);
		showOptions();
	}

	private boolean canSignOn() {
		return OpenOrder.exists() && OpenOrder.status() == Timing.Status.READY && !OfficerBuilder.atOfficerCap();
	}

	private void sayAtCap() {
		dialog.getTextPanel().addPara("\"Your fleet has all the officers it can take, Captain. Return when you have space for one.\"");
	}

	private void showOptions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();
		if (viaComms) {
			// a call is only for talking: everything else is done at the office (E1)
		} else if (!OpenOrder.exists()) {
			options.addOption(order == null ? "Fill in an order form" : "Change the order", Option.FORM);
			if (order != null) {
				options.addOption("Pay and place the order (" + Misc.getDGSCredits(Settings.price(order)) + ")", Option.ORDER);
				String why = order.problem();
				if (why == null && !OfficerBuilder.canAfford(order)) why = "You don't have enough credits.";
				if (why != null) {
					options.setEnabled(Option.ORDER, false);
					options.setTooltip(Option.ORDER, why);
				}
			}
		} else if (OpenOrder.status() == Timing.Status.READY) {
			options.addOption("Sign on " + OpenOrder.get().name.trim(), Option.HIRE);
			if (!canSignOn()) {
				options.setEnabled(Option.HIRE, false);
				options.setTooltip(Option.HIRE, "Your fleet is at its officer limit.");
			}
		}
		if (!viaComms && Sigrid.trustsPlayer() && !Sigrid.hasToldEverything()) {
			options.addOption(Sigrid.hasTalked() ? "Ask Sigrid more about her past" : SigridStory.FIRST_QUESTION, Option.TALK);
		}
		addConvinceOption(options);
		options.addOption(viaComms ? "Cut the comm link" : "Leave", Option.LEAVE);
		options.setShortcut(Option.LEAVE, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private static String speaker() {
		return Sigrid.agent().getName().getFirst();
	}

	private static String playerName() {
		return Global.getSector().getPlayerPerson().getNameString();
	}

	/** Sigrid's light German touch (E10); John speaks plain English. */
	private static String german(String sigrid, String john) {
		return Sigrid.hasJoined() ? john : sigrid;
	}

	private void showAgent() {
		dialog.getVisualPanel().showPersonInfo(Sigrid.agent(), true, true);
	}

	private void talk() {
		TextPanelAPI text = dialog.getTextPanel();
		if (Sigrid.firstTalk()) {
			for (String para : SigridStory.OPENING) text.addPara(para);
		} else {
			text.addPara(SigridStory.RESUMED);
		}
		showQuestions();
	}

	private void tell(SigridStory topic) {
		TextPanelAPI text = dialog.getTextPanel();
		for (String para : topic.answer) text.addPara(para);
		Sigrid.setTold(topic);
		if (Sigrid.hasToldEverything()) text.addPara(SigridStory.ALL_TOLD);
		showQuestions();
	}

	/** The questions not asked yet; once all are answered, the chance to recruit her. */
	private void showQuestions() {
		OptionPanelAPI options = dialog.getOptionPanel();
		options.clearOptions();
		for (SigridStory topic : SigridStory.values()) {
			if (!Sigrid.hasTold(topic)) options.addOption(topic.question, topic);
		}
		addConvinceOption(options);
		options.addOption("Return to business", Option.BUSINESS);
		options.setShortcut(Option.BUSINESS, Keyboard.KEY_ESCAPE, false, false, false, true);
	}

	private void addConvinceOption(OptionPanelAPI options) {
		if (viaComms || !Sigrid.canBeConvinced()) return;
		options.addOption("Convince Sigrid to join your fleet", Option.CONVINCE);
		SetStoryOption.set(dialog, Sigrid.storyPoints(), Option.CONVINCE, "convinceOfficer",
			"ui_char_spent_story_point_leadership", "Convinced Sigrid Krieger to join the fleet");
		if (Sigrid.independentsAreHostile()) {
			options.setEnabled(Option.CONVINCE, false);
			options.setTooltip(Option.CONVINCE, "Sigrid won't serve with you while the independents are hostile to you.");
		} else if (OfficerBuilder.atOfficerCap()) {
			options.setEnabled(Option.CONVINCE, false);
			options.setTooltip(Option.CONVINCE, "Your fleet is at its officer limit.");
		}
	}

	/** Runs after the game has taken the story points. */
	private void convince() {
		TextPanelAPI text = dialog.getTextPanel();
		if (Sigrid.canBeConvinced() && !Sigrid.independentsAreHostile() && !OfficerBuilder.atOfficerCap()) {
			try {
				PersonAPI officer = Sigrid.join();
				text.addPara("You offer her a place in the fleet. You tell her there's a bridge waiting, and a crew ready to fight under any conditions.");
				text.addPara("Sigrid is quiet for a while. \"I've spent years gathering good officers,\" she says. "
					+ "\"It took me this long to find one good fleet.\" She stands, straightens her coat, and for a moment "
					+ "you see the Wolf of Askonia. \"Sehr gerne, Captain.\" She shakes your hand, firmly.");
				AddRemoveCommodity.addOfficerGainText(officer, text);
				text.addSkillPanel(officer, false);
				OptionPanelAPI options = dialog.getOptionPanel();
				options.clearOptions();
				options.addOption("Return to your fleet with Sigrid", Option.CLOSE);
				options.setShortcut(Option.CLOSE, Keyboard.KEY_ESCAPE, false, false, false, true);
				return;
			} catch (RuntimeException e) {
				Global.getLogger(AgencyDialog.class).error("Sigrid could not join", e);
				Global.getSector().getPlayerStats().addStoryPoints(Sigrid.storyPoints(), text, false);
				text.addPara("Something went wrong and your story points were returned. (Nortia Officer Agency error: see "
					+ "starsector.log.)", Misc.getNegativeHighlightColor());
			}
		}
		showOptions();
	}

	/** Closes the whole port menu, so that John Nortia is first met on the next visit (E7). */
	private void closePort() {
		dialog.setPlugin(portDialog);
		dialog.dismiss();
	}

	private void leave() {
		dialog.getOptionPanel().clearOptions();
		dialog.setPlugin(portDialog);
		if (viaComms) {
			dialog.getTextPanel().addPara("You cut the comm link.");
			new EndConversation().execute(null, dialog, Misc.tokenize("NO_CONTINUE"), portDialog.getMemoryMap());
			return;
		}
		dialog.getVisualPanel().restoreSavedVisual();
		memoryMap.get(MemKeys.LOCAL).set("$menuState", "main", 0);
		FireAll.fire(null, dialog, memoryMap, "PopulateOptions");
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
		return memoryMap;
	}
}
