package noa;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.characters.SkillSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Ranks;
import com.fs.starfarer.api.plugins.OfficerLevelupPlugin;
import com.fs.starfarer.api.util.Misc;

/** Turns a complete order into an officer in the player's fleet. */
public class OfficerBuilder {
	public static final String MEM_LEVEL = "$noa_boughtLevel";
	public static final String MEM_PORTRAIT = "$noa_portrait";
	public static final String MEM_GENDER = "$noa_gender";
	public static final String MEM_PERSONALITY = "$noa_personality";
	public static final String MEM_CHATTER = "$noa_chatter";

	/** Same check as vanilla hiring: mercenaries don't count. */
	public static boolean atOfficerCap() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		return Misc.getNumNonMercOfficers(fleet) >= Misc.getMaxOfficers(fleet);
	}

	public static boolean canAfford(Order order) {
		return Global.getSector().getPlayerFleet().getCargo().getCredits().get() >= Settings.price(order);
	}

	/** The order is already paid for (D3). It is only closed once the officer has joined, so a failure never loses it. */
	public static PersonAPI hire(Order order) {
		PersonAPI person = build(order);
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		fleet.getFleetData().addOfficer(person);
		ChatterBridge.assign(person, order.chatter);
		OpenOrder.close();
		return person;
	}

	private static PersonAPI build(Order order) {
		Random random = new Random();
		String portrait = Catalog.usablePortrait(order.portrait);
		Gender gender = order.female ? Gender.FEMALE : Gender.MALE;
		String[] name = order.splitName();
		String personality = order.personality != null ? order.personality
			: Catalog.PERSONALITIES[random.nextInt(Catalog.PERSONALITIES.length)];

		PersonAPI person = Global.getSector().getFaction(Factions.INDEPENDENT).createRandomPerson(gender);
		person.setName(new FullName(name[0], name[1], gender));
		person.setGender(gender);
		person.setPortraitSprite(portrait);
		person.setPersonality(personality);
		person.setRankId(Ranks.SPACE_LIEUTENANT);
		person.setPostId(Ranks.POST_OFFICER);
		List<String> pool = new ArrayList<>();
		for (SkillSpecAPI s : Catalog.skills()) pool.add(s.getId());
		order.fillSkills(pool, random);
		train(person, order.getSkills(), order.getLevel(), random);

		person.getMemoryWithoutUpdate().set(MEM_LEVEL, order.getLevel());
		person.getMemoryWithoutUpdate().set(MEM_PORTRAIT, portrait);
		person.getMemoryWithoutUpdate().set(MEM_GENDER, gender.name());
		person.getMemoryWithoutUpdate().set(MEM_PERSONALITY, personality);
		if (order.chatter != null) person.getMemoryWithoutUpdate().set(MEM_CHATTER, order.chatter);
		return person;
	}

	/** Follows vanilla's OfficerManagerEvent.createOfficer: level 1 comes with a skill, each level-up adds one. */
	private static void train(PersonAPI person, List<String> skills, int level, Random random) {
		if (skills.size() != level) throw new IllegalStateException("Not enough officer skills available: " + skills);
		OfficerLevelupPlugin plugin = (OfficerLevelupPlugin) Global.getSettings().getPlugin("officerLevelUp");
		person.getStats().setSkipRefresh(true);
		person.getStats().increaseSkill(skills.get(0));
		OfficerDataAPI data = Global.getFactory().createOfficerData(person);
		data.addXP(plugin.getXPForLevel(level), null, false);
		for (int i = 1; i < level; i++) data.levelUp(skills.get(i), random);
		person.getStats().setSkipRefresh(false);
		person.getStats().refreshCharacterStatsEffects();

		boolean ok = person.getStats().getLevel() == level;
		for (String id : skills) ok &= person.getStats().getSkillLevel(id) == 1f;
		if (!ok) throw new IllegalStateException("Officer does not match the order: level "
			+ person.getStats().getLevel() + " of " + level + ", skills " + skills);
	}
}
