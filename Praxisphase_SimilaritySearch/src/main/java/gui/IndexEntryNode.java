package gui;

import org.geotools.geometry.Position2D;

import com.gluonhq.maps.MapPoint;

import business.Model;
import business.CRS.CRSUtils;
import business.Features.BuildingsEntry.BStat;
import business.Features.Landuse;
import business.Features.LanduseEntry;
import business.Features.StreetEntry.SStat;
import business.Features.StreetEntry.StatType;
import business.Index.IndexEntry;
import gui.Map.MapComponent;
import gui.dialog.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class IndexEntryNode extends BorderPane {
	public class Pair<K, V> {
		protected K key;
		protected V value;
		public K getKey() { return key; }
		public V getValue() { return value; }
		protected Pair(K key, V value) {
			this.key = key;
			this.value = value;
		}
	}
	
	protected Model model;
	protected IndexEntry entry;
	protected HBox header = new HBox();
	protected Label rankLabel = new Label("?.");
	protected Label idLabel = new Label("Missing id");
	
	protected TableView<Pair<String, String>> statTable =
			new TableView<>();
	protected TableColumn<Pair<String, String>, String> statName =
			new TableColumn<>("Stat");
	protected TableColumn<Pair<String, String>, String> statValue =
			new TableColumn<>("Value");
	
	/*protected TableView<String> buildingsTable = new TableView<>();
	protected TableView<String> landuseTable = new TableView<>();*/
	
	protected HBox footer = new HBox();
	protected Button selectEntry = new Button("Select");
	protected Button flyToEntry = new Button("Fly to");
	
	private void initComponents() {
		// Header
		rankLabel.setPrefWidth(50);
		idLabel.setWrapText(true);
		header.getChildren().addAll(rankLabel, idLabel);
		
		// Stats
		statName.setCellValueFactory(new PropertyValueFactory
				<Pair<String, String>, String>("key"));
		statValue.setCellValueFactory(new PropertyValueFactory
				<Pair<String, String>, String>("value"));
		statTable.getColumns().addAll(statName, statValue);
		statTable.setItems(getEntryStatList());
		
		// Footer
		footer.getChildren().addAll(flyToEntry, selectEntry);
		
		// Layout
		setTop(header);
		setCenter(statTable);
		setBottom(footer);
	}
	
	private void initListeners() {
		flyToEntry.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasIndex()) {
					DialogUtils.getErrorAlert("Select index entry",
							"Could not select index entry: "
							+ "Missing index.").show();
					return;
				}
				try {
					int[] xy = model.getCurrIndex().find(entry);
					Position2D pos = model.getGrid()
							.tiles[xy[0]][xy[1]].getCenter();
					pos = CRSUtils.utmToGeo(pos);
					MapComponent.getInstance().flyTo(0,
							new MapPoint(pos.y, pos.x), 0.5);
				} catch(Exception e) {}
			}
		});
		selectEntry.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent t) {
				if (!model.hasIndex()) {
					DialogUtils.getErrorAlert("Select index entry",
							"Could not select index entry: "
							+ "Missing index.").show();
					return;
				}
				model.selectEntry(entry);
			}
		});
	}
	
	private ObservableList<Pair<String, String>> getEntryStatList() {
		ObservableList<Pair<String, String>> items = FXCollections
				.observableArrayList();
		// Street entry
		for (SStat streetStat: SStat.values()) {
			if (streetStat.statType == StatType.doubleMap
					|| streetStat.statType == StatType.intMap
					|| entry.streetEntry.get(streetStat) == null)
				continue;
			
			/* double value;
			if (streetStat.statType == StatType.intType) {
				value = (double)(int) entry.streetEntry.get(streetStat);
			} else {
				value = (double) entry.streetEntry.get(streetStat);
			}*/
			
			items.add(new Pair<String, String>(
					streetStat.toString(), entry.streetEntry.get(streetStat).toString()));
		}
		
		// Buildings entry
		for (BStat buildStat: BStat.values()) {
			/* double value;
			if (buildStat == BStat.count) {
				value = (double)(int) entry.buildingsEntry.get(buildStat);
			} else {
				value = (double) entry.buildingsEntry.get(buildStat);
			}*/
			
			items.add(new Pair<String, String>(
					buildStat.toString(), "" + entry.buildingsEntry.get(buildStat)));
		}
		
		// Landuse entry
		for (Landuse.Type landuse: Landuse.Type.values()) {
			if (entry.landuseEntries.containsKey(landuse)) {
				LanduseEntry le = entry.landuseEntries.get(landuse);
				if (le.getArea() > 0.0) {
					items.add(new Pair<String, String>(
							"" + landuse + "_area",
							"" + le.getArea()));
					items.add(new Pair<String, String>(
							"" + landuse + "_areaShare",
							"" + le.getAreaShare()));
				}
			}
		}
		
		return items;
	}
	
	protected IndexEntryNode(Model model, IndexEntry entry,
			int rank) {
		this.model = model;
		this.entry = entry;
		if (rank != -1)
			rankLabel.setText("" + rank + ".");
		idLabel.setText(entry.id);
		
		initComponents();
		initListeners();
	}
}
