package noa;

import com.fs.starfarer.api.Global;

/**
 * The values players can change (H2). They come from LunaLib's menu if that mod is enabled, otherwise from
 * data/config/settings.json. Both use the same names. Read each time, so a change applies at once.
 */
public class Settings {
	private static final String LUNALIB = "lunalib";
	static final String MOD_ID = "noa_nortia_officer_agency";

	public static int contactAfterDays() {
		return getInt("noa_contactAfterDays");
	}

	public static int offerLastsDays() {
		return getInt("noa_offerLastsDays");
	}

	public static int levelPrice(int level) {
		return getInt("noa_priceLevel" + level);
	}

	public static int personalityFee() {
		return getInt("noa_personalityFee");
	}

	public static int price(Order order) {
		return order.price(levelPrice(order.getLevel()), personalityFee());
	}

	/** Whether Sigrid leaves on her own when the independents turn hostile (E9). */
	public static boolean sigridDignity() {
		Boolean value = null;
		if (hasLunaLib()) {
			try {
				value = LunaAccess.getBoolean("noa_sigridDignity");
			} catch (LinkageError | RuntimeException e) {
				warn(e);
			}
		}
		return value != null ? value : Global.getSettings().getBoolean("noa_sigridDignity");
	}

	private static int getInt(String id) {
		Integer value = null;
		if (hasLunaLib()) {
			try {
				value = LunaAccess.getInt(id);
			} catch (LinkageError | RuntimeException e) {
				warn(e);
			}
		}
		return value != null ? value : Global.getSettings().getInt(id);
	}

	private static boolean hasLunaLib() {
		return Global.getSettings().getModManager().isModEnabled(LUNALIB);
	}

	private static void warn(Throwable e) {
		Global.getLogger(Settings.class).warn("LunaLib is enabled but its settings could not be read", e);
	}
}
