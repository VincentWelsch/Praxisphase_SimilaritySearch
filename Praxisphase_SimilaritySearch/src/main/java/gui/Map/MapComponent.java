package gui.Map;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;
import org.locationtech.jts.geom.Coordinate;

import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;

import business.CRS.CRSUtils;
import business.Features.Grid;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class MapComponent {
	private static MapView map = null;
	private static GridLayer gridLayer = null;
	private static GridLayer highlights = null;
	
	public static MapView getInstance() {
		if (map != null) return map;
		map = new MapView();
		return map;
	}
	
	public static void addGrid(Grid grid)
			throws MismatchedDimensionException, TransformException,
			FactoryException {
		if (map == null) getInstance();
		GridLayer layer = new GridLayer();
		for (int i = 0; i < grid.tiles.length; i++) {
			for (int j = 0; j < grid.tiles[0].length; j++) {
				List<MapPoint> points = new ArrayList<MapPoint>();
				for (Position2D corner: grid.tiles[i][j].getCorners()) {
					Position2D point = CRSUtils.transform(
							corner.getCoordinateReferenceSystem(),
							CRSUtils.defaultGeo.crs, corner);
					points.add(new MapPoint(point.y, point.x));
				}
				layer.addPolygon(points,
						Color.BLACK, 1.0, Color.rgb(50, 50, 50, 0.0));
			}
		}

		map.addLayer(layer);
		gridLayer = layer;
		layer = new GridLayer();
		map.addLayer(layer);
		highlights = layer;
	}
	
	public static Polygon addHighlight(List<MapPoint> points, Color stroke,
			double strokeWidth, Color fill) throws Exception {
		if (gridLayer == null) throw new Exception(
				"Could not add highlight to grid: Map has no grid.");
		
		return highlights.addPolygon(points, stroke, strokeWidth, fill);
	}
	
	public static boolean removeHighlight(Polygon polygon) {
		return highlights.removePolygon(polygon);
	}
	
	public static void clearHighlights() {
		highlights.clear();
	}
}
