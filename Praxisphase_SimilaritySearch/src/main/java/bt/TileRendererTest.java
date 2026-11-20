package bt;

import business.Rendering.OSMTile;
import business.Rendering.TileID;

public class TileRendererTest {
	private static void toTileIDTest() {
		// Example: https://geoapihub.in/tools/tile-calculator/?lat=51.163763&lon=7.08054&z=11
		TileID tileID = OSMTile.toTileID(11, 51.163763, 7.08054);
		System.out.println("Control:\n\tz = 11\n\tx = 1064\n\ty = 684");
		System.out.println("Calculated: " + tileID.format() + "\n");
		
		// Example: https://www.netzwolf.info/geo/math/tilebrowser.html?lat=51.157800&lon=6.865500&zoom=14
		tileID = OSMTile.toTileID(14, 51.1578, 6.8655);
		System.out.println("Control:\n\tz = 14\n\tx = 8504\n\ty = 5473");
		System.out.println("Calculated: " + tileID.format());
		
		// System.out.println(tileID.equals(OSMTile.toTileID(14, 51.1578, 6.8655)));
	}
	
	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		System.out.println("--- toTileIDTest() ---");
		toTileIDTest();
	}

}
