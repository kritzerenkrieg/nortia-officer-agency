package noa.rulecmd;

import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;

import noa.AgencyDialog;

/** Used in rules.csv: hands the port dialog over to the agency. "NOAOpenAgency comms" is a call instead of a visit. */
public class NOAOpenAgency extends BaseCommandPlugin {
	public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Token> params, Map<String, MemoryAPI> memoryMap) {
		if (dialog == null) return false;
		AgencyDialog agency = new AgencyDialog(dialog.getPlugin(), memoryMap,
			!params.isEmpty() && "comms".equals(params.get(0).string));
		dialog.setPlugin(agency);
		agency.init(dialog);
		return true;
	}
}
