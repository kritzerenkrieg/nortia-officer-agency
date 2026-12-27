package noa;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.characters.SkillSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Personalities;
import com.fs.starfarer.api.impl.campaign.ids.Skills;

/** What the agency can offer, read from the game so that other mods' content is included. */
public class Catalog {
	public static final String[] PERSONALITIES = {
		Personalities.TIMID, Personalities.CAUTIOUS, Personalities.STEADY,
		Personalities.AGGRESSIVE, Personalities.RECKLESS,
	};

	/** Vanilla only offers skills of this tier to officers of level 3 and up. */
	private static final int TOP_TIER = 5;

	/** AI and alien factions: their portraits are not of people. */
	private static final Set<String> NOT_PEOPLE = new HashSet<>(List.of(
		Factions.DERELICT, Factions.REMNANTS, Factions.OMEGA, Factions.THREAT, Factions.DWELLER));

	/** Same filter as vanilla's OfficerLevelupPluginImpl, minus the top tier. */
	public static List<SkillSpecAPI> skills() {
		List<SkillSpecAPI> result = new ArrayList<>();
		for (String id : Global.getSettings().getSortedSkillIds()) {
			SkillSpecAPI s = Global.getSettings().getSkillSpec(id);
			if (s.isAptitudeEffect() || !s.isCombatOfficerSkill()) continue;
			if (s.hasTag(Skills.TAG_DEPRECATED) || s.hasTag(Skills.TAG_PLAYER_ONLY) || s.hasTag(Skills.TAG_NPC_ONLY)) continue;
			if (s.getTier() >= TOP_TIER) continue;
			result.add(s);
		}
		return result;
	}

	/** Every portrait any faction uses for people. The player faction comes first; it holds the largest set. */
	public static List<String> portraits() {
		return portraits(Gender.ANY);
	}

	/**
	 * Portraits used for one gender, or all of them for ANY. Mods add AI factions of their own; those list the same
	 * image for both genders, so an image that no faction gives to just one gender is not a person.
	 */
	private static List<String> portraits(Gender gender) {
		List<FactionAPI> factions = new ArrayList<>();
		factions.add(Global.getSector().getPlayerFaction());
		factions.addAll(Global.getSector().getAllFactions());
		Collection<String> result = new LinkedHashSet<>();
		for (FactionAPI f : factions) {
			if (NOT_PEOPLE.contains(f.getId())) continue;
			List<String> male = f.getPortraits(Gender.MALE).getItems();
			List<String> female = f.getPortraits(Gender.FEMALE).getItems();
			if (gender != Gender.FEMALE) addMissing(male, female, result);
			if (gender != Gender.MALE) addMissing(female, male, result);
		}
		return new ArrayList<>(result);
	}

	private static void addMissing(List<String> from, List<String> except, Collection<String> to) {
		for (String portrait : from) {
			if (!except.contains(portrait)) to.add(portrait);
		}
	}

	/** Null only if there are no portraits at all. */
	public static String randomPortrait(boolean female) {
		List<String> pool = portraits(female ? Gender.FEMALE : Gender.MALE);
		if (pool.isEmpty()) pool = portraits();
		return pool.isEmpty() ? null : pool.get(new Random().nextInt(pool.size()));
	}

	/** The portrait itself, or another one if the mod it came from has been removed since the order. */
	public static String usablePortrait(String portrait) {
		List<String> all = portraits();
		return all.isEmpty() || all.contains(portrait) ? portrait : all.get(0);
	}

	public static String randomName(boolean female) {
		return Global.getSector().getFaction(Factions.INDEPENDENT)
			.createRandomPerson(female ? Gender.FEMALE : Gender.MALE).getNameString();
	}
}
