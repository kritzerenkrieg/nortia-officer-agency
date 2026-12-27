package noa;

import java.util.LinkedHashMap;
import java.util.Map;

import org.histidine.chatter.ChatterCharacter;
import org.histidine.chatter.ChatterDataManager;

import com.fs.starfarer.api.characters.PersonAPI;

/** Direct Combat Chatter calls. Only ChatterBridge may use this class, and only when that mod is enabled. */
class ChatterAccess {
	static Map<String, String> characters() {
		Map<String, String> result = new LinkedHashMap<>();
		for (ChatterCharacter c : ChatterDataManager.CHARACTERS) {
			// respects the content tags the player has blocked in Combat Chatter's settings
			if (ChatterDataManager.isCharacterDisallowedByTag(c)) continue;
			if (c.id.equals(Sigrid.ID)) continue; // her own voice, not for sale
			result.put(c.id, c.name == null || c.name.isEmpty() ? c.id : c.name);
		}
		return result;
	}

	static void assign(PersonAPI person, String characterId) {
		ChatterDataManager.saveCharacter(person, characterId);
	}
}
