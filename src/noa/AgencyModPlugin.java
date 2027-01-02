package noa;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;

import noa.skills.HiddenLosses;

public class AgencyModPlugin extends BaseModPlugin {
	@Override
	public void onGameLoad(boolean newGame) {
		Sigrid.afterSaveOrLoad();
		SunderObst.afterSaveOrLoad(true);
		SunderObst.placeWreck();
		OpenOrder.restoreIntel();
		Sigrid.update();
		DepartureDialog.reset();
		OberstDialog.reset();
		Global.getSector().addTransientScript(new OrderWatch()); // transient: not saved
		HiddenLosses.clear();
		Global.getSector().getListenerManager().addListener(new HiddenLosses(), true);
	}

	@Override
	public void beforeGameSave() {
		OpenOrder.hideIntel();
		Sigrid.beforeSave();
		SunderObst.beforeSave();
	}

	@Override
	public void afterGameSave() {
		Sigrid.afterSaveOrLoad();
		SunderObst.afterSaveOrLoad(false);
		OpenOrder.restoreIntel();
	}

	@Override
	public void onGameSaveFailed() {
		Sigrid.afterSaveOrLoad();
		SunderObst.afterSaveOrLoad(false);
		OpenOrder.restoreIntel();
	}

	/** Checks the open order and Sigrid's comm directory entry while campaign time passes. */
	private static class OrderWatch implements EveryFrameScript {
		private float sinceCheck;

		public boolean isDone() {
			return false;
		}

		public boolean runWhilePaused() {
			return false;
		}

		public void advance(float amount) {
			sinceCheck += amount;
			if (sinceCheck < 1f) return;
			sinceCheck = 0f;
			HiddenLosses.clear();
			Sigrid.update();
			OpenOrder.update();
			DepartureDialog.check();
			OberstDialog.check();
		}
	}
}
