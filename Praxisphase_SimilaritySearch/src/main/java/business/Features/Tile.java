package business.Features;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;

import business.CRS.CRSUtils;
import business.Geo.Point;

// Inner class
public record Tile(CoordinateReferenceSystem crs, String id, // Usually UTM
		double x0, double x1, double y0, double y1) implements Serializable {
	private static final long serialVersionUID = 1L;
	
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
	
	public boolean isCorner(Position2D pos) {
		return CRSUtils.shareCRS(crs, pos)
				&& (pos.x == x0 || pos.x == x1)
				&& (pos.y == y0 || pos.y == y1);
	}
	
	public boolean isOnBorder(Position2D pos) {
		if (!CRSUtils.shareCRS(crs, pos)) return false;
		if ((pos.x == x0 || pos.x == x1) && (pos.y >= y0 && pos.y <= y1))
			return true; // Western or eastern border
		if ((pos.y == y0 || pos.y == y1) && (pos.x >= x0 && pos.x <= x1)) 
			return true; // Southern or northern border
		return false;
	}
	
	public List<Position2D> getIntersection(Position2D pos0,
			Position2D pos1) {
		List<Position2D> nodes = new ArrayList<Position2D>();
		
		// Connection identical to tile edge
		if (pos0.x == pos1.x || pos0.y == pos1.y) {
			Position2D[] corners = getCorners();
			// Find corner pair
			for (int i = 0; i < 4; i++) {
				boolean isVertical = (corners[i].x == corners[(i+1)%4].x);
				if ((isVertical // Shared x -> vertical
						&& pos0.x == pos1.x
						&& pos0.x == corners[i].x)
						|| (!isVertical // Shared y -> horizontal
								&& pos0.y == pos1.y
								&& pos0.y == corners[i].y)) {
					nodes.add(corners[i]);
					nodes.add(corners[(i+1)%4]);
					return nodes;
				}
			}
		}
		
		// Connection intersects with one or two edges
		Coordinate[] intersection;
		GeometryFactory gmf = new GeometryFactory();
		LineString tileLine = gmf.createLineString(getShell());
		LineString line = gmf.createLineString(new Coordinate[] {
				new Coordinate(pos0.x, pos0.y),
				new Coordinate(pos1.x, pos1.y)});
		
		intersection = tileLine.intersection(line).getCoordinates();
		for (Coordinate coord: intersection) {
			if (coord.x == pos0.x && coord.y == pos0.y) continue;
			if (coord.x == pos1.x && coord.y == pos1.y) continue;
			nodes.add(CRSUtils.toPos(crs, coord.x, coord.y));
		}
		return nodes;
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
	
	public Position2D getCenter() {
		double tileWidth = x1 - x0;
		double tileHeight = y1 - y0;
		return new Position2D(crs,
				x0 + tileWidth / 2,
				y0 + tileHeight / 2);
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
		
		Position2D centerPos = getCenter();
		double centerX = centerPos.x;
		double centerY = centerPos.y;
		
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
	
	public static Tile fromGeoCenterPoint(
			String id, Position2D pos, double inradius)
					throws MismatchedDimensionException,
					TransformException, FactoryException {
		Position2D utmPos = CRSUtils.geoToUtm(pos);
		
		return new Tile(CRSUtils.defaultUtm.crs, id,
				utmPos.x-inradius, utmPos.x+inradius,
				utmPos.y-inradius, utmPos.y+inradius);
	}
}