package gui.Map;

import java.util.List;

import com.gluonhq.maps.MapPoint;

import javafx.scene.shape.Polygon;

public record TilePoly(Polygon shape, List<MapPoint> points) {}