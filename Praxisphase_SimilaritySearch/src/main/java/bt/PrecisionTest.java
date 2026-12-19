package bt;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Geo.UserBoundingBox;

public class PrecisionTest {
	private static void conversionFromUtmTest(double x, double y) {
		Position2D utmPos = new Position2D(
				CRSUtils.defaultUtm.crs, x, y);
		try {
			System.out.println("utmPos:\t" + utmPos.x + "\t" + utmPos.y);
			Position2D geoPos = CRSUtils.utmToGeo(utmPos);
			utmPos = CRSUtils.geoToUtm(geoPos);
			System.out.println("geoPos:\t" + geoPos.x + "\t" + geoPos.y);
			System.out.println("utmPos:\t" + utmPos.x + "\t" + utmPos.y);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void boundingBoxFromMetersTest() {
		try {
			Position2D geoPos = CRSUtils.toGeoPos(51.164767, 7.023858);
			Position2D utmPos = CRSUtils.geoToUtm(geoPos);
			utmPos.setCoordinateReferenceSystem(CRSUtils.defaultUtm.crs);
			System.out.println("Original Geo point:\t" + geoPos);
			System.out.println("Original UTM point:\t" + utmPos);
			
			UserBoundingBox geoBBox = UserBoundingBox
					.fromMeters(51.1541956, 6.9927131, 200);
			System.out.println("\nGeo BBox center:\t" + geoBBox.getCenter());
			// System.out.println(geoBBox.toBounds(CRSUtils.defaultGeo.crs));
			// System.out.println(geoBBox.format());
			
			UserBoundingBox geoToUtmBBox = UserBoundingBox
					.fromSuper(geoBBox.toBounds(CRSUtils.defaultUtm.crs));
			System.out.println("\nUTM BBox (from Geo) center:\t" + geoToUtmBBox.getCenter());
			// System.out.println(geoToUtmBBox.toBounds(CRSUtils.defaultUtm.crs));
			// System.out.println(geoToUtmBBox.getCoordinateReferenceSystem().toString());
			// System.out.println(geoToUtmBBox.format());
			
			UserBoundingBox utmBBox = UserBoundingBox
					.fromMeters(utmPos, 200);
			System.out.println("\nUTM BBox center:\t" + utmBBox.getCenter());
			// System.out.println(utmBBox.toBounds(CRSUtils.defaultUtm.crs));
			// System.out.println(utmBBox.getCoordinateReferenceSystem().toString());
			/* System.out.println(geoToUtmBBox.getCoordinateReferenceSystem()
					.equals(utmBBox.getCoordinateReferenceSystem()));*/ // Is true
			// System.out.println(utmBBox.format());
			
			UserBoundingBox utmToGeoBBox = UserBoundingBox
					.fromSuper(utmBBox.toBounds(CRSUtils.defaultGeo.crs));
			System.out.println("\nGeo BBox (from UTM) center:\t" + utmToGeoBBox.getCenter());
			// System.out.println(utmToGeoBBox.toBounds(CRSUtils.defaultGeo.crs));
			// System.out.println(utmToGeoBBox.format());
			
			// Widths
			System.out.println("\ngeoBBox width:     " + geoBBox.getWidthInMeters());
			System.out.println("geoToUtmBBox width:  " + geoToUtmBBox.getWidthInMeters());
			System.out.println("utmBBox width:       " + utmBBox.getWidthInMeters());
			System.out.println("utmToGeoBBox width:  " + utmToGeoBBox.getWidthInMeters());
			
			// Heights
			System.out.println("\ngeoBBox height:    " + geoBBox.getHeightInMeters());
			System.out.println("geoToUtmBBox height: " + geoToUtmBBox.getHeightInMeters());
			System.out.println("utmBBox height:      " + utmBBox.getHeightInMeters());
			System.out.println("utmToGeoBBox height: " + utmToGeoBBox.getHeightInMeters());
			
			// Tables
			/*System.out.println("\nOriginal Geo point:\t" + geoPos);
			System.out.println("Original UTM point:\t" + utmPos);
			
			System.out.println("\ngeoBBox");
			System.out.println("minX\t\t\tcenterX\t\t\tmaxX");
			System.out.println("" + geoBBox.getMinX() + "\t"
					+ geoBBox.getCenterX() + "\t" + geoBBox.getMaxX());
			System.out.println("minY\t\t\tcenterY\t\t\tmaxY");
			System.out.println("" + geoBBox.getMinY() + "\t"
					+ geoBBox.getCenterY() + "\t" + geoBBox.getMaxY());
			
			System.out.println("\ngeoToUtmBBox");
			System.out.println("minX\t\t\tcenterX\t\t\tmaxX");
			System.out.println("" + geoToUtmBBox.getMinX() + "\t"
					+ geoToUtmBBox.getCenterX() + "\t" + geoToUtmBBox.getMaxX());
			System.out.println("minY\t\t\tcenterY\t\t\tmaxY");
			System.out.println("" + geoToUtmBBox.getMinY() + "\t"
					+ geoToUtmBBox.getCenterY() + "\t" + geoToUtmBBox.getMaxY());
			
			System.out.println("\nutmBBox");
			System.out.println("minX\t\t\tcenterX\t\t\tmaxX");
			System.out.println("" + utmBBox.getMinX() + "\t"
					+ utmBBox.getCenterX() + "\t" + utmBBox.getMaxX());
			System.out.println("minY\t\t\tcenterY\t\t\tmaxY");
			System.out.println("" + utmBBox.getMinY() + "\t"
					+ utmBBox.getCenterY() + "\t" + utmBBox.getMaxY());
			
			System.out.println("\nutmToGeoBBox");
			System.out.println("minX\t\t\tcenterX\t\t\tmaxX");
			System.out.println("" + utmToGeoBBox.getMinX() + "\t"
					+ utmToGeoBBox.getCenterX() + "\t" + utmToGeoBBox.getMaxX());
			System.out.println("minY\t\t\tcenterY\t\t\tmaxY");
			System.out.println("" + utmToGeoBBox.getMinY() + "\t"
					+ utmToGeoBBox.getCenterY() + "\t" + utmToGeoBBox.getMaxY());*/
			
			// Center diff
			System.out.println("\nOriginal Geo point:\t"
						+ geoPos.x + "\t\t" + geoPos.y);
			System.out.println("Center of geoBBox:\t"
						+ geoBBox.getCenterX() + "\t\t" + geoBBox.getCenterY());
			System.out.println(String.format("\t\terr:\t%.8f\t\t%.8f",
						geoPos.x - geoBBox.getCenterX(),
						geoPos.y - geoBBox.getCenterY()));
			System.out.println("Center of utmToGeoBBox:\t"
					+ utmToGeoBBox.getCenterX() + "\t" + utmToGeoBBox.getCenterY());
			System.out.println(String.format("\t\terr:\t%.8f\t\t%.8f",
					geoPos.x - utmToGeoBBox.getCenterX(),
					geoPos.y - utmToGeoBBox.getCenterY()));
			
			System.out.println("\nOriginal UTM point:\t"
						+ utmPos.x + "\t" + utmPos.y);
			System.out.println("Center of utmBBox:\t"
					+ utmBBox.getCenterX() + "\t" + utmBBox.getCenterY());
			System.out.println(String.format("\t\terr:\t%.6f\t\t%.6f",
					utmPos.x - utmBBox.getCenterX(),
					utmPos.y - utmBBox.getCenterY()));
			System.out.println("Center of geoToUtmBBox:\t"
					+ geoToUtmBBox.getCenterX() + "\t" + geoToUtmBBox.getCenterY());
			System.out.println(String.format("\t\terr:\t%.6f\t\t%.6f",
					utmPos.x - geoToUtmBBox.getCenterX(),
					utmPos.y - geoToUtmBBox.getCenterY()));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		
		/*System.out.println("--- conversionFromUtmTest() ---");
		conversionFromUtmTest(1_000.0, 1_000.0);
		System.out.println("--- conversionFromUtmTest() ---");
		conversionFromUtmTest(380_000.0, 5_700_000.0);*/
		
		System.out.println("--- boundingBoxFromMetersTest() ---");
		boundingBoxFromMetersTest();
		
		/*
		try {
			System.out.println(CRSUtils.utmToGeo(new Position2D(CRSUtils.defaultUtm.crs,
					359934.2603115749, 5672643.812101218)));
			System.out.println(CRSUtils.utmToGeo(new Position2D(CRSUtils.defaultUtm.crs,
					359935.25790618197, 5672634.749325496)));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		*/
	}

}
