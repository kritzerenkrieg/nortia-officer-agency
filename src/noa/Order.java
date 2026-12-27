package noa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** What the player has filled in at the counter. Plain data, no game state, so it can be tested without the game. */
public class Order {
	public static final int MIN_LEVEL = 1;
	public static final int MAX_LEVEL = 3;
	public static final int PERSONALITY_FEE = 10000;
	private static final int[] LEVEL_PRICE = {10000, 25000, 60000};

	private int level = MIN_LEVEL;
	private final List<String> skills = new ArrayList<>();

	public boolean female;
	public String name = "";
	public String portrait;
	/** Personality id, or null to let the agency roll it. */
	public String personality;
	/** Combat Chatter character id, or null to let Combat Chatter pick. */
	public String chatter;

	public Order copy() {
		Order o = new Order();
		o.level = level;
		o.skills.addAll(skills);
		o.female = female;
		o.name = name;
		o.portrait = portrait;
		o.personality = personality;
		o.chatter = chatter;
		return o;
	}

	/** Plain values only, so the order can be saved without a mod class. */
	public Map<String, Object> toMap() {
		Map<String, Object> m = new HashMap<>();
		m.put("level", level);
		m.put("skills", String.join(",", skills));
		m.put("female", female);
		m.put("name", name);
		m.put("portrait", portrait);
		if (personality != null) m.put("personality", personality);
		if (chatter != null) m.put("chatter", chatter);
		return m;
	}

	public static Order fromMap(Map<String, Object> m) {
		Order o = new Order();
		o.setLevel((Integer) m.get("level"));
		for (String id : ((String) m.get("skills")).split(",")) {
			if (!id.isEmpty()) o.toggleSkill(id);
		}
		o.female = (Boolean) m.get("female");
		o.name = (String) m.get("name");
		o.portrait = (String) m.get("portrait");
		o.personality = (String) m.get("personality");
		o.chatter = (String) m.get("chatter");
		return o;
	}

	public static int levelPrice(int level) {
		return LEVEL_PRICE[level - MIN_LEVEL];
	}

	public int price() {
		return levelPrice(level) + (personality != null ? PERSONALITY_FEE : 0);
	}

	public int getLevel() {
		return level;
	}

	/** Lowering the level drops the most recent picks that no longer fit. */
	public void setLevel(int newLevel) {
		level = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, newLevel));
		while (skills.size() > level) skills.remove(skills.size() - 1);
	}

	public List<String> getSkills() {
		return new ArrayList<>(skills);
	}

	public boolean hasSkill(String id) {
		return skills.contains(id);
	}

	/** Adds or removes a pick. Does nothing if every pick is already spent. */
	public void toggleSkill(String id) {
		if (skills.remove(id)) return;
		if (skills.size() < level) skills.add(id);
	}

	/** The first thing still missing, as a sentence for the player, or null if the order is complete. */
	public String problem() {
		if (name == null || name.trim().isEmpty()) return "The officer needs a name.";
		if (portrait == null) return "Choose a portrait.";
		return null;
	}

	/** Tells the player that empty skill picks will be random, or null if every pick is spent. */
	public String unspecifiedSkillsNote() {
		if (skills.size() >= level) return null;
		String which = level == 1 ? "a skill" : level == 2 ? "both skills" : "all three skills";
		return "The order has not specified " + which + ". Unspecified skills are chosen at random.";
	}

	/** Spends the remaining picks on random skills from the pool, without duplicates. */
	public void fillSkills(List<String> pool, Random random) {
		List<String> free = new ArrayList<>(pool);
		free.removeAll(skills);
		while (skills.size() < level && !free.isEmpty()) skills.add(free.remove(random.nextInt(free.size())));
	}

	/** Splits the typed name at the last space: {first, last}. */
	public String[] splitName() {
		String n = name.trim().replaceAll("\\s+", " ");
		int i = n.lastIndexOf(' ');
		return i < 0 ? new String[] {n, ""} : new String[] {n.substring(0, i), n.substring(i + 1)};
	}
}
