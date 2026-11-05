package business.Features;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.locationtech.jts.geom.Polygon;

import business.CRS.CRSUtils;
import business.Geo.Tag;
import business.Geo.Way;

public class Landuse {
	public static enum Type { 
		residential,
		industrial, construction,
		plant_nursery, farmland, farmyard, meadow,
		undefined,
		scrub, water, wood;
		// Note: Actual OSM tag for last 3 is "natural", not "landuse"
		
		public static Type fromString(String key) {
			for (Type type: Type.values())
				if (key.contentEquals(type.toString()))
					return type;
			return Type.undefined;
		}
	}
	
	public static List<Position2D> clip(Tile tile, Way way)
			throws MismatchedDimensionException, TransformException,
			FactoryException {
		return clip(tile, way.nodesToUtm());
	
	}
	
	public static List<Position2D> clip(Tile tile, List<Position2D> nodes)
			throws MismatchedDimensionException, TransformException,
			FactoryException {
		if (nodes == null || nodes.size() < 4)
			throw new IllegalArgumentException("Could not clip way: "
					+ "Not enough nodes.");
		if (CRSUtils.distanceInMeters(tile.crs(), nodes.getFirst(),
				nodes.getLast()) > 0.1)
			throw new IllegalArgumentException("Could not clip way: "
					+ "No matching start and end nodes.");
		
		List<Position2D> inter;
		List<Boolean> isInside = new ArrayList<Boolean>();
		for (int j = 0; j < nodes.size(); j++) isInside.add(false);
		isInside.set(0, tile.contains(nodes.getFirst(), true));
		
		// Insert nodes on tile border, remove the ones outside
		int i = 0; // Note: for loops break when manipulating i
		while (i < nodes.size()-1) {
			// Check if points within tile
			isInside.set(i+1, tile.contains(nodes.get(i+1), true));
			if (isInside.get(i) && isInside.get(i+1)) {
				i++; continue;
			} 
			
			// Add intersections as new nodes
			inter = tile.getIntersection(nodes.get(i),
					nodes.get(i+1));
			
			// i and i+1 must not be corners (creates duplicates)
			// Note: Check added to getIntersection()
			nodes.addAll(i+1, inter);
			for (int j = 0; j < nodes.size() - isInside.size();)
				isInside.add(i+1, true); // Update isInside
			i += inter.size();
			i++;
		}
		
		// Get outside nodes closest to corners
		for (Position2D corner: tile.getCorners()) {
			if (CRSUtils.insidePolygon(corner, nodes)) { // Inside way?
				System.out.println("Corner inside");
				int closest = 0;
				double minDist = CRSUtils.distanceInMeters(
						tile.crs(), nodes.get(closest), corner);
				double dist;
				for (int j = 0; j < nodes.size(); j++) {
					Position2D node = nodes.get(j);
					if (!tile.contains(node, true)) {
						dist = CRSUtils.distanceInMeters(
								tile.crs(), nodes.get(closest), corner);
						if (dist <= minDist) {
							closest = j;
							minDist = dist;
						}
					}
				}
				// Add corner node
				nodes.add(closest, corner.clone());
				isInside.add(closest, true);
			}		
		}
		
		// Replace start
		if (!isInside.getFirst()) {
			for (int j = 0; j < nodes.size(); j++) {
				if (isInside.get(j)) { // First inside as new start
					nodes.add(nodes.get(j).clone());
					isInside.add(true);
					break;
				}
			}
		}
		
		// Remove outside nodes
		for (int j = nodes.size()-1; j >= 0; j--)
			if (!isInside.get(j)) nodes.remove(j);
		return nodes;
	}
	
	public static Map<String, LanduseEntry> getLanduse(
			Tile tile, List<Way> ways) throws MismatchedDimensionException,
			TransformException, FactoryException {
		Map<String, LanduseEntry> landuseMap;
		landuseMap = new HashMap<String, LanduseEntry>();
		double landuseTotal = 0.0;
		
		wayloop:
		for (Way way: ways) {
			if (way.type() != Way.Type.landuse
					&& way.type() != Way.Type.natural)
				continue;
			// Landuse
			String landuse = null;
			for (Tag tag: way.tags()) {
				if (tag.match("landuse") || tag.match("natural")) {
					landuse = tag.getValue();
					if (landuse == null) continue wayloop;
				}
			}
			
			if (!landuseMap.containsKey(landuse))
				landuseMap.put(landuse, new LanduseEntry(landuse));
			LanduseEntry currEntry = landuseMap.get(landuse);
			
			// Area
			Polygon poly = CRSUtils.nodesToPolygon(clip(tile, way));
			double area = poly.getArea();
			currEntry.addPolygon(poly);
			currEntry.addArea(area);
			// Note: Polygon could be used to calculate area ad hoc
			// However, this would inefficient for sorting
			landuseTotal += area;
		}

		// Landuse share
		for (LanduseEntry landuseEntry: landuseMap.values())
			landuseEntry.setAreaShare(
					landuseEntry.getArea() / landuseTotal);
		
		return landuseMap;
	}
}
