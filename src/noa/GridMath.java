package noa;

/** Finds the grid cell under the mouse. Kept free of game state so it can be tested. */
class GridMath {
	/** x and y are measured from the grid's top left, y downwards. Returns -1 outside the columns or above the grid. */
	static int indexAt(float x, float y, int cols, float cell) {
		if (x < 0 || y < 0 || x >= cols * cell) return -1;
		return (int) (y / cell) * cols + (int) (x / cell);
	}
}
