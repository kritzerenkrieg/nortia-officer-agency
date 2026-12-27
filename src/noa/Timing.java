package noa;

/** The waiting rules (D1, D2), kept free of game state so they can be tested. contactAfter comes from settings.json. */
public class Timing {
	public enum Status { WAITING, READY, EXPIRED }

	public static final int OFFER_LASTS_DAYS = 120;

	public static Status status(float daysSinceOrder, int contactAfter) {
		if (daysSinceOrder < contactAfter) return Status.WAITING;
		if (daysSinceOrder < contactAfter + OFFER_LASTS_DAYS) return Status.READY;
		return Status.EXPIRED;
	}

	/** Days until the current stage ends, rounded up so it never shows 0 while time is left. */
	public static int daysLeft(float daysSinceOrder, int contactAfter) {
		int end = contactAfter;
		if (status(daysSinceOrder, contactAfter) != Status.WAITING) end += OFFER_LASTS_DAYS;
		return Math.max(0, (int) Math.ceil(end - daysSinceOrder));
	}

	public static String days(int n) {
		return n + (n == 1 ? " day" : " days");
	}
}
