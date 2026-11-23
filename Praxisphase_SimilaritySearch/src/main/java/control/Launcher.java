package control;

public class Launcher {

	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		MainApp.main(args);
	}

}
