package noa;

import java.util.List;

import noa.skills.PackMath;

/** Run by build.sh test. No game or test library needed. */
public class OrderTest {
	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
	}

	private static boolean near(float a, float b) {
		return Math.abs(a - b) < 0.0001f;
	}

	public static void main(String[] args) {
		int[] prices = {10000, 25000, 60000};
		for (int l = 1; l <= 3; l++) {
			Order o = new Order();
			o.setLevel(l);
			check(o.price(prices[l - 1], 10000) == prices[l - 1], "price of level " + l);
			for (String p : new String[] {"timid", "cautious", "steady", "aggressive", "reckless"}) {
				o.personality = p;
				check(o.price(prices[l - 1], 10000) == prices[l - 1] + 10000, p + " costs 10,000 extra at level " + l);
			}
		}

		Order o = new Order();
		o.setLevel(9);
		check(o.getLevel() == 3, "level is capped at 3");
		o.toggleSkill("a"); o.toggleSkill("b"); o.toggleSkill("c"); o.toggleSkill("d");
		check(o.getSkills().equals(List.of("a", "b", "c")), "no more picks than the level");
		o.toggleSkill("b");
		check(o.getSkills().equals(List.of("a", "c")), "a second press removes the pick, never duplicates it");
		o.setLevel(1);
		check(o.getSkills().equals(List.of("a")), "lowering the level drops the latest picks");

		o.portrait = "p";
		check(o.problem() != null, "a name is required");
		o.name = "  Ana  de la  Cruz ";
		check(o.problem() == null, "complete order");
		check(o.splitName()[0].equals("Ana de la") && o.splitName()[1].equals("Cruz"), "name split");
		o.name = "Solo";
		check(o.splitName()[0].equals("Solo") && o.splitName()[1].isEmpty(), "single name");
		o.setLevel(3);
		check(o.problem() == null && o.price(60000, 10000) == 60000, "unspent picks are allowed and don't change the price");
		check(o.unspecifiedSkillsNote().contains("all three skills"), "the player is told");
		List<String> pool = List.of("a", "b", "c", "d");
		for (int seed = 0; seed < 200; seed++) {
			Order f = Order.fromMap(o.toMap());
			f.fillSkills(pool, new java.util.Random(seed));
			check(f.getSkills().size() == 3 && f.getSkills().get(0).equals("a")
				&& new java.util.HashSet<>(f.getSkills()).size() == 3 && f.unspecifiedSkillsNote() == null, "random fill");
		}
		Order none = new Order();
		none.setLevel(2);
		none.name = "x"; none.portrait = "p";
		check(Order.fromMap(none.toMap()).getSkills().isEmpty(), "an order with no skills loads with none");
		o.setLevel(1);
		o.portrait = null;
		check(o.problem() != null, "a portrait is required");

		o.chatter = "x";
		Order c = o.copy();
		c.toggleSkill("a"); c.chatter = null;
		check(o.hasSkill("a") && "x".equals(o.chatter), "editing a copy leaves the original alone");
		o.portrait = "p"; o.setLevel(3); o.toggleSkill("b"); o.toggleSkill("c"); o.female = true; o.personality = "steady";
		check(Order.fromMap(o.toMap()).toMap().equals(o.toMap()), "saving and loading keeps the whole order");
		Order r = Order.fromMap(o.toMap());
		check(r.getSkills().equals(o.getSkills()) && r.price(60000, 10000) == 70000 && r.problem() == null, "loaded order is complete");
		o.personality = null; o.chatter = null;
		r = Order.fromMap(o.toMap());
		check(r.personality == null && r.chatter == null, "unspecified choices stay unspecified");
		for (Object v : o.toMap().values()) check(v.getClass().getName().startsWith("java.lang."), "plain values only");

		check(PackMath.pack(1200f) && !PackMath.pack(1201f), "Wolfstaffel within 1200");
		check(PackMath.alone(1501f) && !PackMath.alone(1500f) && !PackMath.alone(1300f), "Vernichterin beyond 1500, neither in between");
		check(PackMath.alone(Float.MAX_VALUE), "no friends at all counts as alone");
		check(near(PackMath.peakRate(1f, 0f), 0.75f) && near(PackMath.peakRate(0f, 1f), 1.25f) && PackMath.peakRate(0f, 0f) == 1f, "peak time");
		check(near(PackMath.crBonus(0.7f, 1f), 0.1f) && near(PackMath.crBonus(0.95f, 1f), 0.05f) && PackMath.crBonus(1f, 1f) == 0f, "CR stops at 100%");
		float cr = 0.7f, bonus = 0f, strength = 0f;
		for (int frame = 0; frame < 60 * 600; frame++) { // ten minutes of crossing the edge
			strength = PackMath.fade(strength, frame / 200 % 2 == 0, 1f / 60f);
			float own = cr - bonus;
			bonus = PackMath.crBonus(own, strength);
			cr = own + bonus;
		}
		check(Math.abs(cr - bonus - 0.7f) < 0.001f, "crossing the edge doesn't farm CR");
		check(near(PackMath.fade(1f, false, 2.5f), 0.5f) && PackMath.fade(0.1f, false, 1f) == 0f, "fades over 5 seconds");
		check(near(PackMath.hiddenLoss(0.7f, 0.5f, 0.1f), 0.1f), "a loss under the bonus is taken after the battle");
		check(near(PackMath.hiddenLoss(0.7f, 0.65f, 0.1f), 0.05f) && PackMath.hiddenLoss(0.7f, 0.7f, 0.1f) == 0f, "never more than was lost");

		check(Timing.status(0f, 30, 120) == Timing.Status.WAITING, "no instant hire");
		check(Timing.status(29.9f, 30, 120) == Timing.Status.WAITING, "still waiting just before day 30");
		check(Timing.status(30f, 30, 120) == Timing.Status.READY, "contact on day 30");
		check(Timing.status(149.9f, 30, 120) == Timing.Status.READY, "offer lasts 120 days after contact");
		check(Timing.status(150f, 30, 120) == Timing.Status.EXPIRED, "offer ends on day 150");
		check(Timing.daysLeft(0f, 30, 120) == 30 && Timing.daysLeft(30f, 30, 120) == 120 && Timing.daysLeft(149.5f, 30, 120) == 1
			&& Timing.daysLeft(200f, 30, 120) == 0, "days left");
		check(GridMath.indexAt(0, 0, 7, 69) == 0 && GridMath.indexAt(68, 68, 7, 69) == 0, "first portrait");
		check(GridMath.indexAt(70, 0, 7, 69) == 1 && GridMath.indexAt(0, 70, 7, 69) == 7, "next column, next row");
		check(GridMath.indexAt(482, 200, 7, 69) == 20, "last portrait of a 7 by 3 page");
		check(GridMath.indexAt(483, 0, 7, 69) == -1 && GridMath.indexAt(-1, 0, 7, 69) == -1
			&& GridMath.indexAt(0, -1, 7, 69) == -1, "outside the grid");
		check(Timing.status(3f, 3, 120) == Timing.Status.READY && Timing.status(122.9f, 3, 120) == Timing.Status.READY
			&& Timing.status(123f, 3, 120) == Timing.Status.EXPIRED, "a shorter wait keeps the 120 day window");
		check(Timing.status(39.9f, 30, 10) == Timing.Status.READY && Timing.status(40f, 30, 10) == Timing.Status.EXPIRED
			&& Timing.daysLeft(35f, 30, 10) == 5, "a shorter offer");
		System.out.println("OrderTest passed");
	}
}
