package noa.skills;

import com.fs.starfarer.api.combat.ShipAPI;

/** Sigrid fights alone (I2). */
public class Vernichterin extends PackSkill {
	public static final String ID = "noa_vernichterin";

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
		return "While no friendly ship is within %s units:";
	}

	float range() {
		return PackMath.ALONE_RANGE;
	}

	String[] effects() {
		return new String[] {
			"+" + (int) PackMath.VENT_PERCENT + "% flux vent speed",
			"+" + (int) PackMath.SPEED_PERCENT + "% top speed",
			"Peak performance time runs down " + Math.round(PackMath.PEAK_CHANGE * 100f) + "% faster",
		};
	}

	public ScopeDescription getScopeDescription() {
		return ScopeDescription.PILOTED_SHIP;
	}
}
