package gui;

import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;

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
				List<MapPoint> points = List.of(
						new MapPoint(bbox.getMaxY(), bbox.getMaxX()),
						new MapPoint(bbox.getMaxY(), bbox.getMinX()),
						new MapPoint(bbox.getMinY(), bbox.getMinX()),
						new MapPoint(bbox.getMinY(), bbox.getMaxX()));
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
