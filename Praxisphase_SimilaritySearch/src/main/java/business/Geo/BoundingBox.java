package business.Geo;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;

import business.CRS.CRSUtils;
import business.CRS.CRSUtils.Sys;

public class BoundingBox {
	private double s = Double.NaN;
	private double w = Double.NaN;
	private double n = Double.NaN;
	private double e = Double.NaN;
	private CoordinateReferenceSystem crs = CRSUtils.defaultGeo.crs;
	
	// Getters/setters
	public double getS() { return s; }
	public double getW() { return w; }
	public double getN() { return n; }
	public double getE() { return e; }

	public void setS(double s) {
		CoordUtils.validate(s, CoordUtils.CD.s);
		if (!Double.isFinite(this.n) || s < this.n)
			this.s = s;
	}

	public void setW(double w) {
		CoordUtils.validate(w, 0);
		if (!Double.isFinite(this.e) || w < this.e)
			this.w = w;
	}

	public void setN(double n) {
		CoordUtils.validate(n, 0);
		if (!Double.isFinite(this.s) || this.s < n)
			this.n = n;
	}

	public void setE(double e) {
		CoordUtils.validate(e, 0);
		if (!Double.isFinite(this.w) || this.w < e)
			this.e = e;
	}
	
	public void reset() {
		s = Double.NaN; w = Double.NaN;
		n = Double.NaN; e = Double.NaN;
	}
	
	// Validation
	public boolean isValid() {
		return CoordUtils.isValidBoundingBox(toArray());
	}
	
	public void validate() {
		CoordUtils.validateBoundingBox(toArray());
	}
	
	public boolean contains(double latitude,
			double longitude, boolean inclusive) {
		return CoordUtils.isWithinBounds(latitude,
				longitude, inclusive, this.toArray());
	}
	
	// Utility
	public double[] getCenter() {
		return CoordUtils.getCenter(this);
	}
	
	// Transformation
	public double[] toArray() {
		return new double[] {s, w, n, e};
	}
	
	public String format() {
		return CoordUtils.formatBoundingBox(toArray());
	}
	
	// Constructors
	public static BoundingBox fromDeg(
			double latitude, double longitude,
			double inradius) {
		return new BoundingBox(CoordUtils
				.getBoundingBoxDeg(
						latitude, longitude, inradius));
	}
	
	public static BoundingBox fromMeters(
			double latitude, double longitude,
			double inradius) {
		return new BoundingBox(CoordUtils
				.getBoundingBoxMeters(
						latitude, longitude, inradius));
	}
	
	public BoundingBox clone() {
		return new BoundingBox(toArray());
	}
	
	public BoundingBox() {}
	
	/**
	 * @param boundingBox as south, west, north, east
	 */
	public BoundingBox(double[] boundingBox) {
		CoordUtils.validateBoundingBox(boundingBox);
		this.s = boundingBox[0];
		this.w = boundingBox[1];
		this.n = boundingBox[2];
		this.e = boundingBox[3];
	}
}
