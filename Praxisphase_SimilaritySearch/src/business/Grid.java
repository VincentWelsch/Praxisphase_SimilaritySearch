package business;

import business.Object.Node;
import business.Object.Point;

public class Grid {
	// Inner class
	public class Tile{
		private String id;
		private BoundingBox bounds;
		private Point center;
		private double area;
		
		public String getID() { return id; }
		public BoundingBox getBounds() { return bounds.clone(); }
		public Point getCenter() { return center; }
		public double getArea() { return area; }
		
		/**
		 * @param latitude
		 * @param longitude
		 * @param inclusive true if a point on north/east bounds should count
		 * @return true if point is inside bounds
		 */
		public boolean contains(
				double latitude, double longitude,
				boolean inclusive) {
			return bounds.contains(latitude, longitude, inclusive);
		}
		/**
		 * @param point
		 * @param inclusive true if a point on north/east bounds counts
		 * @return true if point is inside bounds
		 */
		public boolean contains(Point point, boolean inclusive) {
			return contains(point.lat(), point.lon(), inclusive);
		}
		/**
		 * @param node
		 * @param inclusive true if a point on north/east bounds counts
		 * @return true if point is inside bounds
		 */
		public boolean contains(Node node, boolean inclusive) {
			return contains(node.lat(), node.lon(), inclusive);
		}
		
		public String toString() {
			return id + "\n\tBounds:\t" + bounds.format()
				+ "\n\tCenter:\t" + CoordUtils.format(
						center.lat(), center.lon())
				+ "\n\tArea:\t" + CoordUtils.format(area, 2);
		}
		
		public Tile(String id, BoundingBox bounds) {
			if (!bounds.isValid())
				throw new IllegalArgumentException(
						"Failed to generate tile " + id
						+ ": Invalid bounding box");
			this.id = id;
			this.bounds = bounds;
			
			this.center = Point.from(bounds.getCenter());
			
			// Determine area
			double lonMeters = CoordUtils.distanceInMeters(
					center.lat(), bounds.getW(),
					center.lat(), bounds.getE());
			double latMeters = CoordUtils.distanceInMeters(
					bounds.getS(), center.lon(),
					bounds.getN(), center.lon());
			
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
			BoundingBox bbox) {
		if (!bbox.isValid())
			throw new IllegalArgumentException(
					"Failed to generate grid: Invalid bounding box");
		
		int rows = (int) ((bbox.getN() - bbox.getS()) / tileWidth);
		int columns = (int) (
				CoordUtils.deltaLongitude(bbox.getW(), bbox.getE())
				/ tileWidth);
		tiles = new Tile[rows][columns];
		
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < columns; j++) {
				String id = "" + i + "_" + j;
				BoundingBox bounds = new BoundingBox();
				bounds.setS(bbox.getS() + i * tileHeight);
				bounds.setW(bbox.getW() + j * tileWidth);
				bounds.setN(bounds.getS() + tileHeight);
				bounds.setE(bounds.getW() + tileWidth);
				tiles[i][j] = new Tile(id, bounds);
			}
		}
	}
}
