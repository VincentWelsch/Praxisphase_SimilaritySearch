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
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class MapComponent {
	private static MapView map = null;
	private static GridLayer gridLayer = null;
	private static GridLayer selectedTile = null;
	private static boolean hideGridLayer = false;
	private static GridLayer highlights = new GridLayer();
	private static boolean hideHighlights = false;
	
	
	public static MapView getInstance() {
		if (map != null) return map;
		map = new MapView();
		map.addLayer(highlights);
		return map;
	}
	
	public static void addGrid(Grid grid)
			throws MismatchedDimensionException, TransformException,
			FactoryException {
		if (map == null) getInstance();
		if (gridLayer != null) map.removeLayer(gridLayer);
		if (selectedTile != null) map.removeLayer(selectedTile);
		
		GridLayer layer = new GridLayer();
		for (int i = 0; i < grid.tiles.length; i++) {
			for (int j = 0; j < grid.tiles[0].length; j++) {
				List<MapPoint> points;
				try {
					points = mapPointsFromTile(grid.tiles[i][j]);
					layer.addPolygon(points,
							Color.BLACK, 1.0, Color.rgb(50, 50, 50, 0.0));
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		
		gridLayer = layer;
		selectedTile = new GridLayer();
		if (!hideGridLayer) {
			map.addLayer(gridLayer);
			map.addLayer(selectedTile);
		}
	}
	
	public static Polygon addHighlight(List<MapPoint> points, Color stroke,
			double strokeWidth, Color fill) throws Exception {
		return highlights.addPolygon(points, stroke, strokeWidth, fill);
	}
	
	public static Polygon setSelectedTile(List<MapPoint> points, Color stroke,
			double strokeWidth, Color fill) throws Exception {
		if (selectedTile == null) return null;
		selectedTile.clear();
		return selectedTile.addPolygon(points, stroke, strokeWidth, fill);
	}
	
	public static void toggleGrid() {
		if (gridLayer != null) {
			try {
				if (!hideGridLayer) { // Hide
					map.removeLayer(gridLayer);
					map.removeLayer(selectedTile);
					hideGridLayer = true;
				} else { // Reveal
					toggleHighlights();
					map.addLayer(gridLayer);
					map.addLayer(selectedTile);
					hideGridLayer = false;
					toggleHighlights(); // Draw on top
				}
			} catch (Exception e) {}
		}
	}
	
	public static void toggleHighlights() {
		if (highlights != null) {
			try {
				if (!hideHighlights) { // Hide
					map.removeLayer(highlights);
					hideHighlights = true;
				} else { // Reveal
					map.addLayer(highlights);
					hideHighlights = false;
				}
			} catch (Exception e) {}
		}
	}
	
	public static boolean removeHighlight(Polygon polygon) {
		return highlights.removePolygon(polygon);
	}
	
	public static void clearSelectedTile() {
		if (selectedTile != null)
			selectedTile.clear();
	}
	public static void clearHighlights() {
		if (highlights != null)
			highlights.clear();
	}
	
	public static List<MapPoint> mapPointsFromTile(Tile tile)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		List<MapPoint> points = new ArrayList<MapPoint>();
		for (Position2D corner: tile.getCorners()) {
			Position2D point = CRSUtils.transform(
					corner.getCoordinateReferenceSystem(),
					CRSUtils.defaultGeo.crs, corner);
			points.add(new MapPoint(point.y, point.x));
		}
		return points;
	}
	
	public static List<MapPoint> mapPointsFromBBox(UserBoundingBox bbox) {
		double[] bboxL = bbox.getLowerCorner().getCoordinate();
		double[] bboxU = bbox.getUpperCorner().getCoordinate();
		Position2D c1 = new Position2D(CRSUtils.defaultUtm.crs, bboxU[0], bboxU[1]);
		Position2D c2 = new Position2D(CRSUtils.defaultUtm.crs, bboxL[0], bboxU[1]);
		Position2D c3 = new Position2D(CRSUtils.defaultUtm.crs, bboxL[0], bboxL[1]);
		Position2D c4 = new Position2D(CRSUtils.defaultUtm.crs, bboxU[0], bboxL[1]);
		
		try {
			c1 = CRSUtils.utmToGeo(c1);
			c2 = CRSUtils.utmToGeo(c2);
			c3 = CRSUtils.utmToGeo(c3);
			c4 = CRSUtils.utmToGeo(c4);
			
			List<MapPoint> points = List.of(
					new MapPoint(c1.y, c1.x),
					new MapPoint(c2.y, c2.x),
					new MapPoint(c3.y, c3.x),
					new MapPoint(c4.y, c4.x));
			return points;
		} catch (Exception e) {}
		return null;
	}
}
