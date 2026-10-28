package business;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.geotools.referencing.CRS;
import org.geotools.referencing.GeodeticCalculator;

public class CRSUtils {
	public enum Sys {
		geo("EPSG4326"), utm32n("EPSG25832");
		public CoordinateReferenceSystem crs;
		private GeodeticCalculator calc;
		Sys(String code) {
			try {
				this.crs = CRS.decode(code);
				this.calc = getCalc(this);
			} catch (FactoryException e) {
				e.printStackTrace();
			}
		}
	}
	
	public enum Mt {
		geoToUtm32n(Sys.geo, Sys.utm32n),
		utm32nToGeo(Sys.geo, Sys.utm32n);
		private MathTransform mt;
		Mt(Sys sourceCRS, Sys targetCRS) {
			try {
				this.mt = CRS.findMathTransform(sourceCRS.crs,
						targetCRS.crs, true);
			} catch (FactoryException e) {
				e.printStackTrace();
			}
		}
	}
	
	
	public static Position2D transform(Position2D source, Mt mathTransform)
					throws MismatchedDimensionException, TransformException {
		Position2D target = new Position2D();
		mathTransform.mt.transform(source, target);
		return target;
	}
	
	public static Position2D geoToUtm32n(Position2D source)
			throws MismatchedDimensionException, TransformException {
		return transform(source, Mt.geoToUtm32n);
	}
	
	public static Position2D utm32nToGeo(Position2D source)
			throws MismatchedDimensionException, TransformException {
		return transform(source, Mt.utm32nToGeo);
	}
	
	public static Position2D toPos(double lat, double lon) {
		return new Position2D(Sys.geo.crs, lon, lat); // (x, y)
	}
	
	public static GeodeticCalculator getCalc(Sys crs) {
		return new GeodeticCalculator(crs.crs);
	}
	
	public static double distanceInMeters(Sys crs,
			Position2D pos0, Position2D pos1) {
		try {
			crs.calc.setStartingPosition(pos0);
	    	crs.calc.setDestinationPosition(pos1);
		} catch (TransformException e) { // Should not fail
			e.printStackTrace();
		}
		
    	return crs.calc.getOrthodromicDistance();
	}
}
