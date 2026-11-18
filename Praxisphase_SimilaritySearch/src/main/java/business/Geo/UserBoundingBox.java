package business.Geo;

import org.geotools.api.geometry.BoundingBox;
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
	
	// Constructors
	public static UserBoundingBox fromSuper(
			BoundingBox re) {
		return new UserBoundingBox(toArray(re));
	}
	
	public static UserBoundingBox fromDeg(
			double x, double y,
			double inradius, CoordinateReferenceSystem crs)
					throws TransformException {
		ReferencedEnvelope re = ReferencedEnvelope
				.rect(x, y, 2*inradius, 2*inradius, crs);
		return fromSuper(re);
	}
	
	public static UserBoundingBox fromMeters(
			double x, double y,
			double inradius, CoordinateReferenceSystem crs)
					throws TransformException {
		double inradiusDeg = y - CRSUtils
				.posFromDirection(CRSUtils
						.toPos(crs, x, y),
						0.0, inradius, crs).y;
		return fromDeg(x, y, inradiusDeg, crs);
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
		return fromMeters(
				longitude, latitude,
				inradius, CRSUtils.defaultGeo.crs); 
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
