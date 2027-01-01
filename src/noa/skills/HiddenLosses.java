package noa.skills;

import java.util.HashMap;
import java.util.Map;

import com.fs.starfarer.api.campaign.listeners.AppliedPostCombatCRLossToPlayerFleetMemberListener;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** After a battle, takes the CR that Wolfstaffel's bonus hid from the game's own count (I1). */
public class HiddenLosses implements AppliedPostCombatCRLossToPlayerFleetMemberListener {
	private static final Map<String, Float> LOSSES = new HashMap<>();

	static void record(String memberId, float loss) {
		if (loss > 0f) LOSSES.put(memberId, loss);
		else LOSSES.remove(memberId);
	}

	/** Back on the campaign map: anything left belongs to ships that were lost. */
	public static void clear() {
		LOSSES.clear();
	}

	public void appliedPostCombatCRLossToFleetMember(FleetMemberAPI member) {
		Float loss = LOSSES.remove(member.getId());
		if (loss != null) member.getRepairTracker().applyCREvent(-loss, "Wolfstaffel wore off");
	}
}
