package business.Geo;

import org.geotools.api.geometry.BoundingBox;
import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.geotools.geometry.jts.ReferencedEnvelope;

import business.CRS.CRSUtils;
import business.CRS.CRSUtils.Sys;

public class UserBoundingBox extends ReferencedEnvelope {
	private static final long serialVersionUID = 1L;

	// Getters/setters
	public double getS() { return getMinY(); }
	public double getW() { return getMinX(); }
	public double getN() { return getMaxY(); }
	public double getE() { return getMaxX(); }
	
	// Validation
	public boolean isValid() {
		if (getCoordinateReferenceSystem()
				.equals(CRSUtils.defaultGeo.crs))
			return CoordUtils.isValidBoundingBox(toArray());
		return true;
	}
	
	public void validate() {
		if (getCoordinateReferenceSystem()
				.equals(CRSUtils.defaultGeo.crs))
			CoordUtils.validateBoundingBox(toArray());
	}
	
	public boolean contains(double x, double y,
			boolean includeMax) {
		if (!includeMax) {
			// Point on N edge?
			if (y == getN()) return false;
			// Point on E edge?
			if (x == getE()) return false;
		}
		return super.contains(x, y);
	}
	
	public boolean contains(Position2D pos,
			boolean includeMax) {
		return contains(pos.x, pos.y, includeMax);
	}
	
	// Utility
	public Position2D getCenter() {
		return new Position2D(
				crs, getCenterX(), getCenterY());
	}
	
	public double getWidthInMeters() throws TransformException {
		Position2D ePos = new Position2D(
				crs, getMaxX(), getCenterY());
		Position2D wPos = new Position2D(
				crs, getMinX(), getCenterY());
		return CRSUtils.distanceInMeters(crs, ePos, wPos);
	}
	
	public double getHeightInMeters() throws TransformException {
		Position2D nPos = new Position2D(
				crs, getCenterX(), getMaxY());
		Position2D sPos = new Position2D(
				crs, getCenterX(), getMinY());
		return CRSUtils.distanceInMeters(crs, nPos, sPos);
	}
	
	// Transformation
	/** @return S, W, N, E */
	public double[] toArray() {
		return new double[] {getS(), getW(), getN(), getE()};
	}
	
	/** @return S, W, N, E */
	public static double[] toArray(BoundingBox re) {
		return new double[] {re.getMinY(), re.getMinX(),
				re.getMaxY(), re.getMaxX()};
	}
	
	public String format() {
		return CoordUtils.formatBoundingBox(toArray());
	}
	
	public UserBoundingBox toCRS(
			CoordinateReferenceSystem targetCRS)
					throws TransformException {
		return fromSuper(toBounds(targetCRS));
	}
	
	// Constructors
	public static UserBoundingBox fromSuper(
			BoundingBox re) {
		return new UserBoundingBox(toArray(re),
				re.getCoordinateReferenceSystem());
	}
	
	public static UserBoundingBox fromMeters(
			Position2D centerPos,
			double inradius)
					throws TransformException,
					MismatchedDimensionException,
					FactoryException {
		if (centerPos.getCoordinateReferenceSystem() == null || // Already Geo?
				centerPos.getCoordinateReferenceSystem()
				.equals(CRSUtils.defaultGeo.crs)) {
			System.out.println("null");
			return fromMeters(centerPos.y, centerPos.x, inradius);
		}
		
		Position2D geoPos = CRSUtils
				.transform(centerPos.getCoordinateReferenceSystem(),
						CRSUtils.defaultGeo.crs, centerPos);
		
		UserBoundingBox bbox = fromMeters(geoPos.y, geoPos.x, inradius);
		System.out.println(bbox.format());
		return fromSuper(bbox.toBounds(centerPos
				.getCoordinateReferenceSystem()));
	}
	
	/** Gets a bounding box using CRSUtils.defaultGeo.crs.
	 * 
	 * @param latitude
	 * @param longitude
	 * @param inradius in meters
	 * @return bounding box
	 * @throws TransformException
	 */
	public static UserBoundingBox fromMeters(
			double latitude, double longitude,
			double inradius) throws TransformException {
		double deltaLat = CoordUtils.metersToLat(inradius, latitude);
		double deltaLon = CoordUtils.metersToLon(inradius, latitude);
		double[] bounds = new double[] { // S, W, N, E
				latitude - deltaLat,
				longitude - deltaLon,
				latitude + deltaLat,
				longitude + deltaLon,};
		return new UserBoundingBox(bounds);
	}
	
	/**
	 * @param boundingBox as south, west, north, east
	 */
	public UserBoundingBox(double[] bounds,
			CoordinateReferenceSystem crs) {
		super(bounds[1], bounds[3], // x1, x2
				bounds[0], bounds[2], // y1, y2
				crs);
	}
	
	/**
	 * @param boundingBox as south, west, north, east
	 */
	public UserBoundingBox(double[] bounds) {
		this(bounds, CRSUtils.defaultGeo.crs);
	}
}
