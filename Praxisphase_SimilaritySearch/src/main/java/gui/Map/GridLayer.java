package gui.Map;

import java.util.ArrayList;
import java.util.List;

import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class GridLayer extends MapLayer {
	// Credit: https://stackoverflow.com/a/36992866
	private List<TilePoly> tilePolys = new ArrayList<TilePoly>();
	
	public Polygon addPolygon(List<MapPoint> points,
			Color stroke, double strokeWidth, Color fill) {
		Polygon polygon = new Polygon();
		polygon.setStroke(stroke);
		polygon.setFill(fill);
		polygon.setStrokeWidth(strokeWidth);
		
		tilePolys.add(new TilePoly(
				polygon, new ArrayList<MapPoint>(points)));
		this.getChildren().add(polygon);
		markDirty(); // Marks layer for changed data
		
		return polygon;
	}
	
	public boolean removePolygon(Polygon polygon) {
		tilePolys.removeIf(tilePoly
				-> tilePoly.shape().equals(polygon));
		boolean found = this.getChildren().remove(polygon);
		markDirty();
		return found;
	}
	
	public void clear() {
		tilePolys.clear();
		this.getChildren().clear();
		markDirty();
	}
	
	@Override
	protected void layoutLayer() {
		for (TilePoly tilePoly: tilePolys) {
			Polygon shape = tilePoly.shape();
			shape.getPoints().clear();
			for (MapPoint point: tilePoly.points()) {
				Point2D screenPoint = getMapPoint(
						point.getLatitude(), point.getLongitude());
				shape.getPoints().addAll(
						screenPoint.getX(), screenPoint.getY());
			}
		}
	}
}
