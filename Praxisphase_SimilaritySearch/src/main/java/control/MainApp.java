package control;

import business.Model;
import gui.View;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		Control control = new Control();
		Model model = new Model(control);
		View view = new View(control, model, primaryStage);
	}

}
