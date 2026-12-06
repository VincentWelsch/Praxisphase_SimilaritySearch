package business.Features;

import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;

import business.CRS.CRSUtils;
import business.Geo.Way;

public class Building {
	public static boolean containsMajority(Polygon tilePoly, Polygon buildPoly)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		if (!tilePoly.intersects(buildPoly)) return false;
		Geometry intersection = tilePoly.intersection(buildPoly);
		return intersection.getArea() / buildPoly.getArea() > 0.5;
	}
	
	public static BuildingsEntry getBuildingsEntry(Tile tile, List<Way> ways)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		if (ways == null) throw new IllegalArgumentException(
				"Could not get BuildingsEntry: Empty ways.");
		
		BuildingsEntry buildEntry = new BuildingsEntry();
		Polygon tilePoly = CRSUtils.shellToPolygon(tile.getShell());
		
		for (Way way: ways) {
			if (way.type() != Way.Type.building) continue;
			Polygon buildPoly = null;
			try {
				buildPoly = way.nodesToUtmPolygon();
				if (!containsMajority(tilePoly, buildPoly)) continue;
				buildEntry.addBuild(buildPoly);
			} catch(Exception e) {
				System.out.println("Could not add building: "
						+ "No valid polygon.");
			}
		}
		
		buildEntry.calcAll();
		return buildEntry;
	}
}
