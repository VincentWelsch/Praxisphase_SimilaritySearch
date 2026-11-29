package business.CRS;

import java.awt.geom.Point2D;
import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.geometry.Position;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.NoSuchAuthorityCodeException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.geotools.referencing.CRS;
import org.geotools.referencing.GeodeticCalculator;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

public class CRSUtils {
	public static class Sys {
		public final String code;
		public final CoordinateReferenceSystem crs;
		
		/**
		 * @param code
		 * @return Sys or null if it failed
		 */
		public static Sys factory(String code) {
			try {
				return new Sys(code);
			} catch(Exception e) {
				e.printStackTrace();
				return null;
			}
		}
		
		private Sys(String code) throws NoSuchAuthorityCodeException,
				FactoryException {
			this.code = code;
			this.crs = CRS.decode(code);
		}
	}
	
	public static Sys defaultGeo = Sys.factory("EPSG:4326");
	public static Sys defaultUtm = Sys.factory("EPSG:25832");
	
	public static Position2D transform(
			CoordinateReferenceSystem sourceCRS,
			CoordinateReferenceSystem targetCRS,
			Position2D sourcePos) throws MismatchedDimensionException,
			TransformException, FactoryException {
		Position2D targetPos = new Position2D();
		MathTransform mt;
		mt = CRS.findMathTransform(sourceCRS, targetCRS, true);
		mt.transform(sourcePos, targetPos);
		targetPos.setCoordinateReferenceSystem(targetCRS);
		return targetPos;
	}
	
	public static Position2D transform(Sys sourceSys,Sys targetSys,
			Position2D sourcePos) throws MismatchedDimensionException,
			TransformException, FactoryException {
		return transform(sourceSys.crs, targetSys.crs, sourcePos);
	}
	
	public static Position2D geoToUtm(Position2D source)
			throws MismatchedDimensionException, TransformException,
			FactoryException {
		if (defaultGeo == null || defaultUtm == null )
			throw new FactoryException("Could not transform: "
					+ "Default CRS are invalid.");
		return transform(defaultGeo.crs, defaultUtm.crs, source);
	}
	
	public static Position2D utmToGeo(Position2D source)
			throws MismatchedDimensionException, TransformException,
			FactoryException {
		if (defaultGeo == null || defaultUtm == null )
			throw new FactoryException("Could not transform: "
					+ "Default CRS are invalid.");
		return transform(defaultUtm.crs, defaultGeo.crs, source);
	}
	
	public static Position2D toPos(
			CoordinateReferenceSystem crs,
			double x, double y) {
		return new Position2D(crs, x, y); // (x, y)
	}
	
	public static Position2D toPos(Sys sys, double x, double y) {
		return new Position2D(sys.crs, x, y); // (x, y)
	}
	
	public static Position2D toGeoPos(double lat, double lon) {
		return new Position2D(defaultGeo.crs, lon, lat); // (x, y)
	}
	
	public static Position2D toUtmPos(double easting,
			double northing) {
		return new Position2D(defaultUtm.crs, easting, northing); // (x, y)
	}
	
	public static Position2D toUtmPos(Coordinate coord) {
		return new Position2D(defaultUtm.crs, coord.x, coord.y); // (x, y)
	}
	
	public static GeodeticCalculator getCalc(
			CoordinateReferenceSystem crs) {
		return new GeodeticCalculator(crs);
	}
	
	/** Gets a position by distance. 
	 * 
	 * @param startingPos
	 * @param azimuth (0 for N, 90 for E, 180 für S, 270 für W)
	 * @param meters
	 * @param crs
	 * @return
	 * @throws TransformException
	 */
	public static Position2D posFromDirection(
			Position2D startingPos, 
			double azimuth, double meters,
			CoordinateReferenceSystem crs) 
					throws TransformException {
		GeodeticCalculator calc = getCalc(crs);
		calc.setStartingPosition(startingPos);
		calc.setDirection(azimuth, meters);
		Point2D pos = calc.getDestinationGeographicPoint();
		return new Position2D(crs, pos.getX(), pos.getY());
	}
	
	public static double distanceInMeters(
			CoordinateReferenceSystem crs,
			Position2D pos0, Position2D pos1)
					throws TransformException {
		GeodeticCalculator calc = getCalc(crs);
		calc.setStartingPosition(pos0);
    	calc.setDestinationPosition(pos1);
    	return calc.getOrthodromicDistance();
	}
	
	public static double distanceInMeters(Sys sys, Position2D pos0,
			Position2D pos1) throws TransformException {
		return distanceInMeters(sys.crs, pos0, pos1);
	}
	
	public static boolean shareCRS(CoordinateReferenceSystem crs,
			Position2D pos) {
		return CRS.equalsIgnoreMetadata(crs,
				pos.getCoordinateReferenceSystem());
	}
	
	public static boolean shareCRS(Position2D pos0, Position2D pos1) {
		return CRS.equalsIgnoreMetadata(
				pos0.getCoordinateReferenceSystem(),
				pos1.getCoordinateReferenceSystem());
	}
	
	public static boolean areEqual(Position2D pos0, Position2D pos1) {
		return (shareCRS(pos0, pos1) 
				&& pos0.x == pos1.x
				&& pos0.y == pos1.y);
	}
	
	/**
	 * @param nodes
	 * @return shell for creating a polygon
	 */
	public static Coordinate[] nodesToShell(List<Position2D> nodes) {
		Coordinate[] shell = new Coordinate[nodes.size()];
		Position2D node;
		for (int i = 0; i < nodes.size(); i++) {
			node = nodes.get(i);
			shell[i] = new Coordinate(node.x, node.y);
		}
		return shell;
	}
	
	public static Polygon shellToPolygon(Coordinate[] shell) {
		GeometryFactory gmf = new GeometryFactory();
		return gmf.createPolygon(shell);
	}
	
	public static Polygon nodesToPolygon(List<Position2D> nodes) {
		return shellToPolygon(nodesToShell(nodes));
	}
	
	public static boolean insidePolygon(
			Position2D pos, List<Position2D> nodes) {
		GeometryFactory gmf = new GeometryFactory();
		Point point = gmf.createPoint(new Coordinate(pos.x, pos.y));
		Polygon poly = gmf.createPolygon(nodesToShell(nodes));
		return poly.contains(point);
	}
}
