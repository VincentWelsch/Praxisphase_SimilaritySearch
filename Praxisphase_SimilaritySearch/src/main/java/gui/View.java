package gui;

import java.awt.Window;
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
import business.Features.Street;
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import business.OSMnx.Request.NetworkType;
import control.Control;
import gui.Map.MapComponent;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TabPane.TabClosingPolicy;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class View {
	public static final int MIN_WINDOW_WIDTH = 1080;
	public static final int MIN_WINDOW_HEIGHT = 720;
	
	private Control control;
	private Model model;
	private Stage stage;
	
	private Pane pane = new FlowPane();
	private VBox vbox = new VBox();
	private HBox mapLayout = new HBox();
	
	private TabPane tabPane = new TabPane();
	private Tab controlTab = new Tab("Control");
	private Tab queryTab = new Tab("Query");
	private Tab dataTab = new Tab("Data");
	private ScrollPane controlPane = new ScrollPane();
	private ScrollPane queryPane = new ScrollPane();
	private ScrollPane dataPane = new ScrollPane();
	private VBox controlRows = new VBox();
	private VBox queryRows = new VBox();
	private VBox dataRows = new VBox();
	
	// Menu bar
	private MenuBar menuBar = new MenuBar();
	private Menu fileMenu = new Menu("File");
	private MenuItem hasIndex = new MenuItem("Has index?");
	private MenuItem newIndex = new MenuItem("New index");
	private MenuItem newOverlapIndex = new MenuItem("New overlapping index");
	private MenuItem clearIndex = new MenuItem("Clear index");
	private MenuItem loadIndex = new MenuItem("Load index");
	private MenuItem saveIndex = new MenuItem("Save index");
	private MenuItem saveCurrEntry = new MenuItem("Save current entry");
	private Menu gridMenu = new Menu("Grid");
	private MenuItem hasGrid = new MenuItem("Has grid?");
	private MenuItem findTile = new MenuItem("Find tile");
	private MenuItem toggleGrid = new MenuItem("Toggle grid");
	private MenuItem toggleHighlights = new MenuItem("Toggle highlights");
	
	// Map
	private MapView map;
	
	// Control
	private TitledPane selectionGroup = new TitledPane();
	private BorderPane selectionGrid = new BorderPane();
	private TextField selectionInput = new TextField();
	private Button flyToButton = new Button("Fly to");
	// private Button markButton = new Button("Mark");
	private Button getIdButton = new Button("Get ID");
	private Button selectButton = new Button("Select entry");
	
	private TitledPane navigationGroup = new TitledPane();
	private GridPane navigationGrid = new GridPane();
	private Button navigateCenter = new Button("▪");
	private Button navigateW = new Button("←");
	private Button navigateNW = new Button("↖");
	private Button navigateN = new Button("↑");
	private Button navigateNE = new Button("↗");
	private Button navigateE = new Button("→");
	private Button navigateSE = new Button("↘");
	private Button navigateS = new Button("↓");
	private Button navigateSW = new Button("↙");
	
	private TitledPane boundsGroup = new TitledPane();
	private VBox boundsColumn = new VBox();
	private HBox boundsPlaceRow = new HBox();
	private HBox boundsCoordRow = new HBox();
	private TextField boundsPlaceInput = new TextField();
	private Button boundsFromPlace = new Button("From place");
	private TextField boundsCoordInput = new TextField();
	private Button boundsFromCoord = new Button("From coord");
	
	private TitledPane gridGroup = new TitledPane();
	private BorderPane gridGrid = new BorderPane();
	private Spinner<Integer> tileWidth = new Spinner<>();
	private Spinner<Integer> tileHeight = new Spinner<>();
	private Button setGrid = new Button("Set grid");
	
	// Query
	private TitledPane placesGroup = new TitledPane();
	private BorderPane placesGrid = new BorderPane();
	private TextField placesInput = new TextField();
	private Button placesAdd = new Button("Add");
	private Button placesRemove = new Button("Remove");
	private Button placesClear = new Button("Clear");
	private TextField placesList = new TextField("");
	
	private TitledPane networkGroup = new TitledPane();
	private HBox networkRow = new HBox();
	private ComboBox<NetworkType> networkType = new ComboBox<>();

	
	private void initComponents() {
		// Menu bar
		menuBar.setPrefWidth(pane.getWidth());
		fileMenu.getItems().addAll(hasIndex, newIndex, newOverlapIndex,
				clearIndex, loadIndex, saveIndex, saveCurrEntry);
		gridMenu.getItems().addAll(hasGrid, findTile, toggleGrid,
				toggleHighlights);
		menuBar.getMenus().addAll(fileMenu, gridMenu);
		
		// Map
		map = MapComponent.getInstance();
		map.setZoom(14);
		map.setPrefSize(700, 700);
		map.setMaxSize(700, 700);
		
		// Control
		selectionGroup.setText("Selection");
		selectionInput.setPrefWidth(300);
		flyToButton.setPrefWidth(100);
		getIdButton.setPrefWidth(100);
		selectButton.setPrefWidth(100);
		selectionGrid.setTop(selectionInput);
		selectionGrid.setLeft(flyToButton);
		selectionGrid.setCenter(getIdButton);
		selectionGrid.setRight(selectButton);
		selectionGroup.setContent(selectionGrid);
		
		navigationGroup.setText("Navigation");
		navigateCenter.setPrefSize(100, 100);
		navigateNW.setPrefSize(100, 100);
		navigateN.setPrefSize(100, 100);
		navigateNE.setPrefSize(100, 100);
		navigateE.setPrefSize(100, 100);
		navigateSE.setPrefSize(100, 100);
		navigateS.setPrefSize(100, 100);
		navigateSW.setPrefSize(100, 100);
		navigateW.setPrefSize(100, 100);
		navigationGrid.add(navigateCenter, 1, 1);
		navigationGrid.add(navigateNW, 0, 0);
		navigationGrid.add(navigateN, 1, 0);
		navigationGrid.add(navigateNE, 2, 0);
		navigationGrid.add(navigateE, 2, 1);
		navigationGrid.add(navigateSE, 2, 2);
		navigationGrid.add(navigateS, 1, 2);
		navigationGrid.add(navigateSW, 0, 2);
		navigationGrid.add(navigateW, 0, 1);
		navigationGroup.setContent(navigationGrid);
		
		boundsGroup.setText("Grid bounds");
		boundsPlaceInput.setPrefWidth(200);
		boundsFromPlace.setPrefWidth(100);
		boundsCoordInput.setPrefWidth(200);
		boundsFromCoord.setPrefWidth(100);
		boundsPlaceRow.getChildren()
				.addAll(boundsPlaceInput, boundsFromPlace);
		boundsCoordRow.getChildren()
				.addAll(boundsCoordInput, boundsFromCoord);
		boundsColumn.getChildren()
				.addAll(boundsPlaceRow,boundsCoordRow);
		boundsGroup.setContent(boundsColumn);
		
		gridGroup.setText("Grid");
		tileWidth.setPrefWidth(150);
		tileHeight.setPrefWidth(150);
		setGrid.setPrefWidth(300);
		gridGrid.setLeft(tileWidth);
		gridGrid.setRight(tileHeight);
		gridGrid.setBottom(setGrid);
		gridGroup.setContent(gridGrid);
		
		controlRows.getChildren().addAll(selectionGroup,
				navigationGroup, boundsGroup, gridGroup);
		
		// Query
		placesGroup.setText("Places");
		placesInput.setPrefWidth(300);
		placesAdd.setPrefWidth(100);
		placesRemove.setPrefWidth(100);
		placesClear.setPrefWidth(100);
		placesList.setPrefSize(300, 100);
		placesList.setDisable(true);
		placesGrid.setTop(placesInput);
		placesGrid.setLeft(placesAdd);
		placesGrid.setCenter(placesRemove);
		placesGrid.setRight(placesClear);
		placesGrid.setBottom(placesList);
		placesGroup.setContent(placesGrid);
		
		networkGroup.setText("Network Type");
		networkType.getItems().addAll(NetworkType.values());
		networkType.getSelectionModel().select(NetworkType.drive);
		networkType.setPrefWidth(300);
		networkRow.getChildren().addAll(networkType);
		networkGroup.setContent(networkRow);
		
		queryRows.getChildren().addAll(placesGroup, networkGroup);
		
		// Layout
		controlRows.setFillWidth(true);
		queryRows.setFillWidth(true);
		dataRows.setFillWidth(true);
		controlPane.setContent(controlRows);
		queryPane.setContent(queryRows);
		dataPane.setContent(dataRows);
		controlTab.setContent(controlPane);
		queryTab.setContent(queryPane);
		dataTab.setContent(dataPane);
		tabPane.getTabs().addAll(controlTab, queryTab, dataTab);
		tabPane.setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
		mapLayout.getChildren().addAll(map, tabPane);
		vbox.getChildren().addAll(menuBar, mapLayout);
		pane.getChildren().addAll(vbox);
		pane.setMinSize(MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT);
		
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
	
	private void initListener(Model model) {
		// File menu items
		hasIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				Alert alert = new Alert(AlertType.INFORMATION);
				alert.setTitle("Info");
				alert.setHeaderText("Has index?");
				alert.setContentText("" + model.hasIndex());
				alert.show();
			}
		});
		newIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				// TODO
			}
		});
		
		// TODO: Add button listeners and such.
		// flyTo()
		// setZoom()
		// selectEntry()
	}
	
	public View(Control control, Model model, Stage primaryStage) {
		Scene scene = new Scene(this.pane, 1022, 720);
    	primaryStage.setScene(scene);
    	primaryStage.setTitle("Similarity Search");
    	primaryStage.show();
    	this.stage = primaryStage;
    	initComponents();
		initListener(model);
	}
}
