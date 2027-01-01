package noa.skills;

import com.fs.starfarer.api.characters.AfterShipCreationSkillEffect;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.SkillSpecAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.impl.campaign.skills.BaseSkillEffectDescription;
import com.fs.starfarer.api.ui.TooltipMakerAPI;

/** Shared by Sigrid's two skills: marks her ship in battle, and lets PackScript do the work. */
abstract class PackSkill extends BaseSkillEffectDescription implements AfterShipCreationSkillEffect {
	/** On her ship while she captains it with the skill. */
	abstract static class Marker implements AdvanceableListener {
		private final ShipAPI ship;
		private boolean started;

		Marker(ShipAPI ship) {
			this.ship = ship;
		}

		public void advance(float amount) {
			if (started) return;
			started = true;
			PackScript.start(ship);
		}
	}

	public void apply(MutableShipStatsAPI stats, HullSize hullSize, String id, float level) {}

	public void unapply(MutableShipStatsAPI stats, HullSize hullSize, String id) {}

	/** When the skill works; %s stands for the range. */
	abstract String condition();

	abstract float range();

	abstract String[] effects();

	/** Line by line: the game gives a plain description the height of one line, however many it has. */
	@Override
	public void createCustomDescription(MutableCharacterStatsAPI stats, SkillSpecAPI skill, TooltipMakerAPI info, float width) {
		init(stats, skill);
		info.addPara(condition(), 0f, tc, hc, "" + (int) range());
		for (String effect : effects()) info.addPara(effect, hc, 0f);
	}
}
