package noa;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.CustomSkillDescription;
import com.fs.starfarer.api.characters.DescriptionSkillEffect;
import com.fs.starfarer.api.characters.LevelBasedEffect;
import com.fs.starfarer.api.characters.LevelBasedEffect.ScopeDescription;
import com.fs.starfarer.api.characters.SkillEffectType;
import com.fs.starfarer.api.characters.SkillSpecAPI;
import com.fs.starfarer.api.characters.SkillSpecAPI.SkillEffectSpecAPI;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI.TooltipCreator;
import com.fs.starfarer.api.util.Misc;

/** The full skill description with its icon, laid out like the game's own skill tooltip (which mods can't call). */
class SkillTooltip implements TooltipCreator {
	private static final float WIDTH = 500f;

	private final SkillSpecAPI skill;

	SkillTooltip(SkillSpecAPI skill) {
		this.skill = skill;
	}

	public boolean isTooltipExpandable(Object param) {
		return false;
	}

	public float getTooltipWidth(Object param) {
		return WIDTH;
	}

	public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object param) {
		TooltipMakerAPI top = tooltip.beginImageWithText(skill.getSpriteName(), 64f);
		top.addTitle(skill.getName(), skill.getGoverningAptitudeColor());
		if (skill.getDescription() != null) top.addPara(skill.getDescription(), 3f).italicize();
		if (skill.getAuthor() != null && !skill.getAuthor().isEmpty()) {
			top.addPara("- " + skill.getAuthor(), Misc.getGrayColor(), 3f);
		}
		tooltip.addImageWithText(0f);

		String scope = scope(skill.getScope(), skill.getScopeStr());
		if (scope != null) {
			tooltip.addPara("Affects: %s", 10f, Misc.getGrayColor(), Misc.getBasePlayerColor(), scope);
		}
		addEffects(tooltip, false);
		tooltip.addPara("Elite (not included; can be gained later)", Misc.getStoryOptionColor(), 10f);
		addEffects(tooltip, true);
	}

	private void addEffects(TooltipMakerAPI tooltip, boolean elite) {
		Set<String> shown = new HashSet<>(); // the same effect can be listed for the ship and for its fighters
		float pad = elite ? 3f : 10f;
		for (SkillEffectSpecAPI effect : skill.getEffectsAPI()) {
			if ((effect.getRequiredSkillLevel() > 1f) != elite) continue;
			String cls = effect.getEffectClass();
			if (cls == null || !shown.add(cls)) continue; // no class: hullmod unlocks, which officers don't give
			try {
				if (addEffect(tooltip, effect, pad)) pad = 3f;
			} catch (RuntimeException e) {
				Global.getLogger(SkillTooltip.class).warn("Could not describe " + cls + " of " + skill.getId(), e);
			}
		}
	}

	private boolean addEffect(TooltipMakerAPI tooltip, SkillEffectSpecAPI effect, float pad) {
		// the getAs... methods cast without checking, so go by the type first
		if (effect.getType() == SkillEffectType.DESCRIPTION) {
			DescriptionSkillEffect d = effect.getAsDescriptionEffect();
			LabelAPI label = tooltip.addPara(d.getString(), d.getTextColor() == null ? Misc.getTextColor() : d.getTextColor(), pad);
			String[] highlights = d.getHighlights();
			Color[] colors = d.getHighlightColors();
			if (highlights != null) label.setHighlight(highlights);
			if (colors != null) label.setHighlightColors(colors);
			return true;
		}
		LevelBasedEffect e = effect.getAsLevelBasedEffect();
		if (e instanceof CustomSkillDescription && ((CustomSkillDescription) e).hasCustomDescription()) {
			((CustomSkillDescription) e).createCustomDescription(Global.getSector().getPlayerStats(), skill, tooltip, WIDTH);
			return true;
		}
		String text = e.getEffectDescription(elite(effect) ? 2f : 1f);
		if (text == null || text.isEmpty()) return false;
		tooltip.addPara(text, Misc.getHighlightColor(), pad);
		return true;
	}

	private static boolean elite(SkillEffectSpecAPI effect) {
		return effect.getRequiredSkillLevel() > 1f;
	}

	private static String scope(ScopeDescription scope, String custom) {
		if (scope == null || scope == ScopeDescription.NONE) return null;
		if (scope == ScopeDescription.CUSTOM) return custom;
		return scope.name().toLowerCase().replace('_', ' ');
	}
}
