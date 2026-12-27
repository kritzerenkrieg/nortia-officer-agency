package noa;

import lunalib.lunaSettings.LunaSettings;

/** Direct LunaLib calls. Only Settings may use this class, and only when that mod is enabled. Null if a value is missing. */
class LunaAccess {
	static Integer getInt(String id) {
		return LunaSettings.getInt(Settings.MOD_ID, id);
	}

	static Boolean getBoolean(String id) {
		return LunaSettings.getBoolean(Settings.MOD_ID, id);
	}
}
