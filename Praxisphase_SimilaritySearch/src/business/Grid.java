package business;

public class Grid {
	// Inner class
	public class Tile{
		private String id;
		private double[] bounds;
		private double[] center;
		private double area;
		
		public String getID() { return id; }
		public double[] getBounds() { return bounds.clone(); }
		public double[] getCenter() { return center; }
		public double getArea() { return area; }
		
		private Tile(String id, double[] bounds) {
			if (!CoordUtils.isValidBoundingBox(bounds))
				throw new IllegalArgumentException(
						"Failed to generate tile " + id + ": Invalid bounding box.");
			this.id = id;
			this.bounds = bounds;
			
			// Determine center point
			double centerLat = bounds[0] + (bounds[2] - bounds[0]) / 2;
			double centerLon =
					CoordUtils.normalizeLongitude(bounds[1]
							+ CoordUtils.deltaLongitude(bounds[1], bounds[3]) / 2);
			if (!CoordUtils.isValid(centerLat, centerLon))
				throw new IllegalArgumentException(
						"Failed to generate tile " + id + ": Invalid center point.");
			
			this.center = new double[] {centerLat, centerLon};
			
			// Determine area
			double lonMeters = CoordUtils.distanceInMeters(
					centerLat, bounds[1],
					centerLat, bounds[3]);
			double latMeters = CoordUtils.distanceInMeters(
					bounds[0], centerLon,
					bounds[2], centerLon);
			
			this.area = latMeters * lonMeters;
		}
	}
	
	// Grid class
	public Tile[][] tiles;
	
	/** Generates a grid using lat and long.
	 * Tiles generated this way have no uniform width.
	 * 
	 * Generates tiles in rows (sout-west to north-east).
	 * 
	 * @param tileHeight
	 * @param tileWidth
	 * @param bbox
	 */
	public void rasterizeDeg(
			double tileHeight, double tileWidth,
			double[] bbox) {
		CoordUtils.validateBoundingBox(bbox);
		
		int rows = (int) ((bbox[2] - bbox[0]) / tileWidth);
		int columns = (int) (
				CoordUtils.deltaLongitude(bbox[1], bbox[3])
				/ tileWidth);
		tiles = new Tile[rows][columns];
		
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < columns; j++) {
				String id = "" + i + "_" + j;
				double[] bounds = new double[4];
				bounds[0] = bbox[0] + i * tileHeight;
				bounds[1] = bbox[1] + j * tileWidth;
				bounds[2] = bounds[0] + tileHeight;
				bounds[3] = bounds[1] + tileWidth;
				tiles[i][j] = new Tile(id, bounds);
			}
		}
	}
}
