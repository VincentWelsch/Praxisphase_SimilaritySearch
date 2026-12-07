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
		List<Position2D> copy = new ArrayList<Position2D>(nodes);
		if (copy == null || copy.size() < 4)
			throw new IllegalArgumentException("Could not clip way: "
					+ "Not enough nodes.");
		if (CRSUtils.distanceInMeters(tile.crs(), copy.get(0),
				copy.get(copy.size()-1)) > 0.1)
			throw new IllegalArgumentException("Could not clip way: "
					+ "No matching start and end nodes.");
		
		List<Position2D> inter;
		List<Boolean> isInside = new ArrayList<Boolean>();
		for (int j = 0; j < copy.size(); j++) isInside.add(false);
		isInside.set(0, tile.contains(copy.get(0), true));
		
		// Insert nodes on tile border, remove the ones outside
		int i = 0; // Note: for loops break when manipulating i
		while (i < copy.size()-1) {
			// Check if points within tile
			isInside.set(i+1, tile.contains(copy.get(i+1), true));
			if (isInside.get(i) && isInside.get(i+1)) {
				i++; continue;
			} 
			
			// Add intersections as new nodes
			inter = tile.getIntersection(copy.get(i),
					copy.get(i+1));
			
			// i and i+1 must not be corners (creates duplicates)
			// Note: Check added to getIntersection()
			copy.addAll(i+1, inter);
			for (int j = 0; j < copy.size() - isInside.size();)
				isInside.add(i+1, true); // Update isInside
			i += inter.size();
			i++;
		}
		
		// Get outside nodes closest to corners
		for (Position2D corner: tile.getCorners()) {
			if (CRSUtils.insidePolygon(corner, copy)) { // Inside way?
				int closest = 0;
				double minDist = CRSUtils.distanceInMeters(
						tile.crs(), copy.get(closest), corner);
				double dist;
				for (int j = 0; j < copy.size(); j++) {
					Position2D node = copy.get(j);
					if (!tile.contains(node, true)) {
						dist = CRSUtils.distanceInMeters(
								tile.crs(), copy.get(closest), corner);
						if (dist <= minDist) {
							closest = j;
							minDist = dist;
						}
					}
				}
				// Add corner node
				copy.add(closest, corner.clone());
				isInside.add(closest, true);
			}		
		}
		
		// Replace start
		if (!isInside.get(0)) {
			for (int j = 0; j < copy.size(); j++) {
				if (isInside.get(j)) { // First inside as new start
					copy.add(copy.get(j).clone());
					isInside.add(true);
					break;
				}
			}
		}
		
		// Remove outside nodes
		for (int j = copy.size()-1; j >= 0; j--) {
			if (!isInside.get(j)) copy.remove(j);
		}
		
		return copy;
	}
	
	public static Map<Landuse.Type, LanduseEntry> getLanduse(
			Tile tile, List<Way> ways) throws MismatchedDimensionException,
			TransformException, FactoryException {
		if (ways == null) throw new IllegalArgumentException(
				"Could not get Landuse: Empty ways.");
		
		Map<Landuse.Type, LanduseEntry> landuseMap;
		landuseMap = new HashMap<Landuse.Type, LanduseEntry>();
		double landuseTotal = 0.0;
		
		wayloop:
		for (Way way: ways) {
			if (way.type() != Way.Type.landuse
					&& way.type() != Way.Type.natural)
				continue wayloop;
			// Landuse
			Landuse.Type landuse = null;
			for (Tag tag: way.tags()) {
				if (tag.match("landuse") || tag.match("natural")) {
					landuse = Landuse.Type.fromString(tag.getValue());
					if (landuse == null) continue wayloop;
				}
			}
			
			// Area
			try {
				Polygon poly = CRSUtils.nodesToPolygon(clip(tile, way));
				if (poly.isEmpty()) continue wayloop;
				double area = poly.getArea();
				if (area <= 0) continue wayloop;
				
				if (!landuseMap.containsKey(landuse))
					landuseMap.put(landuse, new LanduseEntry(landuse));
				LanduseEntry currEntry = landuseMap.get(landuse);
				
				currEntry.addPolygon(poly);
				currEntry.addArea(area);
				// Note: Polygon could be used to calculate area ad hoc
				// However, this would inefficient for sorting
				landuseTotal += area;
			} catch(Exception e) {
				e.printStackTrace();
			}
		}

		// Landuse share
		if (landuseTotal > 0)
			for (LanduseEntry landuseEntry: landuseMap.values())
				landuseEntry.setAreaShare(
						landuseEntry.getArea() / landuseTotal);
		
		return landuseMap;
	}
}
