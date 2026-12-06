package business.Geo;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Polygon;

import business.CRS.CRSUtils;

public record Way(String id, Type type, UserBoundingBox bounds,
		List<Position2D> nodes, List<Tag> tags) {
	public enum Type { street, building, landuse, natural, undefined }
	
	public boolean hasTag(String key) {
		for (Tag tag: tags) {
			if (tag.match(key)) return true;
		}
		return false;
	}
	
	public boolean hasTag(String key, String value) {
		for (Tag tag: tags) {
			if (tag.match(key, value)) return true;
		}
		return false;
	}
	
	public String format() {
		return String.format("%s, %s, %s, %d %d", id, type,
				bounds.format(), nodes.size(), tags.size());
	}
	
	public List<Position2D> nodesToUtm()
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		List<Position2D> utmNodes = new ArrayList<Position2D>();
		for (Position2D node: nodes)
			utmNodes.add(CRSUtils.geoToUtm(node));
		return utmNodes;
	}
	
	public Coordinate[] nodesToUtmShell()
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		return CRSUtils.nodesToShell(nodesToUtm());
	}
	
	public Polygon nodesToUtmPolygon()
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		return CRSUtils.shellToPolygon(nodesToUtmShell());
	}
	
	public static Type deriveType(List<Tag> tags) {
		if (tags == null) return Type.undefined;
		for (Tag tag: tags) {
			if (tag.match("highway") || tag.match("path"))
				return Type.street;
			if (tag.match("building") && !tag.getValue()
					.contentEquals("no")) return Type.building;
			if (tag.match("landuse")) return Type.landuse;
			if (tag.match("natural")) return Type.natural;
		}
		return Type.undefined;
	}
}
