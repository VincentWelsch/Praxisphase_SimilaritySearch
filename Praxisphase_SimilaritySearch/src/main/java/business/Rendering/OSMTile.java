package business.Rendering;

import business.Geo.CoordUtils;

public class OSMTile {
	private int z;
	private double latitude;
	private double longitude;
	private TileID tileID;
	
	public int getZ() { return z; }
	public double getLatitude() { return latitude; }
	public double getLongitude() { return longitude; }
	public TileID getTileID() { return tileID; }
	
	private void setZ(int z) {
		if (z < 0 || z > 19)throw new IllegalArgumentException(
				"Could not create OSMTile: "
				+ "Zoom level must be between 0 and 19.");
		this.z = z;
	}
	private void setCoords(double latitude, double longitude) {
		CoordUtils.validate(latitude, longitude);
		this.latitude = latitude;
		this.longitude = longitude;
	}
	
	public TileID toTileID() {
		// Credit: https://www.netzwolf.info/geo/math/tilebrowser.html?lat=51.157800&lon=6.865500&zoom=14
		// Radians
		double lonRad = Math.toRadians(longitude);
		double latRad = Math.toRadians(latitude);
		// Mercator projection
		double lonMer = lonRad;
		double latMer = Math.log(Math.tan(latRad) + 1 / Math.cos(latRad));
		// Map coords
		double x = (1 + lonMer / Math.PI) / 2;
		double y = (1 - latMer / Math.PI) / 2;
		// Map tile
		int n = (int) Math.pow(2, z);
		int tileX = (int) (x * n);
		int tileY = (int) (y * n);
		
		// DEBUG
		/*System.out.println("x (lon) y (lat)");
		System.out.println("rad " + lonRad + " " + latRad);
		System.out.println("Mer " + lonMer + " " + latMer);
		System.out.println("map " + x + " " + y);
		System.out.println("end " + tileX + " " + tileY);*/
		
		return new TileID(z, tileX, tileY);
	}
	
	public static TileID toTileID(int z, double latitude, double longitude) {
		OSMTile tile = new OSMTile(z, latitude, longitude);
		return tile.tileID;
	}
	
	public OSMTile(int z, double latitude, double longitude) {
		setZ(z); setCoords(latitude, longitude);
		this.tileID = toTileID();
	}
}
