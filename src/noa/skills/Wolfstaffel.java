package noa.skills;

import com.fs.starfarer.api.combat.ShipAPI;

/** Sigrid leads the small ships around her (I1). */
public class Wolfstaffel extends PackSkill {
	public static final String ID = "noa_wolfstaffel";

	static class Active extends Marker {
		Active(ShipAPI ship) {
			super(ship);
		}
	}

	public void applyEffectsAfterShipCreation(ShipAPI ship, String id) {
		ship.addListener(new Active(ship));
	}

	public void unapplyEffectsAfterShipCreation(ShipAPI ship, String id) {
		ship.removeListenerOfClass(Active.class);
	}

	String condition() {
		return "While at least one friendly ship of any size is within %s units, frigates and destroyers in that range get:";
	}

	float range() {
		return PackMath.PACK_RANGE;
	}

	String[] effects() {
		return new String[] {
			"+" + (int) PackMath.MANEUVER_PERCENT + "% maneuverability",
			"+" + Math.round(PackMath.CR_BONUS * 100f) + "% combat readiness, up to 100%",
			"Peak performance time runs down " + Math.round(PackMath.PEAK_CHANGE * 100f) + "% slower",
		};
	}

	public ScopeDescription getScopeDescription() {
		return ScopeDescription.CUSTOM;
	}
}
