package noa;

import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.CoreReputationPlugin.CustomRepImpact;
import com.fs.starfarer.api.impl.campaign.CoreReputationPlugin.RepActionEnvelope;
import com.fs.starfarer.api.impl.campaign.CoreReputationPlugin.RepActions;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.ids.Personalities;
import com.fs.starfarer.api.impl.campaign.ids.Ranks;
import com.fs.starfarer.api.impl.campaign.ids.Skills;
import com.fs.starfarer.api.plugins.OfficerLevelupPlugin;

import noa.skills.Vernichterin;
import noa.skills.Wolfstaffel;

/**
 * Sigrid Krieger, who runs the agency, and John Nortia, who takes over if she joins the player's fleet: the comm
 * directory entry, their opinion of the player, and Sigrid joining. Both are saved as ordinary game people, so the
 * save still loads without the mod.
 */
public class Sigrid {
	static final String ID = "noa_sigrid";
	private static final String PERSON = "noa_sigridPerson";
	private static final String VOICED = "$noa_voiced";
	private static final String MET = "$noa_metPlayer";
	private static final String TALKED = "$noa_talked";
	private static final String TOLD = "$noa_told_";
	private static final String JOHN_ID = "noa_john";
	private static final String JOHN_PERSON = "noa_johnPerson";
	private static final String JOHN_MET = "$noa_met";
	private static final String JOHN_PORTRAIT = "graphics/portraits/portrait43.png";
	private static final String JOINED = "noa_sigridJoined";
	/** In the save she wears a portrait from the base game, because a missing image could break it. */
	private static final String SAVED_PORTRAIT = "graphics/portraits/portrait_mercenary01.png";
	private static final float REP_PER_CONTRACT = 0.1f; // 10 points
	private static final float REP_FOR_OBERST = 0.2f; // 20 points
	private static final int REP_TO_JOIN = 50;
	private static final String[] ELITE_SKILLS = { Skills.SYSTEMS_EXPERTISE, Skills.HELMSMANSHIP, Skills.TARGET_ANALYSIS,
		Skills.COMBAT_ENDURANCE };
	private static final String[] BASIC_SKILLS = { Skills.BALLISTIC_MASTERY };
	private static final String[] UNIQUE_SKILLS = { Wolfstaffel.ID, Vernichterin.ID };
	private static final int LEVEL = ELITE_SKILLS.length + BASIC_SKILLS.length + UNIQUE_SKILLS.length;

	private static Map<String, Object> saved() {
		return Global.getSector().getPersistentData();
	}

	public static PersonAPI get() {
		PersonAPI person = (PersonAPI) saved().get(PERSON);
		if (person == null) {
			person = create(ID, "Sigrid", "Krieger", FullName.Gender.FEMALE, portrait());
			saved().put(PERSON, person);
		}
		return person;
	}

	private static PersonAPI john() {
		PersonAPI person = (PersonAPI) saved().get(JOHN_PERSON);
		if (person == null) {
			person = create(JOHN_ID, "John", "Nortia", FullName.Gender.ANY, JOHN_PORTRAIT);
			saved().put(JOHN_PERSON, person);
		}
		return person;
	}

	private static PersonAPI create(String id, String first, String last, FullName.Gender gender, String portrait) {
		PersonAPI person = Global.getFactory().createPerson();
		person.setId(id);
		person.setName(new FullName(first, last, gender));
		person.setGender(gender);
		person.setFaction(Factions.INDEPENDENT);
		person.setRankId(Ranks.AGENT);
		person.setPostId(Ranks.POST_AGENT);
		person.setPortraitSprite(portrait);
		return person;
	}

	/** True only the first time it is asked after John has taken over. */
	public static boolean firstMeetingWithJohn() {
		if (!hasJoined() || john().getMemoryWithoutUpdate().getBoolean(JOHN_MET)) return false;
		john().getMemoryWithoutUpdate().set(JOHN_MET, true);
		return true;
	}

	/** True only the first time it is asked. In older saves, a player she already knows is not greeted as a stranger. */
	public static boolean firstMeeting() {
		if (hasJoined() || get().getMemoryWithoutUpdate().getBoolean(MET)) return false;
		get().getMemoryWithoutUpdate().set(MET, true);
		return !OpenOrder.exists() && !hasTalked() && get().getRelToPlayer().getRepInt() == 0;
	}

	/** Whoever runs the agency now: Sigrid, or John once she has joined the player's fleet. */
	public static PersonAPI agent() {
		return hasJoined() ? john() : get();
	}

	private static String portrait() {
		return Global.getSettings().getSpriteName("noa_portraits", "sigrid");
	}

	/** True while she serves in the player's fleet and John runs the agency. */
	public static boolean hasJoined() {
		return Boolean.TRUE.equals(saved().get(JOINED));
	}

	/** Sends her back to the agency if she was dismissed, and keeps the comm directory in step with who runs it. */
	public static void update() {
		if (saved().containsKey(PERSON)) {
			boolean inFleet = isInPlayerFleet();
			if (hasJoined() && !inFleet && !isInAnotherFleet()) {
				returnToAgency();
				Global.getSector().getCampaignUI().addMessage("Sigrid Krieger has returned to her agency on Nortia.");
			} else if (!hasJoined() && inFleet) {
				saved().put(JOINED, true); // back in the fleet without going through join()
			}
			if (inFleet) giveVoice();
		}
		updateListing();
	}

	/** Her Combat Chatter character. Set once, so that a voice the player picks for her later is kept. */
	private static void giveVoice() {
		if (!ChatterBridge.isEnabled() || get().getMemoryWithoutUpdate().getBoolean(VOICED)) return;
		ChatterBridge.assign(get(), ID);
		get().getMemoryWithoutUpdate().set(VOICED, true);
	}

	private static boolean isInPlayerFleet() {
		return Global.getSector().getPlayerFleet().getFleetData().getOfficerData(get()) != null;
	}

	private static void returnToAgency() {
		saved().remove(JOINED);
		get().setRankId(Ranks.AGENT);
		get().setPostId(Ranks.POST_AGENT);
	}

	public static boolean independentsAreHostile() {
		return Global.getSector().getPlayerFaction().isHostileTo(Factions.INDEPENDENT);
	}

	/** In the player's own fleet, not lent to another one. */
	static boolean isServing() {
		return hasJoined() && isInPlayerFleet();
	}

	static boolean wantsToLeave() {
		return isServing() && independentsAreHostile() && Settings.sigridDignity();
	}

	/** Takes her off her ship and out of the fleet, the way the game does when an officer quits. */
	static void leaveFleet() {
		FleetDataAPI fleet = Global.getSector().getPlayerFleet().getFleetData();
		FleetMemberAPI ship = fleet.getMemberWithCaptain(get());
		if (ship != null) ship.setCaptain(null);
		fleet.removeOfficer(get());
		returnToAgency();
		updateListing();
	}

	/** Other mods can move officers into separate fleets, which isn't a dismissal. */
	private static boolean isInAnotherFleet() {
		for (LocationAPI location : Global.getSector().getAllLocations()) {
			for (CampaignFleetAPI fleet : location.getFleets()) {
				if (fleet.getFleetData().getOfficerData(get()) != null || fleet.getCommander() == get()) return true;
			}
		}
		return false;
	}

	private static void updateListing() {
		MarketAPI nortia = Global.getSector().getEconomy().getMarket("nortia");
		if (nortia == null || nortia.getCommDirectory() == null) return;
		if (nortia.getCommDirectory().getEntryForPerson(agent().getId()) == null) nortia.getCommDirectory().addPerson(agent());
		PersonAPI away = hasJoined() ? get() : (PersonAPI) saved().get(JOHN_PERSON);
		if (away != null && nortia.getCommDirectory().getEntryForPerson(away.getId()) != null) {
			nortia.getCommDirectory().removePerson(away);
		}
	}

	public static void beforeSave() {
		if (!saved().containsKey(PERSON)) return;
		get().setPortraitSprite(SAVED_PORTRAIT);
		useUniqueSkills(false);
	}

	public static void afterSaveOrLoad() {
		if (!saved().containsKey(PERSON)) return;
		get().setPortraitSprite(portrait());
		useUniqueSkills(true);
	}

	/**
	 * The game can't load a save with a skill it doesn't know, so in the save she has two base game skills instead of
	 * her unique ones (I5). They are the two she had before 0.9.0, so an older save gets the new skills the same way (I4).
	 */
	private static void useUniqueSkills(boolean unique) {
		MutableCharacterStatsAPI stats = get().getStats();
		if (stats.getLevel() < LEVEL) return; // she has never joined
		for (String id : UNIQUE_SKILLS) stats.setSkillLevel(id, unique ? 1 : 0);
		stats.setSkillLevel(Skills.IMPACT_MITIGATION, unique ? 0 : 2);
		stats.setSkillLevel(Skills.FIELD_MODULATION, unique ? 0 : 1);
		// keeps the game from treating her as over the usual limits of level 5 and 1 elite skill
		get().getMemoryWithoutUpdate().set(MemFlags.OFFICER_MAX_LEVEL, LEVEL);
		get().getMemoryWithoutUpdate().set(MemFlags.OFFICER_MAX_ELITE_SKILLS, ELITE_SKILLS.length + (unique ? 0 : 1));
	}

	/** From 50 points on, contracts no longer raise Sigrid's opinion (E2). John's has no such limit. */
	public static void contractEnded(boolean success, TextPanelAPI text) {
		if (success && agent() == get() && get().getRelToPlayer().getRepInt() >= REP_TO_JOIN) return;
		adjustReputation(agent(), success ? REP_PER_CONTRACT : -REP_PER_CONTRACT, text);
	}

	/** For giving her the Sunder (Obst) (K7). */
	static void gotOberst(TextPanelAPI text) {
		adjustReputation(get(), REP_FOR_OBERST, text);
	}

	/** Reported in the dialog's text, or as a campaign message when text is null. */
	private static void adjustReputation(PersonAPI person, float delta, TextPanelAPI text) {
		CustomRepImpact impact = new CustomRepImpact();
		impact.delta = delta;
		Global.getSector().adjustPlayerReputation(new RepActionEnvelope(RepActions.CUSTOM, impact, null, text, true), person);
	}

	/** At this point she is willing to talk about her past. */
	public static boolean trustsPlayer() {
		return !hasJoined() && get().getRelToPlayer().getRepInt() >= REP_TO_JOIN;
	}

	public static boolean canBeConvinced() {
		return trustsPlayer() && hasToldEverything();
	}

	static boolean hasTold(SigridStory topic) {
		return get().getMemoryWithoutUpdate().getBoolean(TOLD + topic.name());
	}

	static void setTold(SigridStory topic) {
		get().getMemoryWithoutUpdate().set(TOLD + topic.name(), true);
	}

	static boolean hasToldEverything() {
		for (SigridStory topic : SigridStory.values()) {
			if (!hasTold(topic)) return false;
		}
		return true;
	}

	/** True only the first time it is asked. */
	static boolean firstTalk() {
		if (get().getMemoryWithoutUpdate().getBoolean(TALKED)) return false;
		get().getMemoryWithoutUpdate().set(TALKED, true);
		return true;
	}

	static boolean hasTalked() {
		return get().getMemoryWithoutUpdate().getBoolean(TALKED);
	}

	public static int storyPoints() {
		return Global.getSettings().getInt("noa_sigridStoryPoints");
	}

	/** Level 7, like the best officers found in sleeper pods, with 4 elite skills and 2 only she has (E4). */
	public static PersonAPI join() {
		PersonAPI person = get();
		MutableCharacterStatsAPI stats = person.getStats();
		if (stats.getLevel() < LEVEL) { // if she has served before, she keeps her skills as they were
			OfficerLevelupPlugin plugin = (OfficerLevelupPlugin) Global.getSettings().getPlugin("officerLevelUp");
			stats.setLevel(LEVEL);
			stats.setXP(plugin.getXPForLevel(LEVEL));
			for (String id : ELITE_SKILLS) stats.setSkillLevel(id, 2);
			for (String id : BASIC_SKILLS) stats.setSkillLevel(id, 1);
		}
		useUniqueSkills(true);
		person.setRankId(Ranks.SPACE_CAPTAIN);
		person.setPostId(Ranks.POST_OFFICER);
		person.setPersonality(Personalities.AGGRESSIVE);
		person.getMemoryWithoutUpdate().set(MemFlags.EXCEPTIONAL_SLEEPER_POD_OFFICER, true);

		Global.getSector().getPlayerFleet().getFleetData().addOfficer(person);
		saved().put(JOINED, true);
		giveVoice();
		updateListing();
		return person;
	}
}
