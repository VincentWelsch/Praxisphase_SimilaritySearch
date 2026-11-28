package gui;

import business.Model;
import business.Index.IndexEntry;
import gui.dialog.DialogUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class IndexEntryNode extends BorderPane {
	protected Model model;
	protected IndexEntry entry;
	protected HBox header = new HBox();
	protected Label rankLabel = new Label("?.");
	protected Label idLabel = new Label("Missing id");
	
	protected TableView<String> streetTable = new TableView<>();
	protected TableColumn<String, String> streetStat =
			new TableColumn<>("Stat");
	protected TableColumn<String, Double> streetValue =
			new TableColumn<>("Value");
	
	protected TableView<String> buildingsTable = new TableView<>();
	protected TableView<String> landuseTable = new TableView<>();
	
	protected HBox footer = new HBox();
	protected Button selectEntry = new Button("Select");
	
	private void initComponents() {
		rankLabel.setPrefWidth(50);
		idLabel.setWrapText(true);
		header.getChildren().addAll(rankLabel, idLabel);
		
		// TODO: Display stats
		
		// TODO: Add buttons
		footer.getChildren().addAll();
		
		// Layout
		setTop(header);
		setBottom(footer);
	}
	
	private void initListeners() {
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
	
	protected IndexEntryNode(Model model, IndexEntry entry,
			int rank) {
		this.model = model;
		this.entry = entry;
		if (rank != -1)
			rankLabel.setText("" + rank + ".");
		idLabel.setText(entry.id);
		
		// TODO
		
		initComponents();
		initListeners();
	}
}
