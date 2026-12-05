package bt;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Features.Grid;
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import business.Index.Index;
import business.Index.IndexEntry;
import business.Index.IndexEntry.FeatureRecord;
import business.Index.IndexIO;
import business.OSMnx.Request;
import business.OSMnx.Request.NetworkType;

public class IndexTest {
	private static void indexEntryConstructorTest() {
		try {
			Position2D geoPos = CRSUtils.toGeoPos(51.1541956, 6.9927131);
			Tile tile = Tile.fromGeoCenterPoint("test", geoPos, 200.0);
			List<String> places = new ArrayList<String>();
			places.add("Solingen");
			IndexEntry ie = new IndexEntry(tile, Request.formatPlaces(places), NetworkType.drive);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void indexEntryOverlayConstructorTest() {
		try {
			Position2D geoPos = CRSUtils.toGeoPos(51.1541956, 6.9927131);
			Tile tile = Tile.fromGeoCenterPoint("test", geoPos, 200.0);
			Tile[] subTiles = tile.getOverlap();
			
			List<String> places = new ArrayList<String>();
			places.add("Solingen");
			
			FeatureRecord[] subRecs = new FeatureRecord[4];
			for (int i = 0; i < subRecs.length; i++)
				subRecs[i] = IndexEntry.getFeatures(
						subTiles[i], places.get(0), NetworkType.all);
			
			IndexEntry ie = new IndexEntry(tile,
					Request.formatPlaces(places), NetworkType.all);
			// System.out.println(ie.streetEntry.getAll());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void indexConstructorTest() {
		try {
			double tileWidth = 250.0;
			double tileHeight = 250.0;
			UserBoundingBox bbox = UserBoundingBox.fromMeters(
					51.164767, 7.023858, 500.0);
			
			Grid grid = new Grid(tileWidth, tileHeight,
					CRSUtils.defaultUtm.crs, bbox);
			
			String places = "[\"Solingen\"]";
			/*String places = "{\"city\": \"Solingen\", "
					+ "\"state\": \"North Rhine-Westphalia\", "
					+ "\"country\": \"Germany\"}";*/
			
			Index index = new Index(grid, places, NetworkType.drive, false);
			
			for (int i = 0; i < index.grid.tiles.length; i++)
				for (int j = 0; j < index.grid.tiles[0].length; j++)
					System.out.println(index.entries[i][j].id);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void indexIOTest() {
		try {
			Index index = IndexIO.indexFromFile("index_1000_1000");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private static void getFilteredKeysTest() {
		try {
			double tileWidth = 1000.0;
			double tileHeight = 1000.0;
			UserBoundingBox bbox = UserBoundingBox.fromMeters(
					51.164767, 7.023858, 500.0);
			
			Grid grid = new Grid(tileWidth, tileHeight,
					CRSUtils.defaultUtm.crs, bbox);
			
			String places = "[\"Solingen\"]";
			
			Index index = new Index(grid, places, NetworkType.drive, true);
		} catch(Exception e) { e.printStackTrace(); }
	}
	
	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		/*System.out.println("--- indexEntryConstructorTest() ---");
		indexEntryConstructorTest();*/
		/*System.out.println("--- indexEntryOverlayConstructorTest() ---");
		indexEntryOverlayConstructorTest();*/
		/*System.out.println("--- indexConstructorTest() ---");
		indexConstructorTest();*/
		/*System.out.println("--- indexIOTest() ---");
		indexIOTest();*/
		System.out.println("--- getFilteredKeysTest() ---");
		getFilteredKeysTest();
	}
}
