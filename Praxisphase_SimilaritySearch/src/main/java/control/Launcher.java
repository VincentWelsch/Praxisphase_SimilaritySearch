package control;

public class Launcher {
	// Credit: https://stackoverflow.com/a/67854230
	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		MainApp.main(args);
	}

}
