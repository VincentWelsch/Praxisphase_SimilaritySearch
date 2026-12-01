package gui;

import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.HBox;

public class StatWeightNode extends HBox {
	public static final int DEFAULT_WEIGHT = 1;
	
	private Label statLabel = new Label();
	private Spinner<Integer> weightSpinner = new Spinner<>();
	
	public String getStat() { return statLabel.getText(); }
	public int getWeight() { return weightSpinner.getValue(); }
	
	public StatWeightNode(String stat, int weight) {
		statLabel.setText(stat);
		weightSpinner.setValueFactory(new SpinnerValueFactory
				.IntegerSpinnerValueFactory(0, 100, weight, 1));
		weightSpinner.setEditable(true);
		statLabel.setPrefWidth(200);
		weightSpinner.setPrefWidth(100);
		getChildren().addAll(statLabel, weightSpinner);
	}
}
