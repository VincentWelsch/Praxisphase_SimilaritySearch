package bt;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.referencing.operation.TransformException;

import business.Geo.CoordUtils;

public class CoordinateUtilsTest {
	
	private static void boundingBoxHorizontalAccuracyTest(int step) throws TransformException {
		double lat;
		double lon = 7.0;
		for (int i = 0; i < 90; i += step) {
			lat = (double) i;
			
			double[] bbDeg = CoordUtils.getBoundingBoxDeg(lat, lon, 1.0);
			double[] bbM = CoordUtils.getBoundingBoxMeters(lat, lon,
					CoordUtils.distanceInMeters(lat, lon, lat, lon + 1.0));
			
			System.out.println("Lat: " + lat
					+ "\n\tbbDeg: " + CoordUtils.distanceInMeters(lat, lon, bbDeg[3], lon + 1.0)
					+ "\n\t  bbM: " + CoordUtils.distanceInMeters(lat, lon, bbM[3], lon + 1.0)
					+ "\n\t  err: " + CoordUtils.format(Math.abs(bbDeg[3] - bbM[3]), 6)
					);
		}
	}
	
	private static void boundingBoxVerticalAccuracyTest(int step) throws TransformException {
		double lat = 0;
		double lon = 0;
		for (int i = 0; i < 90; i += step) {
			lat = (double) i;
			
			double[] bbDeg = CoordUtils.getBoundingBoxDeg(lat, lon, 1.0);
			double[] bbM = CoordUtils.getBoundingBoxMeters(lat, lon,
					CoordUtils.distanceInMeters(lat, lon, lat + 1.0, lon));
			
			System.out.println("Lat: " + lat
					+ "\n\tbbDeg: " + CoordUtils.distanceInMeters(lat, lon, lat, bbDeg[2])
					+ "\n\t  bbM: " + CoordUtils.distanceInMeters(lat, lon, lat, bbM[2])
					+ "\n\t  err: " + CoordUtils.format(Math.abs(bbDeg[2] - bbM[2]), 6)
					);
		}
	}
	
	private static void distanceToMetersAccuracyTest() throws TransformException {
		double trueCircumference = 2 * Math.PI * CoordUtils.EARTH_RADIUS_METERS;
		
		double equator = CoordUtils.distanceInMeters(0, 0, 0, 1.0) * 360.0;
		System.out.println("Equator (360 steps): " + CoordUtils.format(equator, 2)
				+ "\n\ttruth: " + CoordUtils.format(trueCircumference, 2)
				+ "\n\t  err: " + CoordUtils.format(Math.abs(trueCircumference - equator), 2)
				);
		
		equator = CoordUtils.distanceInMeters(0, 0.0, 0, -180.0) * 2.0;
		System.out.println("Equator (2 steps): " + CoordUtils.format(equator, 2)
				+ "\n\ttruth: " + CoordUtils.format(trueCircumference, 2)
				+ "\n\t  err: " + CoordUtils.format(Math.abs(trueCircumference - equator), 2)
				);
	}
	
	private static void isWithinBoundsTest() {
		double[] bbox = CoordUtils.getBoundingBoxDeg(0, 0, 1);
		
		System.out.println("Inside, exclusive: "
				+ CoordUtils.isWithinBounds(0, 0, false, bbox)
				+ ", expected true");
		
		System.out.println("Inside, inclusive: "
				+ CoordUtils.isWithinBounds(0, 0, true, bbox)
				+ ", expected true");
		
		System.out.println("Border, exclusive: "
				+ CoordUtils.isWithinBounds(0, 1, false, bbox)
				+ ", expected false");
		
		System.out.println("Border, inclusive: "
				+ CoordUtils.isWithinBounds(0, 1, true, bbox)
				+ ", expected true");
		
		System.out.println("Outside, exclusive: "
				+ CoordUtils.isWithinBounds(0, 2, false, bbox)
				+ ", expected false");
		
		System.out.println("Outside, inclusive: "
				+ CoordUtils.isWithinBounds(0, 2, true, bbox)
				+ ", expected false");
	}

	public static void main(String[] args) {
		try {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		System.out.println("--- boundingBoxHorizontalAccuracyTest() ---");
		boundingBoxHorizontalAccuracyTest(75);
		System.out.println("--- boundingBoxVerticalAccuracyTest() ---");
		boundingBoxVerticalAccuracyTest(15);
		System.out.println("--- distanceToMetersAccuracyTest() ---");
		distanceToMetersAccuracyTest();
		System.out.println("--- isWithinBoundsTest() ---");
		isWithinBoundsTest();
		} catch(Exception e) {}
	}
}