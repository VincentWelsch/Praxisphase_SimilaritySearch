package bt;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.locationtech.jts.geom.Polygon;

import business.CRS.CRSUtils;
import business.Features.Building;
import business.Features.BuildingsEntry;
import business.Features.EntryType;
import business.Features.FeaturesIO;
import business.Features.Landuse;
import business.Features.LanduseEntry;
import business.Features.Street;
import business.Features.StreetEntry;
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import business.Geo.CoordUtils;
import business.Geo.Tag;
import business.Geo.Way;
import business.OSMnx.Request.NetworkType;
import business.Overpass.Element.Area;
import business.Overpass.Element.Type;
import business.Overpass.Parser;
import business.Overpass.Request;
import business.Overpass.Request.ResponseUsage;

public class FeaturesTest {
	private static void crsUtilsSysFactoryTest() {
		System.out.println("Authority 1234 is null? "
				+ (CRSUtils.Sys.factory("1234") == null));
		System.out.println("Authority EPSG:25832 is null? "
				+ (CRSUtils.Sys.factory("EPSG:25832") == null));
	}
	
	private static void landuseFromStringTest() {
		System.out.println("Landuse test is undefined? "
				+ (Landuse.Type.fromString("test") == Landuse.Type.undefined));
		System.out.println("Landuse industrial is undefined? "
				+ (Landuse.Type.fromString("industrial") == Landuse.Type.undefined));
		System.out.println("Landuse wood is undefined? "
				+ (Landuse.Type.fromString("wood") == Landuse.Type.undefined));
	}
	
	private static void printShape(Tile tile, List<Position2D> shape) {
		List<Position2D> cNodes;
		try {
			cNodes = Landuse.clip(tile, shape);
			System.out.println("Nodes count " + cNodes.size());
			for (Position2D node: cNodes)
				System.out.println("\t" + node.x + " " + node.y);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void landuseClipTest() {
		CoordinateReferenceSystem crs = CRSUtils.defaultUtm.crs;
		
		Tile tile = new Tile(crs, "test_tile", 1000.0, 1010.0, 1000.0, 1010.0);
		
		// Rect containing half
		List<Position2D> shape0 = new ArrayList<Position2D>();
		shape0.add(new Position2D(crs, 1000.0, 990.0)); // Bottom left
		shape0.add(new Position2D(crs, 1005.0, 990.0)); // Bottom right
		shape0.add(new Position2D(crs, 1005.0, 1020.0)); // Top right
		shape0.add(new Position2D(crs, 1000.0, 1020.0)); // Top left
		shape0.add(new Position2D(crs, 1000.0, 990.0)); // Repeat
		
		// Congruent sqaure
		List<Position2D> shape1 = new ArrayList<Position2D>();
		shape1.add(new Position2D(crs, 1000.0, 1000.0)); // Bottom left
		shape1.add(new Position2D(crs, 1010.0, 1000.0)); // Bottom right
		shape1.add(new Position2D(crs, 1010.0, 1010.0)); // Top right
		shape1.add(new Position2D(crs, 1000.0, 1010.0)); // Top left
		shape1.add(new Position2D(crs, 1000.0, 1000.0)); // Repeat
		
		// Sqaure with displaced one corner
		List<Position2D> shape2 = new ArrayList<Position2D>();
		shape2.add(new Position2D(crs, 1000.0, 1000.0)); // Bottom left
		shape2.add(new Position2D(crs, 1015.0, 995.0)); // Bottom right
		shape2.add(new Position2D(crs, 1010.0, 1010.0)); // Top right
		shape2.add(new Position2D(crs, 1000.0, 1010.0)); // Top left
		shape2.add(new Position2D(crs, 1000.0, 1000.0)); // Repeat
		
		// Hoof shape
		List<Position2D> shape3 = new ArrayList<Position2D>();
		shape3.add(new Position2D(crs, 990.0, 1001.0)); // Bottom left outer
		shape3.add(new Position2D(crs, 1005.0, 1001.0)); // Bottom right outer
		shape3.add(new Position2D(crs, 1005.0, 1009.0)); // Top right outer
		shape3.add(new Position2D(crs, 990.0, 1009.0)); // Top left outer
		shape3.add(new Position2D(crs, 990.0, 1008.0)); // Top left inner
		shape3.add(new Position2D(crs, 1002.5, 1008.0)); // Top right inner
		shape3.add(new Position2D(crs, 1002.5, 1002.0)); // Bottom right inner
		shape3.add(new Position2D(crs, 990.0, 1002.0)); // Bottom left inner
		shape3.add(new Position2D(crs, 990.0, 1001.0)); // Repeat
		
		// Arrow head
		List<Position2D> shape4 = new ArrayList<Position2D>();
		shape4.add(new Position2D(crs, 995.0, 1005.0)); // Bottom left
		shape4.add(new Position2D(crs, 1001.0, 1000.0)); // Bottom right
		shape4.add(new Position2D(crs, 997.5, 1005.0)); // Top right
		shape4.add(new Position2D(crs, 1001.0, 1010.0)); // Top left
		shape4.add(new Position2D(crs, 995.0, 1005.0)); // Repeat
		
		printShape(tile, shape0);
		printShape(tile, shape1);
		printShape(tile, shape2);
		printShape(tile, shape3);
		printShape(tile, shape4);
	}
	
	private static void containsMajorityTest() {
		CoordinateReferenceSystem crs = CRSUtils.defaultUtm.crs;
		
		Tile tile = new Tile(crs, "test_tile", 1000.0, 1010.0, 1000.0, 1010.0);
		Polygon tilePoly = CRSUtils.shellToPolygon(tile.getShell());
		
		// 25%
		List<Position2D> shape0 = new ArrayList<Position2D>();
		shape0.add(new Position2D(crs, 998.0, 1008.0)); // Bottom left
		shape0.add(new Position2D(crs, 1002.0, 1008.0)); // Bottom right
		shape0.add(new Position2D(crs, 1002.0, 1012.0)); // Top right
		shape0.add(new Position2D(crs, 998.0, 1012.0)); // Top left
		shape0.add(new Position2D(crs, 998.0, 1008.0)); // Repeat
		
		// 50%
		List<Position2D> shape1 = new ArrayList<Position2D>();
		shape1.add(new Position2D(crs, 998.0, 1006.0)); // Bottom left
		shape1.add(new Position2D(crs, 1002.0, 1006.0)); // Bottom right
		shape1.add(new Position2D(crs, 1002.0, 1010.0)); // Top right
		shape1.add(new Position2D(crs, 998.0, 1010.0)); // Top left
		shape1.add(new Position2D(crs, 998.0, 1006.0)); // Repeat
		
		// 75%
		List<Position2D> shape2 = new ArrayList<Position2D>();
		shape2.add(new Position2D(crs, 999.0, 1006.0)); // Bottom left
		shape2.add(new Position2D(crs, 1003.0, 1006.0)); // Bottom right
		shape2.add(new Position2D(crs, 1003.0, 1010.0)); // Top right
		shape2.add(new Position2D(crs, 999.0, 1010.0)); // Top left
		shape2.add(new Position2D(crs, 999.0, 1006.0)); // Repeat
		
		// 100%
		List<Position2D> shape3 = new ArrayList<Position2D>();
		shape3.add(new Position2D(crs, 1000.0, 1000.0)); // Bottom left
		shape3.add(new Position2D(crs, 1004.0, 1000.0)); // Bottom right
		shape3.add(new Position2D(crs, 1004.0, 1004.0)); // Top right
		shape3.add(new Position2D(crs, 1000.0, 1004.0)); // Top left
		shape3.add(new Position2D(crs, 1000.0, 1000.0)); // Repeat
		
		try {
			System.out.println(" 25% is majority: " + Building.containsMajority(
					tilePoly, CRSUtils.nodesToPolygon(shape0)));
			System.out.println(" 50% is majority: " + Building.containsMajority(
					tilePoly, CRSUtils.nodesToPolygon(shape1)));
			System.out.println(" 75% is majority: " + Building.containsMajority(
					tilePoly, CRSUtils.nodesToPolygon(shape2)));
			System.out.println("100% is majority: " + Building.containsMajority(
					tilePoly, CRSUtils.nodesToPolygon(shape3)));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static BuildingsEntry getBuildingsEntryTest() {
		CoordinateReferenceSystem crs = CRSUtils.defaultUtm.crs;
		
		Tile tile = new Tile(crs, "test_tile", 1000.0, 1010.0, 1000.0, 1010.0);
		List<Way> ways = new ArrayList<Way>();
		
		try {
			// 75%
			List<Position2D> shape0 = new ArrayList<Position2D>();
			shape0.add(CRSUtils.utmToGeo(new Position2D(crs, 999.0, 1006.0))); // Bottom left
			shape0.add(CRSUtils.utmToGeo(new Position2D(crs, 1003.0, 1006.0))); // Bottom right
			shape0.add(CRSUtils.utmToGeo(new Position2D(crs, 1003.0, 1010.0))); // Top right
			shape0.add(CRSUtils.utmToGeo(new Position2D(crs, 999.0, 1010.0))); // Top left
			shape0.add(CRSUtils.utmToGeo(new Position2D(crs, 999.0, 1006.0))); // Repeat
			UserBoundingBox bounds0 = new UserBoundingBox(new double[] {0,0,0,0});
			List<Tag> tags0 = new ArrayList<Tag>();
			tags0.add(new Tag("building", "yes"));
			
			// 100%
			List<Position2D> shape1 = new ArrayList<Position2D>();
			shape1.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1000.0))); // Bottom left
			shape1.add(CRSUtils.utmToGeo(new Position2D(crs, 1005.0, 1000.0))); // Bottom right
			shape1.add(CRSUtils.utmToGeo(new Position2D(crs, 1005.0, 1005.0))); // Top right
			shape1.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1005.0))); // Top left
			shape1.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1000.0))); // Repeat
			UserBoundingBox bounds1 = new UserBoundingBox(new double[] {0,0,0,0});
			List<Tag> tags1 = new ArrayList<Tag>();
			tags1.add(new Tag("building", "yes"));
			
			// No building tag
			List<Position2D> shape2 = new ArrayList<Position2D>();
			shape2.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1000.0))); // Bottom left
			shape2.add(CRSUtils.utmToGeo(new Position2D(crs, 1004.0, 1000.0))); // Bottom right
			shape2.add(CRSUtils.utmToGeo(new Position2D(crs, 1004.0, 1006.0))); // Top right
			shape2.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1006.0))); // Top left
			shape2.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1000.0))); // Repeat
			UserBoundingBox bounds2 = new UserBoundingBox(new double[] {0,0,0,0});
			List<Tag> tags2 = new ArrayList<Tag>();
			// tags2.add(new Tag("building", "yes"));
			
			// No building way type
			List<Position2D> shape3 = new ArrayList<Position2D>();
			shape3.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1000.0))); // Bottom left
			shape3.add(CRSUtils.utmToGeo(new Position2D(crs, 1004.0, 1000.0))); // Bottom right
			shape3.add(CRSUtils.utmToGeo(new Position2D(crs, 1004.0, 1004.0))); // Top right
			shape3.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1004.0))); // Top left
			shape3.add(CRSUtils.utmToGeo(new Position2D(crs, 1000.0, 1000.0))); // Repeat
			UserBoundingBox bounds3 = new UserBoundingBox(new double[] {0,0,0,0});
			List<Tag> tags3 = new ArrayList<Tag>();
			tags3.add(new Tag("building", "yes"));
			
			ways.add(new Way("test_shape0", Way.Type.building, bounds0, shape0, tags0));
			ways.add(new Way("test_shape1", Way.Type.building, bounds1, shape1, tags1));
			ways.add(new Way("test_shape2", Way.Type.building, bounds2, shape2, tags2));
			ways.add(new Way("test_shape3", Way.Type.street, bounds3, shape3, tags3));
			
			System.out.println("Ways size: " + ways.size());
			BuildingsEntry be = Building.getBuildingsEntry(tile, ways);
			System.out.println("BE count: " + be.getCount());
			System.out.println("BE area:  " + be.getArea());
			System.out.println("BE circ:  " + be.getCirc());
			System.out.println("BE avg area: " + be.getAvgArea());
			System.out.println("BE avg circ: " + be.getAvgCirc());
			System.out.println("BE med area: " + be.getMedArea());
			System.out.println("BE med circ: " + be.getMedCirc());
			System.out.println("BE var area: " + be.getVarArea());
			System.out.println("BE var circ: " + be.getVarCirc());
			System.out.println("BE keys:  " + be.formatKeys(", ", ";"));
			System.out.println("BE vals:  " + be.format(", ", ";"));
			return be;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	private static StreetEntry getStreetEntryTest() {
		UserBoundingBox bbox;
		try {
			bbox = UserBoundingBox.fromMeters(51.1856420, 7.0568702, 50);
		
			List<String> places = new ArrayList<String>();
			places.add("Solingen");
			StreetEntry entry = Street.getStreetEntry(bbox, business.OSMnx.Request
					.formatPlaces(places), NetworkType.drive);
			// System.out.println("" + entry.getCircuityAvg());
			return entry;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	
	private static void featureIOBuildingTest(BuildingsEntry be) {
		try {
			double[] bbox = CoordUtils
					.getBoundingBoxMeters(51.1541956, 6.9927131, 100);
			Tile tile = new Tile(
					CRSUtils.defaultGeo.crs, "test",
					bbox[1], bbox[3], // x0, x1
					bbox[0], bbox[2]); // y0, y1
			
			System.out.println("Area: " + be.getArea());
			FeaturesIO.entryToFile(EntryType.building, be, tile);
			BuildingsEntry input = (BuildingsEntry) FeaturesIO.entryFromFile(EntryType.building, tile);
			System.out.println("Area from input: " + input.getArea());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void featureIOStreetTest(StreetEntry se) {
		try {
			double[] bbox = CoordUtils
					.getBoundingBoxMeters(51.1541956, 6.9927131, 100);
			Tile tile = new Tile(
					CRSUtils.defaultGeo.crs, "test",
					bbox[1], bbox[3], // x0, x1
					bbox[0], bbox[2]); // y0, y1
			
			System.out.println("Edge length: " + se.getEdgeLengthTotal());
			FeaturesIO.entryToFile(EntryType.street, se, tile);
			StreetEntry input = (StreetEntry) FeaturesIO.entryFromFile(EntryType.street, tile);
			System.out.println("Edge length from input: " + input.getEdgeLengthTotal());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static LanduseEntry getLanduseEntryTest() {
		try {
			UserBoundingBox bbox = UserBoundingBox.fromMeters(51.1541956, 6.9927131, 200.0);
			Position2D geoPos = CRSUtils.toGeoPos(51.1541956, 6.9927131);
			Tile tile = Tile.fromGeoCenterPoint("test", geoPos, 200.0);
			System.out.println(tile.x0() + " " + tile.x1());
			System.out.println(tile.y0() + " " + tile.y1());
			
			List<Way> ways;
			Map<Landuse.Type, LanduseEntry> landuseEntries;
			
			Request req = new Request();
			req.addSearchArea("Solingen");
			req.setBoundingBox(bbox.toArray());
			req.addElement(Type.way, Area.bbox, new Tag("landuse"));
			
			HttpResponse<String> res = Request.sendRequest(req.buildQuery(90), 90).get();
			
			ways = Parser.parseWays(res.body());
			landuseEntries = Landuse.getLanduse(tile, ways);
			return landuseEntries.get(Landuse.Type.residential);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private static void featureIOLanduseTest(LanduseEntry le) {
		try {
			Position2D geoPos = CRSUtils.toGeoPos(51.1541956, 6.9927131);
			Tile tile = Tile.fromGeoCenterPoint("test", geoPos, 200.0);
			
			System.out.println("Area: " + le.getArea());
			FeaturesIO.entryToFile(EntryType.landuse, le, tile);
			LanduseEntry input = (LanduseEntry) FeaturesIO
					.entryFromFile(EntryType.landuse, Landuse.Type.residential, tile);
			System.out.println("Area from input: " + input.getArea());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		/*System.out.println("--- crsUtilsSysFactoryTest() ---");
		crsUtilsSysFactoryTest();
		System.out.println("--- landuseFromStringTest() ---");
		landuseFromStringTest();
		System.out.println("--- landuseClipTest() ---");
		landuseClipTest();*/
		
		/*System.out.println("--- containsMajorityTest() ---");
		containsMajorityTest();*/
		
		/*System.out.println("--- getBuildingsEntryTest() ---");
		BuildingsEntry be = getBuildingsEntryTest();
		System.out.println("--- featureIOBuildingTest() ---");
		featureIOBuildingTest(be);*/
		
		System.out.println("--- getStreetEntryTest() ---");
		StreetEntry se = getStreetEntryTest();
		System.out.println(se.getAll());
		/*System.out.println("--- featureIOStreetTest() ---");
		featureIOStreetTest(se);*/
		
		/*System.out.println("--- getLanduseEntryTest() ---");
		LanduseEntry le = getLanduseEntryTest();
		System.out.println("--- featureIOLanduseTest() ---");
		featureIOLanduseTest(le);*/
	}

}
