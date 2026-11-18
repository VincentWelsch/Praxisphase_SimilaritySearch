package bt;

import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;

public class PrecisionTest {
	private static void conversionFromUtmTest(double x, double y) {
		Position2D utmPos = new Position2D(
				CRSUtils.defaultUtm.crs, x, y);
		try {
			Position2D geoPos = CRSUtils.utmToGeo(utmPos);
			utmPos = CRSUtils.geoToUtm(geoPos);
			
			System.out.println("utmPos:\t" + utmPos.x + "\t" + utmPos.y);
			System.out.println("geoPos:\t" + geoPos.x + "\t" + geoPos.y);
			System.out.println("utmPos:\t" + utmPos.x + "\t" + utmPos.y);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		System.out.println("--- conversionFromUtmTest() ---");
		conversionFromUtmTest(1_000.0, 1_000.0);
		System.out.println("--- conversionFromUtmTest() ---");
		conversionFromUtmTest(380_000.0, 5_700_000.0);
	}

}
