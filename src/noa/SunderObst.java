package noa;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignTerrainAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.SubmarketAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin.DerelictShipData;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.procgen.SalvageEntityGenDataSpec.DropData;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.PerShipData;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.ShipCondition;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.ShipRecoverySpecialData;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.util.Misc;

/**
 * The Sunder (Obst): one recoverable wreck in the Opis Debris Cloud (J2, J7). The game can't load a save with a hull it
 * doesn't know, so while saving, every copy is a Sunder (LG) with a tag (J5).
 */
public class SunderObst {
	private static final String HULL = "noa_sunder_obst";
	private static final String VARIANT = "noa_sunder_obst_Standard";
	private static final String NAME = "SDS Oberst";
	private static final String SAVED_HULL = "sunder_LG";
	/** Built into the Sunder (LG) only. Changing the hull adds its built-in hullmods but never takes any away. */
	private static final String SAVED_HULL_ONLY_MOD = "coherer";
	private static final String TAG = "noa_sunder_obst";
	private static final String PLACED = "noa_sunderObstPlaced";

	/** Places the wreck once per campaign, also in saves from before 0.9.1. */
	public static void placeWreck() {
		if (Global.getSector().getPersistentData().containsKey(PLACED)) return;
		CampaignTerrainAPI cloud = findDebrisCloud();
		if (cloud == null) return; // no Askonia, as in Nexerelin's random sector
		PerShipData ship = new PerShipData(ownVariant(), ShipCondition.BATTERED, NAME, Factions.DIKTAT, 0f);
		ship.nameAlwaysKnown = true; // otherwise a wreck this damaged is "<name unknown>"
		SectorEntityToken wreck = BaseThemeGenerator.addSalvageEntity(new Random(), cloud.getContainingLocation(),
			Entities.WRECK, Factions.NEUTRAL, new DerelictShipData(ship, false));
		wreck.setDiscoverable(true);
		wreck.setCircularOrbit(cloud, (float) Math.random() * 360f, 150f, 30f);
		ShipRecoverySpecialData recovery = new ShipRecoverySpecialData(null);
		recovery.addShip(ship.clone());
		Misc.setSalvageSpecial(wreck, recovery);
		Global.getSector().getPersistentData().put(PLACED, true);
	}

	private static CampaignTerrainAPI findDebrisCloud() {
		StarSystemAPI askonia = Global.getSector().getStarSystem("Askonia");
		if (askonia == null) return null;
		for (CampaignTerrainAPI terrain : askonia.getTerrainCopy()) {
			if ("Opis Debris Cloud".equals(terrain.getPlugin().getTerrainName())) return terrain;
		}
		return null;
	}

	/** A copy of our own, because a stock variant is saved as only its id. */
	private static ShipVariantAPI ownVariant() {
		return own(Global.getSettings().getVariant(VARIANT));
	}

	private static ShipVariantAPI own(ShipVariantAPI stock) {
		ShipVariantAPI variant = stock.clone();
		variant.setSource(VariantSource.REFIT);
		variant.setOriginalVariant(null);
		return variant;
	}

	public static void beforeSave() {
		for (FleetMemberAPI member : allShips()) {
			if (!isObst(member.getVariant())) continue;
			if (member.getVariant().isStockVariant()) member.setVariant(own(member.getVariant()), false, false);
			hide(member.getVariant());
		}
		for (SectorEntityToken entity : allEntities()) {
			for (PerShipData ship : wrecks(entity)) {
				if (VARIANT.equals(ship.variantId)) {
					ship.variant = ownVariant();
					ship.variantId = null;
				}
				if (isObst(ship.variant)) hide(ship.variant);
			}
		}
	}

	/** After loading, what the game has already worked out from the stand-in hull has to be worked out again. */
	public static void afterSaveOrLoad(boolean loaded) {
		for (FleetMemberAPI member : allShips()) {
			if (restore(member.getVariant()) && loaded) member.updateStats();
		}
		for (SectorEntityToken entity : allEntities()) {
			boolean restored = false;
			for (PerShipData ship : wrecks(entity)) restored |= restore(ship.variant);
			if (restored && loaded) redraw(entity);
		}
	}

	/** The first one in the player's fleet, or null. */
	static FleetMemberAPI inPlayerFleet() {
		for (FleetMemberAPI member : Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy()) {
			if (isObst(member.getVariant())) return member;
		}
		return null;
	}

	private static boolean isObst(ShipVariantAPI variant) {
		return variant != null && variant.getHullSpec() != null && variant.getHullSpec().getHullId().startsWith(HULL);
	}

	private static void hide(ShipVariantAPI variant) {
		setHull(variant, HULL, SAVED_HULL);
		variant.setOriginalVariant(null);
		variant.addTag(TAG);
	}

	private static boolean restore(ShipVariantAPI variant) {
		if (variant == null || !variant.hasTag(TAG)) return false;
		setHull(variant, SAVED_HULL, HULL);
		variant.removeMod(SAVED_HULL_ONLY_MOD);
		variant.removeTag(TAG);
		return true;
	}

	/** Keeps the ending that marks a hull with D-mods. */
	private static void setHull(ShipVariantAPI variant, String from, String to) {
		String id = variant.getHullSpec().getHullId();
		if (id.startsWith(from)) variant.setHullSpecAPI(Global.getSettings().getHullSpec(to + id.substring(from.length())));
	}

	/** Starting the plugin again is the only way to change its picture. It adds the usual salvage a second time. */
	private static void redraw(SectorEntityToken entity) {
		if (!(entity.getCustomPlugin() instanceof DerelictShipEntityPlugin)) return;
		DerelictShipEntityPlugin plugin = (DerelictShipEntityPlugin) entity.getCustomPlugin();
		DerelictShipData data = plugin.getData();
		boolean extraCargo = data.canHaveExtraCargo;
		boolean discoverable = entity.isDiscoverable();
		List<DropData> salvage = new ArrayList<>(entity.getDropValue());
		data.canHaveExtraCargo = false;
		plugin.init(entity, data);
		data.canHaveExtraCargo = extraCargo;
		entity.setDiscoverable(discoverable);
		entity.getDropValue().clear();
		entity.getDropValue().addAll(salvage);
	}

	/** Every ship in a fleet, or stored or on sale at a market. */
	private static List<FleetMemberAPI> allShips() {
		List<FleetMemberAPI> ships = new ArrayList<>();
		for (LocationAPI location : Global.getSector().getAllLocations()) {
			for (CampaignFleetAPI fleet : location.getFleets()) addShips(fleet, ships);
		}
		addShips(Global.getSector().getPlayerFleet(), ships);
		for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) addShips(market, ships);
		for (SectorEntityToken entity : allEntities()) { // abandoned stations have storage outside the economy
			if (entity.getMarket() != null) addShips(entity.getMarket(), ships);
		}
		return ships;
	}

	private static void addShips(CampaignFleetAPI fleet, List<FleetMemberAPI> ships) {
		if (fleet == null) return;
		ships.addAll(fleet.getFleetData().getMembersListCopy());
		ships.addAll(fleet.getFleetData().getSnapshot());
	}

	private static void addShips(MarketAPI market, List<FleetMemberAPI> ships) {
		for (SubmarketAPI submarket : market.getSubmarketsCopy()) {
			if (submarket.getCargoNullOk() == null || submarket.getCargoNullOk().getMothballedShips() == null) continue;
			ships.addAll(submarket.getCargoNullOk().getMothballedShips().getMembersListCopy());
		}
	}

	private static List<SectorEntityToken> allEntities() {
		List<SectorEntityToken> entities = new ArrayList<>();
		for (LocationAPI location : Global.getSector().getAllLocations()) entities.addAll(location.getAllEntities());
		return entities;
	}

	/** Ships that can be recovered here. A Sunder (Obst) lost in battle can also end up as a wreck. */
	private static List<PerShipData> wrecks(SectorEntityToken entity) {
		List<PerShipData> ships = new ArrayList<>();
		if (entity.getCustomPlugin() instanceof DerelictShipEntityPlugin) {
			DerelictShipData data = ((DerelictShipEntityPlugin) entity.getCustomPlugin()).getData();
			if (data != null && data.ship != null) ships.add(data.ship);
		}
		Object special = Misc.getSalvageSpecial(entity);
		if (special instanceof ShipRecoverySpecialData) ships.addAll(((ShipRecoverySpecialData) special).ships);
		return ships;
	}
}
