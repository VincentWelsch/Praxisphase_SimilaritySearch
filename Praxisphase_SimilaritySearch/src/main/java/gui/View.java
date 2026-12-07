package gui;

import java.awt.Window;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.RowSet;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;

import business.Model;
import business.CRS.CRSUtils;
import business.Features.Grid;
import business.Features.Stat;
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import business.Index.Index;
import business.Index.IndexEntry;
import business.OSMnx.Request.NetworkType;
import business.Overpass.Request;
import control.Control;
import gui.Map.MapComponent;
import gui.Map.NavDirection;
import gui.dialog.DialogUtils;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TabPane.TabClosingPolicy;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class View {
	public static final int MIN_WINDOW_WIDTH = 1080;
	public static final int MIN_WINDOW_HEIGHT = 720;
	public static final int DEFAULT_STAT_WEIGHT = 1;
	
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
	private MenuItem loadWeights = new MenuItem("Load weights");
	private MenuItem saveWeights = new MenuItem("Save weights");
	private Menu gridMenu = new Menu("Grid");
	private MenuItem hasGrid = new MenuItem("Has grid?");
	private MenuItem toggleGrid = new MenuItem("Toggle grid");
	private MenuItem toggleHighlights = new MenuItem("Toggle highlights");
	
	// Map
	private MapView map;
	
	// Control
	private TitledPane selectionGroup = new TitledPane();
	private BorderPane selectionGrid = new BorderPane();
	private TextField selectionInput = new TextField("51.170200, 7.083136");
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
	private Label boundsWarn = new Label("WARN: Resets grid and index");
	private TextField boundsPlaceInput = new TextField("");
	private Button boundsFromPlace = new Button("From place");
	private TextField boundsCoordInput = new TextField("51.170200, 7.083136");
	private Spinner<Integer> boundsInradius = new Spinner<>();
	private Button boundsFromCoord = new Button("From inradius");
	
	private TitledPane gridGroup = new TitledPane();
	private BorderPane gridGrid = new BorderPane();
	private Label gridWarn = new Label("WARN: Resets index");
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
	
	// Data
	private TitledPane weightsGroup = new TitledPane();
	private BorderPane weightsGrid = new BorderPane();
	private HBox weightsHeader = new HBox();
	private Label weightsTotal = new Label("Total weight: ?");
	private Button getWeights = new Button("Get default");
	private VBox weightsRows = new VBox();
	
	private TitledPane matchesGroup = new TitledPane();
	private BorderPane matchesGrid = new BorderPane();
	private HBox matchesHeader = new HBox();
	private Spinner<Integer> matchesCount = new Spinner<>();
	private Button getMatches = new Button("Get matches");
	private VBox matchesRows = new VBox();
	
	private TitledPane entriesGroup = new TitledPane();
	private BorderPane entriesGrid = new BorderPane();
	private HBox entriesHeader = new HBox();
	private Button getEntries = new Button("Get entries");
	private VBox entriesRows = new VBox();

	
	private void initComponents() {
		// Menu bar
		menuBar.setPrefWidth(pane.getWidth());
		fileMenu.getItems().addAll(hasIndex, newIndex, newOverlapIndex,
				clearIndex, loadIndex, saveIndex, saveCurrEntry,
				loadWeights, saveWeights);
		gridMenu.getItems().addAll(hasGrid, toggleGrid,
				toggleHighlights);
		menuBar.getMenus().addAll(fileMenu, gridMenu);
		
		// Map
		map = MapComponent.getInstance();
		map.setZoom(14);
		map.setPrefSize(700, 700);
		map.setMaxSize(700, 700);
		
		// Control
		selectionGroup.setText("Selection");
		selectionGroup.setCollapsible(false);
		selectionInput.setPrefWidth(300);
		selectionInput.setPromptText("Target coordinates");
		flyToButton.setPrefWidth(100);
		getIdButton.setPrefWidth(100);
		selectButton.setPrefWidth(100);
		selectionGrid.setTop(selectionInput);
		selectionGrid.setLeft(flyToButton);
		selectionGrid.setCenter(getIdButton);
		selectionGrid.setRight(selectButton);
		selectionGroup.setContent(selectionGrid);
		
		navigationGroup.setText("Navigation");
		navigationGroup.setCollapsible(false);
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
		boundsGroup.setCollapsible(false);
		boundsWarn.setFont(new Font(8.0));
		boundsWarn.setTextFill(Color.RED);
		boundsWarn.setMaxHeight(8);
		boundsPlaceInput.setPrefWidth(200);
		boundsPlaceInput.setPromptText("Place");
		boundsFromPlace.setPrefWidth(100);
		boundsCoordInput.setPrefWidth(130);
		boundsCoordInput.setPromptText("Center coordinates");
		boundsFromCoord.setPrefWidth(100);
		boundsInradius.setValueFactory(new SpinnerValueFactory
				.IntegerSpinnerValueFactory(10, 5000, 500, 10));
		boundsInradius.setEditable(true);
		boundsInradius.setPrefWidth(70);
		boundsPlaceRow.getChildren()
				.addAll(boundsPlaceInput, boundsFromPlace);
		boundsCoordRow.getChildren()
				.addAll(boundsCoordInput, boundsInradius, boundsFromCoord);
		boundsColumn.getChildren()
				.addAll(boundsWarn, boundsPlaceRow,boundsCoordRow);
		boundsGroup.setContent(boundsColumn);
		
		gridGroup.setText("Grid");
		gridGroup.setCollapsible(false);
		gridWarn.setMaxHeight(8);
		gridWarn.setFont(new Font(8.0));
		gridWarn.setTextFill(Color.RED);
		tileWidth.setPrefWidth(150);
		tileHeight.setPrefWidth(150);
		tileWidth.setValueFactory(new SpinnerValueFactory
				.IntegerSpinnerValueFactory(10, 10000, 1000, 10));
		tileHeight.setValueFactory(new SpinnerValueFactory
				.IntegerSpinnerValueFactory(10, 10000, 1000, 10));
		tileWidth.setEditable(true);
		tileHeight.setEditable(true);
		setGrid.setPrefWidth(300);
		gridGrid.setTop(gridWarn);
		gridGrid.setLeft(tileWidth);
		gridGrid.setRight(tileHeight);
		gridGrid.setBottom(setGrid);
		gridGroup.setContent(gridGrid);
		
		controlRows.getChildren().addAll(selectionGroup,
				navigationGroup, boundsGroup, gridGroup);
		
		// Query
		placesGroup.setText("Places");
		placesGroup.setCollapsible(false);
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
		networkGroup.setCollapsible(false);
		networkType.getItems().addAll(NetworkType.values());
		networkType.getSelectionModel().select(NetworkType.drive);
		networkType.setPrefWidth(300);
		networkRow.getChildren().addAll(networkType);
		networkGroup.setContent(networkRow);
		
		queryRows.getChildren().addAll(placesGroup, networkGroup);
		
		// Data
		weightsGroup.setText("Weights");
		weightsTotal.setPrefWidth(200);
		getWeights.setPrefWidth(100);
		weightsHeader.getChildren().addAll(weightsTotal, getWeights);
		weightsGrid.setTop(weightsHeader);
		weightsGrid.setCenter(weightsRows);
		weightsGroup.setContent(weightsGrid);
		
		matchesGroup.setText("Matching selected");
		matchesCount.setValueFactory(new SpinnerValueFactory
				.IntegerSpinnerValueFactory(1, 100, 2, 1));
		matchesCount.setEditable(true);
		matchesHeader.getChildren().addAll(matchesCount, getMatches);
		matchesGrid.setTop(matchesHeader);
		matchesGrid.setCenter(matchesRows);
		matchesGroup.setContent(matchesGrid);
		
		entriesGroup.setText("All entries");
		entriesHeader.getChildren().addAll(getEntries);
		entriesGrid.setTop(entriesHeader);
		entriesGrid.setCenter(entriesRows);
		entriesGroup.setContent(entriesGrid);
		
		dataRows.getChildren().addAll(weightsGroup, matchesGroup, entriesGroup);
		
		// Layout
		controlRows.setFillWidth(true);
		queryRows.setFillWidth(true);
		dataRows.setFillWidth(true);
		controlPane.setContent(controlRows);
		queryPane.setContent(queryRows);
		dataPane.setContent(dataRows);
		controlPane.setMaxHeight(700);
		queryPane.setMaxHeight(700);
		dataPane.setMaxHeight(700);
		controlPane.setVbarPolicy(ScrollBarPolicy.ALWAYS);
		controlPane.setVbarPolicy(ScrollBarPolicy.ALWAYS);
		queryPane.setVbarPolicy(ScrollBarPolicy.ALWAYS);
		queryPane.setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
		dataPane.setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
		dataPane.setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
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
			MapPoint solingen = new MapPoint(51.170200, 7.083136);
			map.flyTo(0, solingen, 0.1);
		 });
	}
	
	private void initListeners(Model model) {
		// File menu items
		hasIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				DialogUtils.getInfoAlert(
						"Has index?", "" + model.hasIndex()).show();
			}
		});
		newIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasGrid()) {
					DialogUtils.getErrorAlert(
							"New index", "Could not create index: "
									+ "Missing grid.").show();;
				} else {
					try {
						MapComponent.clearSelectedTile();
						MapComponent.clearHighlights();
						model.newIndex(model.getGrid(),
								placesList.getText(),
								networkType.getValue());
						DialogUtils.getInfoAlert("New index",
								"Done.").show();
					} catch (Exception e) {
						e.printStackTrace();
						DialogUtils.getErrorAlert(
								"New index", e.getMessage()).show();;
					}
				}
			}
		});
		newOverlapIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasGrid()) {
					DialogUtils.getErrorAlert("New overlap index",
							"Could not create index: Missing grid.").show();
				} else {
					try {
						MapComponent.clearSelectedTile();
						MapComponent.clearHighlights();
						model.newOverlapIndex(model.getGrid(),
								placesList.getText(), networkType.getValue());
						DialogUtils.getInfoAlert("New overlap index",
								"Done.").show();
					} catch (Exception e) {
						DialogUtils.getErrorAlert(
								"New overlap index", e.getMessage()).show();
					}
				}
			}
		});
		loadIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				TextInputDialog dialog = new TextInputDialog();
				dialog.setTitle("Load index from ID");
				Optional<String> result = dialog.showAndWait();
				
				if (result.isPresent() && !result.isEmpty()) {
					try {
						MapComponent.clearSelectedTile();
						MapComponent.clearHighlights();
						model.loadIndex(result.get());
						MapComponent.addGrid(model.getGrid());
					} catch (Exception e) {
						DialogUtils.getErrorAlert(
								"Load index", e.getMessage()).show();;
					}
				}
			}
		});
		saveIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				TextInputDialog dialog = new TextInputDialog();
				dialog.setTitle("Load index from ID");
				Optional<String> result = dialog.showAndWait();
				
				if (result.isPresent()) {
					try {
						model.saveIndex(result.get());
						DialogUtils.getInfoAlert(
								"Save index", "Success.").show();;
					} catch (Exception e) {
						e.printStackTrace();
						DialogUtils.getErrorAlert(
								"Save index", e.getMessage()).show();
					}
				}
			}
		});
		clearIndex.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				MapComponent.clearSelectedTile();
				MapComponent.clearHighlights();
				model.clearIndex();
			}
		});
		saveCurrEntry.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				TextInputDialog dialog = new TextInputDialog();
				dialog.setTitle("Load index from ID");
				Optional<String> result = dialog.showAndWait();
				
				if (result.isPresent()) {
					try {
						model.saveCurrEntry(result.get());
						DialogUtils.getInfoAlert(
								"Save current entry", "Success.").show();
					} catch (Exception e) {
						DialogUtils.getErrorAlert(
								"Save current entry", e.getMessage()).show();
					}
				}
			}
		});
		loadWeights.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				TextInputDialog dialog = new TextInputDialog();
				dialog.setTitle("Load weights");
				Optional<String> result = dialog.showAndWait();
				
				if (result.isPresent()) {
					try {
						Map<String, Integer> weights = model
								.loadWeights(result.get());
						addStatWeightNodes(model, weights);
						DialogUtils.getInfoAlert(
								"Load weights", "Success.").show();;
					} catch (Exception e) {
						e.printStackTrace();
						DialogUtils.getErrorAlert(
								"Load weights", e.getMessage()).show();
					}
				}
			}
		});
		saveWeights.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				TextInputDialog dialog = new TextInputDialog();
				dialog.setTitle("Save weights");
				Optional<String> result = dialog.showAndWait();
				
				if (result.isPresent()) {
					try {
						model.saveWeights(result.get(), getWeights());
						DialogUtils.getInfoAlert(
								"Save weights", "Success.").show();;
					} catch (Exception e) {
						e.printStackTrace();
						DialogUtils.getErrorAlert(
								"Save weights", e.getMessage()).show();
					}
				}
			}
		});
		
		// Grid menu items
		hasGrid.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				DialogUtils.getInfoAlert(
						"Has grid?", "" + model.hasGrid()).show();
			}
		});
		toggleGrid.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				MapComponent.toggleGrid();
			}
		});
		toggleHighlights.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				MapComponent.toggleHighlights();
			}
		});
		
		// Control tab children
		flyToButton.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				double[] coords = parseCoordInput(selectionInput.getText());
				if (coords != null) {
					MapPoint target = new MapPoint(coords[0], coords[1]);
					map.flyTo(0, target, 0.1);
				} else {
					DialogUtils.getErrorAlert("Fly to",
							"Could not parse input: "
							+ "Invalid expression.").show();;
				}
			}
		});
		getIdButton.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasGrid()) {
					DialogUtils.getErrorAlert("Get ID",
							"Could not get ID: Missing grid.").show();
					return;
				}
				
				double[] coords = parseCoordInput(selectionInput.getText());
				if (coords != null) {
					try {
						Position2D pos = CRSUtils
								.toGeoPos(coords[0], coords[1]);
						pos = CRSUtils.geoToUtm(pos);
						if (model.getGrid().contains(pos)) {
							int[] ij = model.getGrid().find(pos);
							DialogUtils.getInfoAlert("Get ID", String.format(
									"i: %d, j: %d\nid: %s", ij[0], ij[1], model
									.getGrid().tiles[ij[0]][ij[1]].id())).show();;
						} else {
							DialogUtils.getErrorAlert("Select entry",
									"Point outside grid.").show();
						}
					} catch (Exception e) {
						DialogUtils.getErrorAlert("Get ID",
								e.getMessage()).show();;
					}
				} else {
					DialogUtils.getErrorAlert("Get ID",
							"Could not parse input: "
							+ "Invalid expression.").show();;
				}
			}
		});
		selectButton.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasIndex()) {
					DialogUtils.getErrorAlert("Select",
							"Could not get ID: Missing index.").show();
					return;
				}
				
				double[] coords = parseCoordInput(selectionInput.getText());
				if (coords != null) {
					try {
						Position2D pos = CRSUtils
								.toGeoPos(coords[0], coords[1]);
						pos = CRSUtils.geoToUtm(pos);
						if (model.getGrid().contains(pos)) {
							int[] ij = model.getGrid().find(pos);
							model.selectEntry(ij[0], ij[1]);
						} else {
							DialogUtils.getErrorAlert("Select entry",
									"Point outside grid.").show();
						}
					} catch (Exception e) {
						e.printStackTrace();
						DialogUtils.getErrorAlert("Select entry",
								e.getMessage()).show();;
					}
				} else {
					DialogUtils.getErrorAlert("Select entry",
							"Could not parse input: "
							+ "Invalid expression.").show();;
				}
			}
		});
		
		navigateCenter.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.CENTER);
			}
		});
		navigateW.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.W);
			}
		});
		navigateNW.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.NW);
			}
		});
		navigateN.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.N);
			}
		});
		navigateNE.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.NE);
			}
		});
		navigateE.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.E);
			}
		});
		navigateSE.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.SE);
			}
		});
		navigateS.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.S);
			}
		});
		navigateSW.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				navigate(model, NavDirection.SW);
			}
		});
		
		boundsFromPlace.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				try {
					UserBoundingBox bbox = Request
							.queryAreaBBox(boundsPlaceInput.getText(), 90);
					model.setBoundingBox(bbox);
					
					MapComponent.clearHighlights();
					MapComponent.addHighlight(
							MapComponent.mapPointsFromBBox(
									model.getBoundingBox()), Color.RED,
									1, Color.rgb(50, 0, 0, 0));
				} catch (IOException e) {
					DialogUtils.getErrorAlert("Bounds from place",
							"Could not get bounds: "
							+ "Failed to parse").show();;
				} catch (Exception e) {
					DialogUtils.getErrorAlert("Bounds from place",
							"Could not get bounds: "
							+ "Conversion error.").show();;
				}
			}
		});
		boundsFromCoord.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				try {
					double[] pos = parseCoordInput(
							boundsCoordInput.getText());
					model.setBoundingBox(UserBoundingBox.fromMeters(
							pos[0], pos[1],
							boundsInradius.getValue()));
					
					MapComponent.clearHighlights();
					MapComponent.addHighlight(
							MapComponent.mapPointsFromBBox(
									model.getBoundingBox()), Color.RED,
									1, Color.rgb(50, 0, 0, 0));
				} catch (Exception e) {
					DialogUtils.getErrorAlert("Bounds from inradius",
							e.getMessage()).show();
				}
			}
		});
		
		setGrid.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasBoundingBox()) {
					DialogUtils.getErrorAlert("Set grid",
							"Could not set grid: "
							+ "Missing bounding box.").show();
					return;
				}
				
				try {
					model.setGrid(new Grid(
							tileWidth.getValue(), tileHeight.getValue(),
							CRSUtils.defaultUtm.crs, model.getBoundingBox()));
					MapComponent.addGrid(model.getGrid());
					MapComponent.addHighlight(
							MapComponent.mapPointsFromBBox(
									model.getBoundingBox()), Color.RED,
									1, Color.rgb(50, 0, 0, 0));
				} catch (Exception e) {
					DialogUtils.getErrorAlert("Set grid",
							e.getMessage()).show();;
				}
			}
		});
		
		// Query tab children
		placesAdd.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!placesInput.getText().isEmpty()) {
					model.addPlace(placesInput.getText());
					placesList.setText(business.OSMnx.Request
							.formatPlaces(model.getPlaces()));
				}
			}
		});
		placesRemove.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!placesInput.getText().isEmpty()) {
					model.removePlace(placesInput.getText());
					placesList.setText(business.OSMnx.Request
							.formatPlaces(model.getPlaces()));
				}
			}
		});
		placesClear.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				model.clearPlaces();
				placesList.setText(business.OSMnx.Request
						.formatPlaces(model.getPlaces()));
			}
		});
		
		getWeights.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasSelectedEntry()) {
					DialogUtils.getErrorAlert("Get weights",
							"Could not get weights: "
							+ "No selected entry.").show();
				} else {
					Map<String, Integer> weights = new HashMap<>();
					Index index = model.getCurrIndex();
					boolean useConsolidated = (model
							.getCurrEntry().consolidated != null);
					for (String key: index.getKeys(useConsolidated))
						weights.put(key, 1);
					addStatWeightNodes(model, weights);
				}
			}
		});
		getMatches.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasIndex()) DialogUtils.getErrorAlert(
						"Get matches", "Could not get matches: "
						+ "Missing index.").show();
				if (!model.hasSelectedEntry()) DialogUtils.getErrorAlert(
						"Get matches", "Could not get matches: "
						+ "No selected entry.").show();
				
				matchesRows.getChildren().clear();
				MapComponent.clearHighlights();
				
				List<IndexEntry> matches = new ArrayList<>();
				if (weightsRows.getChildren().isEmpty()) getWeights.fire();
				
				try {
					Thread.sleep(250L);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				
				model.findClosest(matchesCount.getValue(),
						Model.SearchStrategy.DEFAULT, getWeights());
				
				int matchedCount = model.getMatchedEntries().size();
				int maxMatches = matchesCount.getValue();
				
				// Display
				for (int i = 0; i < maxMatches && i < matchedCount; i++) {
					IndexEntry entry = model.getMatchedEntries().get(i);
					matches.add(entry);
					
					int[] xy = model.getCurrIndex().find(entry);
					try {
						MapComponent.addHighlight(MapComponent.mapPointsFromTile(
								model.getGrid().tiles[xy[0]][xy[1]]),
								Color.PURPLE, 1.0, Color.rgb(50, 0, 50, 0.2));
					} catch (Exception e) {}
				}
				
				boolean useConsolidated = (model.getCurrEntry().consolidated != null);
				StatDisplay.withEntries(
						model, matches,
						Index.getTypedKeys(model
								.getCurrIndex().getKeys(useConsolidated),
								useConsolidated), useConsolidated)
				.show(new Pane());;
			}
		});
		getEntries.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasIndex()) DialogUtils.getErrorAlert(
						"Get matches", "Could not get matches: "
						+ "Missing index.").show();
				
				IndexEntry[][] entries = model.getCurrIndex().entries;
				int indexCols = entries.length;
				int indexRows = entries[0].length;
				
				List<IndexEntry> ie = new ArrayList<>();
				for (int y = 0; y < indexRows; y++)
					for (int x = 0; x < indexCols; x++)
						ie.add(entries[x][y]);
				
				if (!ie.isEmpty() == ie.size() > 0) {
					boolean useConsolidated = (ie.get(0).consolidated != null);
					StatDisplay.withEntries(
							model, ie,
							Index.getTypedKeys(model
									.getCurrIndex().getKeys(useConsolidated),
									useConsolidated), useConsolidated)
					.show(new Pane());;
				}
			}
		});
	}
	
	/**
	 * @param input
	 * @return latitude and longitude or null
	 */
	private static double[] parseCoordInput(String input) {
		Pattern regex = Pattern.compile("^\\d+.\\d+, \\d+.\\d+\\s*$");
		Matcher matcher = regex.matcher(input);
		if (!matcher.find()) return null;
		
		String[] splitInput = input.replace(" ", "").split(",");
		
		try {
			double lat = Double.parseDouble(splitInput[0]);
			double lon = Double.parseDouble(splitInput[1]);
			return new double[] {lat, lon};
		} catch(Exception e) {}
		
		return null;
	}
	
	private void navigate(Model model, NavDirection direction) {
		try {
			if (!model.hasIndex()) {
				DialogUtils.getErrorAlert("Navigate",
						"Could not navigate: Missing index.").show();
			} else if (!model.hasSelectedEntry()) {
				System.out.println("None selected"); // DEBUG
				try {
					MapPoint center = map.getCenter();
					Position2D pos = CRSUtils.toGeoPos(
							center.getLatitude(),
							center.getLongitude());
					pos = CRSUtils.geoToUtm(pos);
					int[] ij = model.getGrid().find(pos);
					model.selectEntry(ij[0], ij[1]);
				} catch(Exception e) {
					model.selectEntry(0, 0);
				}
			} else {
				int[] xy = model.getCurrEntryXY();
				int maxX = model.getGrid().tiles.length;
				int maxY = model.getGrid().tiles[0].length;
				
				switch(direction) {
				case CENTER:
					DialogUtils.getInfoAlert("Navigate",
							"x: " + xy[0] + " y: " + xy[1]).show();
					break;
				case E:
					if (xy[0] < maxX-1) xy[0]++;
					break;
				case N:
					if (xy[1] < maxY-1) xy[1]++;
					break;
				case NE:
					if (xy[0] < maxX-1 && xy[1] < maxY-1) { xy[0]++; xy[1]++; }
					break;
				case NW:
					if (xy[0] > 0 && xy[1] < maxY-1) { xy[0]--; xy[1]++; }
					break;
				case S:
					if (xy[1] > 0) xy[1]--;
					break;
				case SE:
					if (xy[0] < maxX-1 && xy[1] > 0) { xy[0]++; xy[1]--; }
					break;
				case SW:
					if (xy[0] > 0 && xy[1] > 0) { xy[0]--; xy[1]--; }
					break;
				case W:
					if (xy[0] > 0) { xy[0]--; }
					break;
				}
				
				model.selectEntry(xy[0], xy[1]);
			}
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	private void updateTotalWeight(int totalWeight) {
		weightsTotal.setText("Total weight: " + totalWeight);
	}
	
	/**
	 * @param model
	 * @param weights (optional, use null for default weights)
	 */
	private void addStatWeightNodes(Model model,
			Map<String, Integer> weights) {
		if (!model.hasIndex() || !model.hasSelectedEntry()) return;
		weightsRows.getChildren().clear();
		
		Map<String, Stat<Object>> stats;
		int weightsSum = 0;
		
		if (model.getCurrEntry().consolidated != null) {
			stats = model.getCurrEntry().consolidated.stats();
		} else {
			stats = model.getCurrEntry().stats;
		}
		
		List<StatWeightNode> nodes = new ArrayList<>();
		
		// Add from weights map
		for (String key: weights.keySet()) {
			int w = weights.get(key);
			nodes.add(new StatWeightNode(key, w));
			weightsSum += w;
		}
		
		// Add any if missing from main
		for (String key: stats.keySet()) {
			if (!weights.containsKey(key)) {
				nodes.add(new StatWeightNode(key, DEFAULT_STAT_WEIGHT));
				weightsSum += DEFAULT_STAT_WEIGHT;
			}
		}

		updateTotalWeight(weightsSum);
		
		Collections.sort(nodes, (a, b) -> a.getStat().compareTo(b.getStat()));
		weightsRows.getChildren().addAll(nodes);
	}
	
	private Map<String, Integer> getWeights() {
		Map<String, Integer> weights = new HashMap<>();
		for (Node node: weightsRows.getChildren())
			if (node instanceof StatWeightNode)
				weights.put(((StatWeightNode) node).getStat(),
						((StatWeightNode) node).getWeight());
		return weights;
	}
	
	public View(Control control, Model model, Stage primaryStage) {
		Scene scene = new Scene(this.pane, 1080, 720);
    	primaryStage.setScene(scene);
    	primaryStage.setTitle("Similarity Search");
    	primaryStage.show();
    	this.stage = primaryStage;
    	initComponents();
		initListeners(model);
	}
}
