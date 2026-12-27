package noa;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.campaign.CustomDialogDelegate;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.characters.PersonalityAPI;
import com.fs.starfarer.api.characters.SkillSpecAPI;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.TextFieldAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

/** The order form. Works on a copy of the order, so cancelling changes nothing. */
public class CounterPanel extends BaseCustomUIPanelPlugin implements CustomDialogDelegate {
	public static final float WIDTH = 1000f;
	public static final float HEIGHT = 540f;

	private static final float COL = 480f;
	private static final float RIGHT = 510f;
	private static final float ROW = 26f;
	private static final float CELL = 69f;
	private static final int GRID_COLS = 7;

	private final Order order;
	private final Consumer<Order> onConfirm;
	private final List<String> portraits = Catalog.portraits();
	private final Map<String, String> chatter = ChatterBridge.characters();
	/** Checkbox buttons by id; the id also says what pressing it does. */
	private final Map<String, ButtonAPI> buttons = new LinkedHashMap<>();

	private CustomPanelAPI panel;
	private PortraitGrid grid;
	private TextFieldAPI nameField;
	private LabelAPI skillsLeft;
	private LabelAPI pageLabel;
	private LabelAPI priceLabel;
	private int page;

	public CounterPanel(Order order, Consumer<Order> onConfirm) {
		this.order = order.copy();
		this.onConfirm = onConfirm;
	}

	/** A blank order with a random name and portrait to start from. */
	public static Order newOrder() {
		Order o = new Order();
		o.female = new Random().nextBoolean();
		o.name = Catalog.randomName(o.female);
		o.portrait = Catalog.randomPortrait(o.female);
		return o;
	}

	public void createCustomDialog(CustomPanelAPI panel, CustomDialogCallback callback) {
		this.panel = panel;
		TooltipMakerAPI ui = panel.createUIElement(WIDTH, HEIGHT, false);

		heading("Level", 0, 0);
		for (int l = Order.MIN_LEVEL; l <= Order.MAX_LEVEL; l++) {
			checkbox(ui, "level:" + l, "Level " + l + ": " + Misc.getDGSCredits(Settings.levelPrice(l)),
				(l - 1) * 161f, 24, 158, ROW);
		}

		heading("Name and gender", 0, 60);
		checkbox(ui, "gender:m", "Male", 0, 84, 80, ROW);
		checkbox(ui, "gender:f", "Female", 84, 84, 80, ROW);
		nameField = ui.addTextField(210, 0);
		nameField.setMaxChars(40);
		nameField.setText(order.name);
		nameField.getPosition().inTL(172, 84);
		button(ui, "name:random", "Random", 390, 84, 90);

		heading("Aggressiveness (choosing one: +" + Misc.getDGSCredits(Settings.personalityFee()) + ")", 0, 120);
		checkbox(ui, "personality:", "Unspecified", 0, 144, 158, ROW);
		tooltip(ui, "The agency rolls for you. You learn the result after signing.");
		for (int i = 0; i < Catalog.PERSONALITIES.length; i++) {
			PersonalityAPI p = Global.getSettings().getPersonaltySpec(Catalog.PERSONALITIES[i]);
			int cell = i + 1;
			checkbox(ui, "personality:" + Catalog.PERSONALITIES[i], p.getDisplayName(),
				(cell % 3) * 161f, 144 + (cell / 3) * 29f, 158, ROW);
			tooltip(ui, p.getDescription());
		}

		skillsLeft = heading("Skills", 0, 210);
		heading("Portrait", RIGHT, 0);
		float pagerY = 24 + rows() * CELL + 4;
		button(ui, "page:-1", "<", RIGHT, pagerY, 50);
		button(ui, "page:1", ">", RIGHT + 150, pagerY, 50);
		button(ui, "portrait-random", "Random", RIGHT + 380, pagerY, 100);
		pageLabel = ui.addPara("", 0);
		pageLabel.getPosition().inTL(RIGHT + 60, pagerY + 5);

		if (!chatter.isEmpty()) heading("Combat Chatter voice", RIGHT, 275);

		ui.setParaFontOrbitron();
		priceLabel = ui.addPara("", 0);
		priceLabel.getPosition().inTL(0, HEIGHT - 28);
		panel.addUIElement(ui).inTL(0, 0);

		addSkills();
		if (!chatter.isEmpty()) addChatter();
		if (order.portrait != null) page = Math.max(0, portraits.indexOf(order.portrait)) / perPage();
		grid = new PortraitGrid(GRID_COLS, CELL, id -> {
			order.portrait = id;
			sync();
		});
		CustomPanelAPI gridPanel = panel.createCustomPanel(GRID_COLS * CELL, rows() * CELL, grid);
		panel.addComponent(gridPanel).inTL(RIGHT, 24);
		showPage();
		sync();
	}

	private void addSkills() {
		float height = HEIGHT - 234 - 40;
		TooltipMakerAPI ui = panel.createUIElement(COL, height, true);
		List<SkillSpecAPI> skills = Catalog.skills();
		for (int i = 0; i < skills.size(); i++) {
			SkillSpecAPI s = skills.get(i);
			checkbox(ui, "skill:" + s.getId(), s.getName(), (i % 2) * 235f, (i / 2) * 29f, 231, ROW);
			ui.addTooltipToPrevious(new SkillTooltip(s), TooltipMakerAPI.TooltipLocation.RIGHT);
			buttons.get("skill:" + s.getId()).setShowTooltipWhileInactive(true);
		}
		ui.setHeightSoFar((skills.size() + 1) / 2 * 29f);
		panel.addUIElement(ui).inTL(0, 234);
	}

	private void addChatter() {
		float height = HEIGHT - 299 - 40;
		TooltipMakerAPI ui = panel.createUIElement(COL, height, true);
		checkbox(ui, "chatter:", "Random (Combat Chatter decides)", 0, 0, 466, ROW);
		int i = 0;
		for (Map.Entry<String, String> e : chatter.entrySet()) {
			int cell = i++;
			checkbox(ui, "chatter:" + e.getKey(), Misc.ucFirst(e.getValue()), (cell % 2) * 235f, 29 + (cell / 2) * 29f, 231, ROW);
		}
		ui.setHeightSoFar(29 + (chatter.size() + 1) / 2 * 29f);
		panel.addUIElement(ui).inTL(RIGHT, 299);
	}

	private int rows() {
		return chatter.isEmpty() ? 6 : 3;
	}

	private int perPage() {
		return GRID_COLS * rows();
	}

	private int pages() {
		return Math.max(1, (portraits.size() + perPage() - 1) / perPage());
	}

	/** One that matches the gender; turns to its page. */
	private void pickRandomPortrait() {
		if (portraits.isEmpty()) return;
		order.portrait = Catalog.randomPortrait(order.female);
		page = portraits.indexOf(order.portrait) / perPage();
		showPage();
	}

	private void showPage() {
		int start = page * perPage();
		grid.show(portraits.subList(Math.min(start, portraits.size()), Math.min(start + perPage(), portraits.size())));
		pageLabel.setText("Page " + (page + 1) + " / " + pages());
	}

	/**
	 * Each heading gets its own element. Within a shared one the game places it relative to the previous
	 * component, and getPrev() returns an invisible spacer instead of the bar. The game adds 10 to the width.
	 */
	private LabelAPI heading(String text, float x, float y) {
		TooltipMakerAPI ui = panel.createUIElement(COL, 20, false);
		LabelAPI label = ui.addSectionHeading(text, Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, COL - 10, 0);
		panel.addUIElement(ui).inTL(x, y);
		return label;
	}

	private void checkbox(TooltipMakerAPI ui, String id, String text, float x, float y, float w, float h) {
		Color base = Misc.getBasePlayerColor();
		ButtonAPI b = ui.addAreaCheckbox(text, id, base, Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), w, h, 0);
		b.getPosition().inTL(x, y);
		buttons.put(id, b);
	}

	private void button(TooltipMakerAPI ui, String id, String text, float x, float y, float w) {
		ui.addButton(text, id, w, ROW, 0).getPosition().inTL(x, y);
	}

	private void tooltip(TooltipMakerAPI ui, String text) {
		ui.addTooltipToPrevious(new TextTooltip(text), TooltipMakerAPI.TooltipLocation.BELOW);
	}

	@Override
	public void buttonPressed(Object buttonId) {
		if (!(buttonId instanceof String)) return;
		String id = (String) buttonId;
		int colon = id.indexOf(':');
		String kind = colon < 0 ? id : id.substring(0, colon);
		String value = colon < 0 ? "" : id.substring(colon + 1);
		switch (kind) {
			case "level": order.setLevel(Integer.parseInt(value)); break;
			case "gender":
				boolean female = value.equals("f");
				if (female == order.female) break; // pressed the gender that was already chosen
				order.female = female;
				pickRandomPortrait();
				break;
			case "name": nameField.setText(Catalog.randomName(order.female)); break;
			case "personality": order.personality = value.isEmpty() ? null : value; break;
			case "skill": order.toggleSkill(value); break;
			case "chatter": order.chatter = value.isEmpty() ? null : value; break;
			case "portrait-random":
				pickRandomPortrait();
				break;
			case "page":
				page = Math.floorMod(page + Integer.parseInt(value), pages());
				showPage();
				break;
			default: return;
		}
		sync();
	}

	/** Shows the order's current state. A pressed checkbox has already toggled itself, so every box is set. */
	private void sync() {
		boolean full = order.getSkills().size() >= order.getLevel();
		for (Map.Entry<String, ButtonAPI> e : buttons.entrySet()) {
			String id = e.getKey();
			e.getValue().setChecked(isChosen(id));
			if (id.startsWith("skill:")) e.getValue().setEnabled(!full || isChosen(id));
		}
		grid.setSelected(order.portrait);
		skillsLeft.setText("Skills (" + order.getSkills().size() + " of " + order.getLevel() + " chosen" + (full ? ")" : ", rest random)"));
		float credits = Global.getSector().getPlayerFleet().getCargo().getCredits().get();
		priceLabel.setText("Price: " + Misc.getDGSCredits(Settings.price(order)) + "     You have: " + Misc.getDGSCredits(credits));
		priceLabel.setColor(credits >= Settings.price(order) ? Misc.getHighlightColor() : Misc.getNegativeHighlightColor());
	}

	private boolean isChosen(String id) {
		String value = id.substring(id.indexOf(':') + 1);
		if (id.startsWith("level:")) return value.equals("" + order.getLevel());
		if (id.startsWith("gender:")) return value.equals(order.female ? "f" : "m");
		if (id.startsWith("personality:")) return value.equals(order.personality == null ? "" : order.personality);
		if (id.startsWith("skill:")) return order.hasSkill(value);
		if (id.startsWith("chatter:")) return value.equals(order.chatter == null ? "" : order.chatter);
		return false;
	}

	public void customDialogConfirm() {
		order.name = nameField.getText();
		onConfirm.accept(order);
	}

	public void customDialogCancel() {
	}

	public boolean hasCancelButton() {
		return true;
	}

	public String getConfirmText() {
		return "Done";
	}

	public String getCancelText() {
		return "Cancel";
	}

	public CustomUIPanelPlugin getCustomPanelPlugin() {
		return this;
	}
}
