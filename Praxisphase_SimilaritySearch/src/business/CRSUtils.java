package business;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.geotools.referencing.CRS;

public class CRSUtils {
	public enum Sys {
		geo("EPSG4326"), utm32n("EPSG25832");
		private CoordinateReferenceSystem crs;
		Sys(String code) {
			try {
				this.crs = CRS.decode(code);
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
}
