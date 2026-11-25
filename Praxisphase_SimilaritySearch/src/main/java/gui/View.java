package gui;

import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.geometry.Position;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;

import business.Model;
import business.CRS.CRSUtils;
import business.Features.Grid;
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import control.Control;
import gui.Map.MapComponent;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class View {
	private Control control;
	private Model model;
	
	private Pane pane = new Pane();
	
	private Label testLabel;
	private MapView map;

	
	private void initComponents() {
		// TODO
		 testLabel = new Label("Test");
		 testLabel.setAlignment(Pos.CENTER);
		 map = MapComponent.getInstance();
		 map.setZoom(14);
		 map.setPrefSize(800, 800);
		 map.setMaxSize(800, 800);
		 pane.getChildren().addAll(testLabel, map);
		 
		 Platform.runLater(() -> {
			 try {
				UserBoundingBox bbox = UserBoundingBox.fromMeters(51.170200, 7.083136, 200.0);
				MapComponent.addGrid(
						 new Grid(100.0, 100.0,
								 CRSUtils.defaultUtm.crs,
								 bbox));
				
				// DEBUG
				bbox = bbox.toCRS(CRSUtils.defaultUtm.crs);
				double[] bboxL = bbox.getLowerCorner().getCoordinate();
				double[] bboxU = bbox.getUpperCorner().getCoordinate();
				Position2D c1 = new Position2D(CRSUtils.defaultUtm.crs, bboxU[0], bboxU[1]);
				Position2D c2 = new Position2D(CRSUtils.defaultUtm.crs, bboxL[0], bboxU[1]);
				Position2D c3 = new Position2D(CRSUtils.defaultUtm.crs, bboxL[0], bboxL[1]);
				Position2D c4 = new Position2D(CRSUtils.defaultUtm.crs, bboxU[0], bboxL[1]);
				
				c1 = CRSUtils.utmToGeo(c1);
				c2 = CRSUtils.utmToGeo(c2);
				c3 = CRSUtils.utmToGeo(c3);
				c4 = CRSUtils.utmToGeo(c4);
				
				List<MapPoint> points = List.of(
						new MapPoint(c1.y, c1.x),
						new MapPoint(c2.y, c2.x),
						new MapPoint(c3.y, c3.x),
						new MapPoint(c4.y, c4.x));
				
				/*List<MapPoint> points = List.of(
						new MapPoint(bbox.getMaxY(), bbox.getMaxX()),
						new MapPoint(bbox.getMaxY(), bbox.getMinX()),
						new MapPoint(bbox.getMinY(), bbox.getMinX()),
						new MapPoint(bbox.getMinY(), bbox.getMaxX()));*/
				MapComponent.addHighlight(points, Color.RED, 1, Color.rgb(50, 0, 0, 0.5));
			} catch (Exception e) {
				e.printStackTrace();
			}
			 MapPoint solingen = new MapPoint(51.170200, 7.083136);
			 map.flyTo(0, solingen, 0.1);
		 });
	}
	
	private void initListener() {
		// TODO: Add button listeners and such.
		// flyTo()
		// setZoom()
		// selectEntry()
	}
	
	public View(Control control, Model model, Stage primaryStage) {
		Scene scene = new Scene(this.pane, 1920, 1080);
    	primaryStage.setScene(scene);
    	primaryStage.setTitle("Similarity Search");
    	primaryStage.show();
    	initComponents();
		initListener();
	}
}
