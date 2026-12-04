package gui;

import java.util.Map;

import org.geotools.geometry.Position2D;

import com.gluonhq.maps.MapPoint;

import business.Model;
import business.CRS.CRSUtils;
import business.Features.BuildingsEntry.BStat;
import business.Features.Landuse;
import business.Features.LanduseEntry;
import business.Features.Pair;
import business.Features.Stat;
import business.Features.StatType;
import business.Features.StreetEntry.SStat;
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

@Deprecated
public class IndexEntryNode extends BorderPane {
	protected Model model;
	protected IndexEntry entry;
	protected HBox header = new HBox();
	protected Label rankLabel = new Label("?.");
	protected Label idLabel = new Label("Missing id");
	
	protected TableView<Pair<String, String>> statTable =
			new TableView<>();
	protected TableColumn<Pair<String, String>, String> entryType =
			new TableColumn<>("");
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
		statTable.setPrefHeight(300);
		statTable.getColumns().addAll(statName, statValue);
		statTable.setItems(getEntryStatList());
		statTable.getSortOrder().add(statName);
		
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
		Map<String, Stat<Object>> stats;
		if (entry.consolidated != null) {
			stats = entry.consolidated.stats();
		} else {
			stats = entry.stats;
		}
		
		for (String key: stats.keySet()) {
			Stat<Object> stat = stats.get(key);
			switch(stat.getStatType()) {
			case intType:
				items.add(new Pair<String, String>(key,
						"" + (int) entry.stats.get(key).getValue()));
				break;
			case doubleType:
				items.add(new Pair<String, String>(key,
						"" + (double) entry.stats.get(key).getValue()));
				break;
			default:
				continue;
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
