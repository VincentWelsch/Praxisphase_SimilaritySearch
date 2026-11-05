package bt;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Features.Landuse;
import business.Features.Tile;
import business.Geo.Way;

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
	
	private static void getIntersectionTest() {
		CoordinateReferenceSystem crs = CRSUtils.defaultUtm.crs;
		Tile tile = new Tile(crs, "test_tile", 1000.0, 1010.0, 1000.0, 1010.0);
		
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
	
	public static void main(String[] args) {
		/*System.out.println("--- crsUtilsSysFactoryTest() ---");
		crsUtilsSysFactoryTest();
		System.out.println("--- landuseFromStringTest() ---");
		landuseFromStringTest();*/
		System.out.println("--- landuseClipTest() ---");
		landuseClipTest();
	}

}
