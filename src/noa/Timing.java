package noa;

/** The waiting rules (D1, D2), kept free of game state so they can be tested. contactAfter and offerLasts are settings, in days. */
public class Timing {
	public enum Status { WAITING, READY, EXPIRED }

	public static Status status(float daysSinceOrder, int contactAfter, int offerLasts) {
		if (daysSinceOrder < contactAfter) return Status.WAITING;
		if (daysSinceOrder < contactAfter + offerLasts) return Status.READY;
		return Status.EXPIRED;
	}

	/** Days until the current stage ends, rounded up so it never shows 0 while time is left. */
	public static int daysLeft(float daysSinceOrder, int contactAfter, int offerLasts) {
		int end = contactAfter;
		if (status(daysSinceOrder, contactAfter, offerLasts) != Status.WAITING) end += offerLasts;
		return Math.max(0, (int) Math.ceil(end - daysSinceOrder));
	}

	public static String days(int n) {
		return n + (n == 1 ? " day" : " days");
	}
}
