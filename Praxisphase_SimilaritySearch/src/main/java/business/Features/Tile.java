package business.Features;

import java.util.List;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.geometry.Position2D;
import org.locationtech.jts.geom.Coordinate;

import business.Geo.Point;

// Inner class
public record Tile(CoordinateReferenceSystem crs, String id,
		double x0, double x1, double y0, double y1) {
	
	public boolean contains(double x, double y, boolean inclusive) {
		if (x >= x0 && (x < x1 || (inclusive && x == x1))
				&& y >= y0 && (y < y1 || (inclusive && y == y1)))
			return true;
		return false;
	}
	
	public boolean contains(Point point, boolean inclusive) {
		return contains(point.lon(), point.lat(), inclusive);
	}
	
	public boolean contains(Position2D pos, boolean inclusive) {
		return contains(pos.x, pos.y, inclusive);
	}
	
	public List<Position2D> getIntersection(Position2D pos0,
			Position2D pos1) {
		return null;
	}
	
	/**
	 * @return String in the format "id, x0, y0, x1, y1"
	 */
	public String toString() {
		return String.format("%s, %s, %s, %s, %s;",
				id, x0, y0, x1, y1);
	}
	
	/**
	 * @return shell with last entry equal to first
	 */
	public Coordinate[] getShell() {
		return  new Coordinate[] {
				new Coordinate(x1, y1),
				new Coordinate(x0, y1),
				new Coordinate(x0, y0),
				new Coordinate(x1, y0),
				new Coordinate(x1, y1) // Repeat
		};
	}
	
	/**
	 * @return corners counter-clockwise as 4 points in tile's CRS
	 */
	public Position2D[] getCorners() {
		Position2D[] corners = new Position2D[] {
				new Position2D(crs, x1, y1), // Q1
				new Position2D(crs, x0, y1), // Q2
				new Position2D(crs, x0, y0), // Q3
				new Position2D(crs, x1, y0)}; // Q4
		return corners;
	}
	
	/** Generates 4 tiles that overlap with this one.
	 * They are offset half this tile's width and height
	 * to include the surrounding area. Used to make a
	 * tile's features more robust.
	 * 
	 * @return Tile array with 4 elements (NE, NW, SW, SE)
	 */
	public Tile[] getOverlap() {
		Tile[] tiles = new Tile[4];
		double tileWidth = x1 - x0;
		double tileHeight = y1 - y0;
		
		double centerX = x0 + tileWidth / 2;
		double centerY = y0 + tileHeight / 2;
		
		double outerX0 = x0 - tileWidth;
		double outerX1 = x1 + tileWidth;
		double outerY0 = y0 - tileHeight;
		double outerY1 = y1 + tileHeight;
		
		tiles[0] = new Tile(crs, id + "_Q1", centerX, outerX1, centerY, outerY1);
		tiles[1] = new Tile(crs, id + "_Q2", outerX0, centerX, centerY, outerY1);
		tiles[2] = new Tile(crs, id + "_Q3", outerX0, centerX, outerY0, centerY);
		tiles[3] = new Tile(crs, id + "_Q4", centerX, outerX1, outerY0, centerY);
		return tiles;
	}
}