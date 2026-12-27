package noa;

import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI.TooltipCreator;

/** A plain text tooltip. */
class TextTooltip implements TooltipCreator {
	private final String text;

	TextTooltip(String text) {
		this.text = text;
	}

	public boolean isTooltipExpandable(Object param) {
		return false;
	}

	public float getTooltipWidth(Object param) {
		return 400f;
	}

	public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object param) {
		tooltip.addPara(text, 0f);
	}
}
