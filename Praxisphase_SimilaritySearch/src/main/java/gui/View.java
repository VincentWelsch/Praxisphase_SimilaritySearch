package gui;

import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;

import business.Model;
import control.Control;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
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
		 map = new MapView();
		 map.setZoom(14);
		 map.setPrefSize(800, 800);
		 map.setMaxSize(800, 800);
		 pane.getChildren().addAll(testLabel, map);
		 
		 Platform.runLater(() -> {
			 MapPoint solingen = new MapPoint(51.1652, 7.0671);
			 map.flyTo(0, solingen, 0.1);
		 });
	}
	
	private void initListener() {
		// TODO: Add button listeners and such.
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
