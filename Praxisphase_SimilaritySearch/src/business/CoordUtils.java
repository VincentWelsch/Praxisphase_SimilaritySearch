package business;

import java.util.Objects;

public class CoordUtils {
	public enum Unit { deg, rad, meter }
	public enum CD { // CardinalDirection
		s("south", MIN_LATITUDE, MAX_LATITUDE),
		w("west", MIN_LONGITUDE, MAX_LONGITUDE),
		n("north", MIN_LATITUDE, MAX_LATITUDE),
		e("east", MIN_LONGITUDE, MAX_LONGITUDE);
		
		private String desc;
		private double min;
		private double max;
		
		CD(String desc, double min, double max) {
			this.desc = desc;
			this.min = min;
			this.max = max;
		};
	}
	
	// WGS84 coordinates (EPSG:4326)
	public static final double MIN_LATITUDE = -90.0;
	public static final double MAX_LATITUDE = 90.0;
    public static final double MIN_LONGITUDE = -180.0;
    public static final double MAX_LONGITUDE = 180.0;
    
    public static final double EARTH_RADIUS_METERS = 6_371_000.0;
    
    // Validation
    public static boolean isValid(double num, CD cd) {
    	return Double.isFinite(num) && num >= cd.min && num <= cd.max;
    }
    
    public static void validate(double num, CD cd) {
    	if (!isValid(num, cd)) {
        	throw new IllegalArgumentException(
        			"Invalid " + cd.desc + ": " + num);
        }
    }
    
    /** Checks if point has valid coordinates
     * 
     * @param latitude
     * @param longitude
     * @return true if point is valid
     */
    public static boolean isValid(double latitude, double longitude) {
    	return Double.isFinite(latitude)
        		&& Double.isFinite(longitude)
        		&& latitude >= MIN_LATITUDE
        		&& latitude <= MAX_LATITUDE
        		&& longitude >= MIN_LONGITUDE
        		&& longitude <= MAX_LONGITUDE;
    }
    
    /** Checks if point has valid coordinates
     * 
     * @param latitude
     * @param longitude
     * @throws IllegalArgumentException if point is invalid
     */
    public static void validate(double latitude, double longitude) {
    	if (!isValid(latitude, longitude)) {
        	throw new IllegalArgumentException("Invalid coordinates: "
        			+ format(latitude, longitude, true, ", ", 6));
        }
    }
    
    /** Checks if bounding box has valid coordinates.
     * 
     * @param boundingBox as {south, west, north, east}
     * @return true if bounding box is valid
     */
    public static boolean isValidBoundingBox(double[] boundingBox) {
    	// {south, west, north, east}
    	return boundingBox != null
    			&& boundingBox.length == 4
    			&& isValid(boundingBox[0], boundingBox[1]) // south & west
    			&& isValid(boundingBox[2], boundingBox[3]) // north & east
    			&& boundingBox[0] < boundingBox[2] // south < north?
    			&& boundingBox[1] < boundingBox[3]; // west < east?
    }
    
    /** Checks if bounding box has valid coordinates.
     * 
     * @param boundingBox as {south, west, north, east}
     * @throws IllegalArgumentException if invalid
     */
    public static void validateBoundingBox(double[] boundingBox) {
    	if (!isValidBoundingBox(boundingBox)) {
    		if (boundingBox != null) {
	        	throw new IllegalArgumentException("Invalid bounding box:"
	        			+ " south=" + boundingBox[0]
	                    + " west=" + boundingBox[1]
	                    + " north=" + boundingBox[2]
	                    + " east=" + boundingBox[3]
	            		);
    		} else {
    			throw new IllegalArgumentException("Invalid bounding box: Empty array");
    		}
        }
    }
    
    // Utility
    /** Gets a bounding box around a point.
     * 
     * @param latitude
     * @param longitude
     * @param inradius in deg
     * @return bounding box
     */
    public static double[] getBoundingBoxDeg(
    		double latitude, double longitude, double inradius) {
    	validate(latitude, longitude);
    	
    	double[] boundingBox = new double[] {0.0, 0.0, 0.0, 0.0};
    	
    	// South & north
    	boundingBox[0] = Math.clamp(latitude - inradius, MIN_LATITUDE, MAX_LATITUDE);
    	boundingBox[2] = Math.clamp(latitude + inradius, MIN_LATITUDE, MAX_LATITUDE);
    	// West & east
    	boundingBox[1] = normalizeLongitude(longitude - inradius);
    	boundingBox[3] = normalizeLongitude(longitude + inradius);
    	
    	return boundingBox;
    }
    
    /** Gets a bounding box around a point.
     * 
     * @param latitude
     * @param longitude
     * @param inradius in meters
     * @return bounding box
     */
    public static double[] getBoundingBoxMeters(
    		double latitude, double longitude, double inradius) {
    	validate(latitude, longitude);
    	if (Math.abs(latitude) > 89.9)
    		throw new IllegalArgumentException(
    				"Invalid bounding box: Conversion is undefined at the poles");
    	if (inradius == 0)
    		throw new IllegalArgumentException(
    				"Invalid inradius: Inradius can not be 0");
    	
    	double[] boundingBox = new double[] {0.0, 0.0, 0.0, 0.0};
    	
    	// South & north
    	double deltaLat = Math.abs(metersToLat(inradius));
    	boundingBox[0] = Math.clamp(latitude - deltaLat, MIN_LATITUDE, MAX_LATITUDE);
    	boundingBox[2] = Math.clamp(latitude + deltaLat, MIN_LATITUDE, MAX_LATITUDE);
    	// West & east
    	double deltaLon = inradius / (111_412.84 * Math.cos(Math.toRadians(latitude)));
    	boundingBox[1] = normalizeLongitude(longitude - deltaLon);
    	boundingBox[3] = normalizeLongitude(longitude + deltaLon);
    	
    	return boundingBox;
    }
    
    public static double metersToLat(double meters) {
    	return meters / 111_132.92;
    }
    
    public static double metersToLon(double meters, double latitude) {
    	return meters / (111_412.84 * Math.cos(Math.toRadians(latitude)));
    }
    
    public static double normalizeLongitude(double longitude) {
    	if (!Double.isFinite(longitude))
    		throw new IllegalArgumentException("Illegal longitude: "
    				+ format(longitude, 6));
    	return ((longitude + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
    }
    
    /** Calculates the difference of two longitudes.
     * Respects the jump from 179° to -180°.
     * 
     * @param lon0 is lesser
     * @param lon1 is greater
     * @return
     */
    public static double deltaLongitude(
    		double lon0, double lon1) {
    	if (lon0 > lon1) throw new IllegalArgumentException(
    			"lon1 must be greater than lon0 or equal");
    	double directLon = lon1 - lon0;
		double lonOverNeg180 = (180 - lon1) + (180 - Math.abs(lon0));
		return Math.min(directLon, lonOverNeg180);
    }
    
    /** Checks if point is within a valid bounding box.
     * 
     * @param latitude
     * @param longitude
     * @param inclusive true if a point on north/east bounds should count
     * @param boundingBox as {south, west, north, east}
     * @return true if point is valid and within bounds
     */
    public static boolean isWithinBounds(
    		double latitude, double longitude,
    		boolean inclusive, double[] boundingBox) {
    	validate(latitude, longitude);
    	validateBoundingBox(boundingBox);
    	if (latitude >= boundingBox[0]
				&& (latitude < boundingBox[2]
						|| (inclusive && latitude == boundingBox[2]))
				&& longitude >= boundingBox[1]
				&& (longitude < boundingBox[3]
						|| (inclusive && longitude == boundingBox[3])))
			return true;
		return false;
    }
    
    public static double[] getCenter(BoundingBox bbox) {
    	if (!bbox.isValid())
			throw new IllegalArgumentException("Failed to get center: "
					+ "Invalid bounding box");
		double centerLat = bbox.getS() + (bbox.getN() - bbox.getS()) / 2;
		double centerLon = 
				CoordUtils.normalizeLongitude(bbox.getW() + CoordUtils
						.deltaLongitude(bbox.getW(), bbox.getE()) / 2);
		if (!CoordUtils.isValid(centerLat, centerLon))
			throw new IllegalArgumentException("Failed to get center: "
					+ "Invalid center point");
		
		return new double[] {centerLat, centerLon};
	}
    
    /** Calculates the distance between two points in
     * meters using the Haversine formula
     * 
     * @param latitude0
     * @param longitude0
     * @param latitude1
     * @param longitude1
     * @return distance in meters
     * @throws IllegalArgumentException if any points are invalid
     */
    public static double distanceInMeters(
    		double latitude0,
    		double longitude0,
    		double latitude1,
    		double longitude1) {
    	// Haversine formula
    	validate(latitude0, longitude0);
    	validate(latitude1, longitude1);
    	
    	double phi0 = Math.toRadians(latitude0);
        double phi1 = Math.toRadians(latitude1);
        double deltaPhi = Math.toRadians(latitude1 - latitude0);
        double deltaLambda = Math.toRadians(longitude1 - longitude0);

        double a = Math.sin(deltaPhi / 2) * Math.sin(deltaPhi / 2)
                + Math.cos(phi0) * Math.cos(phi1)
                * Math.sin(deltaLambda / 2) * Math.sin(deltaLambda / 2);
        
        a = Math.max(0.0, Math.min(1.0, a));
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        
        return EARTH_RADIUS_METERS * c;
    }
    
    // Formatting
    /** Formats any double with given decimal places
     * 
     * @param number
     * @param decimal
     * @return formatted String
     */
    public static String format(double number, int decimal) {
    	if (!Double.isFinite(number)) return "NaN";
    	return String.format(java.util.Locale.ROOT,
    			"%." + Math.clamp(decimal, 0, 16) + "f", number
    			);
    }
    
    /** Transforms latitude and longitude into a String.
     * Uses Locale.ROOT to ensure '.' is used for decimal numbers
     * 
     * @param latitude
     * @param longitude
     * @param named if prefixes "latitude=" and "longitude=" should be used
     * @param sep as seperator
     * @param decimal places
     * @return latitude and longitude as String, seperated by sep
     * @throws IllegalArgumentException if point is invalid
     */
    public static String format(
    		double latitude, double longitude,
    		boolean named, String sep, int decimal) {
    	if (!Double.isFinite(latitude) && !Double.isFinite(longitude))
    		return "NaN";
    	
    	if (!named)
    		return format(latitude, 6) + sep + format(longitude, 6);
    	
    	return "latitude="+ format(latitude, 6) + sep + "longitude=" + format(longitude, 6);
    }
    
    public static String format(double latitude, double longitude) {
    	return format(latitude, longitude, false, ", ", 6);
    }
    
    public static String formatBoundingBox(double[] bbox) {
    	validateBoundingBox(bbox);
    	return "[" + format(bbox[0], bbox[1])
    			+ ", " + format(bbox[2], bbox[3]) + "]";
    }
}
