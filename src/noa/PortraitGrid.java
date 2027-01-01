package noa;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.lwjgl.opengl.GL11;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.api.util.Misc;

/**
 * One page of clickable portraits. Draws and handles clicks itself: an image placed over a button hides the
 * button's highlight and gets in the way of the mouse.
 */
class PortraitGrid extends BaseCustomUIPanelPlugin {
	private static final float GAP = 5f;

	private final int cols;
	private final float cell;
	private final Consumer<String> onPick;
	private final List<String> ids = new ArrayList<>();
	private final List<SpriteAPI> sprites = new ArrayList<>();
	private PositionAPI pos;
	private String selected;
	private int hovered = -1;

	PortraitGrid(int cols, float cell, Consumer<String> onPick) {
		this.cols = cols;
		this.cell = cell;
		this.onPick = onPick;
	}

	void show(List<String> page) {
		ids.clear();
		sprites.clear();
		for (String id : page) {
			ids.add(id);
			SpriteAPI s = Global.getSettings().getSprite(id);
			s.setTexClamp(true); // or scaling blends the bottom row of pixels into the top edge
			sprites.add(s);
		}
		hovered = -1;
	}

	void setSelected(String id) {
		selected = id;
	}

	@Override
	public void positionChanged(PositionAPI position) {
		pos = position;
	}

	@Override
	public void processInput(List<InputEventAPI> events) {
		if (pos == null) return;
		for (InputEventAPI e : events) {
			if (e.isConsumed()) continue;
			if (e.isMouseMoveEvent()) {
				hovered = indexAt(e.getX(), e.getY());
			} else if (e.isLMBDownEvent()) {
				int i = indexAt(e.getX(), e.getY());
				if (i < 0) continue;
				e.consume();
				Global.getSoundPlayer().playUISound("ui_button_pressed", 1f, 1f);
				onPick.accept(ids.get(i));
			}
		}
	}

	private int indexAt(float x, float y) {
		int i = GridMath.indexAt(x - pos.getX(), pos.getY() + pos.getHeight() - y, cols, cell);
		return i < ids.size() ? i : -1;
	}

	@Override
	public void render(float alphaMult) {
		if (pos == null) return;
		float size = cell - GAP;
		for (int i = 0; i < ids.size(); i++) {
			float x = pos.getX() + (i % cols) * cell + GAP / 2f;
			float y = pos.getY() + pos.getHeight() - (i / cols + 1) * cell + GAP / 2f;
			SpriteAPI s = sprites.get(i);
			s.setSize(size, size);
			s.setAlphaMult(alphaMult);
			s.render(x, y);
			if (ids.get(i).equals(selected)) border(x, y, size, 3f, Misc.getHighlightColor(), alphaMult);
			else if (i == hovered) border(x, y, size, 2f, Misc.getBrightPlayerColor(), alphaMult);
		}
	}

	private static void border(float x, float y, float size, float t, Color c, float alphaMult) {
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, alphaMult);
		GL11.glRectf(x - 1, y - 1, x + size + 1, y - 1 + t);
		GL11.glRectf(x - 1, y + size + 1 - t, x + size + 1, y + size + 1);
		GL11.glRectf(x - 1, y - 1, x - 1 + t, y + size + 1);
		GL11.glRectf(x + size + 1 - t, y - 1, x + size + 1, y + size + 1);
	}
}
