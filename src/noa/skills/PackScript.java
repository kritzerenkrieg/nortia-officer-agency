package noa.skills;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.util.Misc;

/**
 * Runs Wolfstaffel and Die Vernichterin around one ship for one battle (I1 to I3). It belongs to the battle and not to
 * her ship, so that the bonuses on other ships still fade if she is lost.
 */
class PackScript extends BaseEveryFrameCombatPlugin {
	private static final String MOD_ID = "noa_pack";

	/** What the skills do to one ship at the moment. */
	private static class Boost {
		float pack;
		float alone;
		float cr;
		float peakUsed;
	}

	private final CombatEngineAPI engine;
	private final ShipAPI leader;
	private final Map<ShipAPI, Boost> boosts = new HashMap<>();
	private final Object packStatus = new Object();
	private final Object aloneStatus = new Object();

	private PackScript(CombatEngineAPI engine, ShipAPI leader) {
		this.engine = engine;
		this.leader = leader;
	}

	/** Called by either skill; only the first call for a ship starts the script. */
	static void start(ShipAPI leader) {
		CombatEngineAPI engine = Global.getCombatEngine();
		if (engine == null || engine.getCustomData().putIfAbsent(MOD_ID + leader.getId(), true) != null) return;
		engine.addPlugin(new PackScript(engine, leader));
	}

	@Override
	public void advance(float amount, List<InputEventAPI> events) {
		if (engine.isPaused() || amount <= 0f) return;
		boolean fighting = isFighting(leader);
		float nearest = fighting ? nearestFriend() : 0f;
		boolean pack = fighting && leader.hasListenerOfClass(Wolfstaffel.Active.class) && PackMath.pack(nearest);
		boolean alone = fighting && leader.hasListenerOfClass(Vernichterin.Active.class) && PackMath.alone(nearest);

		if (pack) {
			for (ShipAPI ship : engine.getShips()) {
				if (isSmall(ship) && isFriend(ship) && inPack(ship)) boost(ship);
			}
		}
		if (alone) boost(leader);

		Iterator<Map.Entry<ShipAPI, Boost>> all = boosts.entrySet().iterator();
		while (all.hasNext()) {
			ShipAPI ship = all.next().getKey();
			Boost b = boosts.get(ship);
			if (!isFighting(ship)) { // wrecked, or left the map: keep what was recorded for after the battle
				all.remove();
				continue;
			}
			b.pack = PackMath.fade(b.pack, pack && isSmall(ship) && inPack(ship), amount);
			b.alone = PackMath.fade(b.alone, alone && ship == leader, amount);
			apply(ship, b);
			if (b.pack <= 0f && b.alone <= 0f) all.remove();
		}
	}

	private void boost(ShipAPI ship) {
		if (boosts.containsKey(ship)) return;
		Boost b = new Boost();
		b.peakUsed = ship.getTimeDeployedForCRReduction();
		boosts.put(ship, b);
	}

	private void apply(ShipAPI ship, Boost b) {
		MutableShipStatsAPI stats = ship.getMutableStats();
		float maneuver = PackMath.MANEUVER_PERCENT * b.pack; // turn acceleration counts double, like Helmsmanship
		stats.getAcceleration().modifyPercent(MOD_ID, maneuver);
		stats.getDeceleration().modifyPercent(MOD_ID, maneuver);
		stats.getTurnAcceleration().modifyPercent(MOD_ID, maneuver * 2f);
		stats.getMaxTurnRate().modifyPercent(MOD_ID, maneuver);
		stats.getMaxSpeed().modifyPercent(MOD_ID, PackMath.SPEED_PERCENT * b.alone);
		stats.getVentRateMult().modifyPercent(MOD_ID, PackMath.VENT_PERCENT * b.alone);

		// peak time: the game has just added this frame's time, so scale only that part
		float used = ship.getTimeDeployedForCRReduction();
		if (used > b.peakUsed && ship.getPeakTimeRemaining() > 0f) {
			used = b.peakUsed + (used - b.peakUsed) * PackMath.peakRate(b.pack, b.alone);
			ship.setTimeDeployed(used);
		}
		b.peakUsed = used;

		// CR: take off the last bonus and add the new one, so crossing the edge never adds up
		float own = Math.max(0f, ship.getCurrentCR() - b.cr);
		float bonus = PackMath.crBonus(own, b.pack);
		if (bonus != 0f || b.cr != 0f) ship.setCurrentCR(own + bonus);
		b.cr = bonus;
		if (engine.isInCampaign() && !engine.isInCampaignSim() && ship.getOwner() == 0 && !ship.isAlly()) {
			HiddenLosses.record(ship.getFleetMemberId(), PackMath.hiddenLoss(ship.getCRAtDeployment(), own, bonus));
		}

		if (ship == engine.getPlayerShip()) {
			if (b.pack > 0f) show(packStatus, Wolfstaffel.ID, "improved maneuverability and combat readiness");
			if (b.alone > 0f) show(aloneStatus, Vernichterin.ID, "faster, but peak time runs down sooner");
		}
	}

	private void show(Object key, String skill, String text) {
		engine.maintainStatusForPlayerShip(key, Global.getSettings().getSkillSpec(skill).getSpriteName(),
			Global.getSettings().getSkillSpec(skill).getName(), text, false);
	}

	private float nearestFriend() {
		float nearest = Float.MAX_VALUE;
		for (ShipAPI ship : engine.getShips()) {
			if (ship != leader && isFriend(ship)) nearest = Math.min(nearest, distance(ship));
		}
		return nearest;
	}

	/** Ships of allied fleets count too (I7). Fighters, station modules and wrecks don't. */
	private boolean isFriend(ShipAPI ship) {
		return ship.getOwner() == leader.getOwner() && !ship.isFighter() && !ship.isShuttlePod()
			&& !ship.isStationModule() && isFighting(ship);
	}

	private boolean isFighting(ShipAPI ship) {
		return ship.isAlive() && !ship.isHulk() && engine.isEntityInPlay(ship);
	}

	private boolean inPack(ShipAPI ship) {
		return ship == leader || distance(ship) <= PackMath.PACK_RANGE;
	}

	private float distance(ShipAPI ship) {
		return Misc.getDistance(ship.getLocation(), leader.getLocation());
	}

	private static boolean isSmall(ShipAPI ship) {
		return ship.isFrigate() || ship.isDestroyer();
	}
}
