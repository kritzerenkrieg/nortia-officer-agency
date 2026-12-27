package noa;

import java.util.Collections;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.PersonAPI;

/** Optional Combat Chatter support. If the mod is absent or has changed its code, the chatter step disappears. */
public class ChatterBridge {
	private static final String MOD_ID = "chatter";

	public static boolean isEnabled() {
		return Global.getSettings().getModManager().isModEnabled(MOD_ID);
	}

	/** Character id to display name; empty if Combat Chatter cannot be used. */
	public static Map<String, String> characters() {
		if (!isEnabled()) return Collections.emptyMap();
		try {
			return ChatterAccess.characters();
		} catch (LinkageError | RuntimeException e) {
			Global.getLogger(ChatterBridge.class).warn("Combat Chatter is enabled but could not be read", e);
			return Collections.emptyMap();
		}
	}

	public static void assign(PersonAPI person, String characterId) {
		if (characterId == null || !isEnabled()) return;
		try {
			ChatterAccess.assign(person, characterId);
		} catch (LinkageError | RuntimeException e) {
			Global.getLogger(ChatterBridge.class).warn("Could not assign Combat Chatter character " + characterId, e);
		}
	}
}
