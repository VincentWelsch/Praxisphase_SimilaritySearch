package business.Object;

import business.CoordUtils;

public record Point(double lat, double lon) {
	public static Point from(double latitude, double longitude) {
		CoordUtils.validate(latitude, longitude);
		return new Point(latitude, longitude);
	}
	
	public static Point from(double[] point) {
		if (point != null && point.length == 2)
			return new Point(point[0], point[1]);
		throw new IllegalArgumentException(
				"Could not construct point: Invalid input array");
	}
}
