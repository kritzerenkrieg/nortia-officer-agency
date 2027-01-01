package noa.skills;

/** The numbers and rules of Sigrid's two skills (I1 to I3), kept apart from the game so they can be tested. */
public final class PackMath {
	/** Wolfstaffel needs a friendly ship this close, and helps small ships this close. */
	public static final float PACK_RANGE = 1200f;
	/** Die Vernichterin needs this much empty space. In between, neither skill is active. */
	public static final float ALONE_RANGE = 1500f;
	public static final float FADE_SECONDS = 5f;

	public static final float MANEUVER_PERCENT = 50f;
	public static final float CR_BONUS = 0.1f;
	public static final float VENT_PERCENT = 20f;
	public static final float SPEED_PERCENT = 20f;
	public static final float PEAK_CHANGE = 0.25f;

	private PackMath() {}

	public static boolean pack(float nearestFriend) {
		return nearestFriend <= PACK_RANGE;
	}

	public static boolean alone(float nearestFriend) {
		return nearestFriend > ALONE_RANGE;
	}

	/** Moves an effect's strength (0 to 1) towards on or off. */
	public static float fade(float strength, boolean on, float seconds) {
		float step = seconds / FADE_SECONDS;
		return on ? Math.min(1f, strength + step) : Math.max(0f, strength - step);
	}

	/** The part of the CR bonus that fits under 100%. */
	public static float crBonus(float ownCR, float strength) {
		return Math.max(0f, Math.min(CR_BONUS * strength, 1f - ownCR));
	}

	/** How fast peak time runs: 1 is normal. */
	public static float peakRate(float pack, float alone) {
		return 1f - PEAK_CHANGE * pack + PEAK_CHANGE * alone;
	}

	/**
	 * The game takes the CR lost in battle from the CR at its end, so a bonus still active then would hide some of the
	 * loss. This is the hidden part.
	 */
	public static float hiddenLoss(float crAtDeployment, float ownCR, float bonus) {
		return Math.max(0f, Math.min(crAtDeployment, ownCR + bonus) - Math.min(crAtDeployment, ownCR));
	}
}
