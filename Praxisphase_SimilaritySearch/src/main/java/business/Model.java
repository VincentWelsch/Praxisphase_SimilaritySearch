package business;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;

import business.CRS.CRSUtils;
import business.Features.Grid;
import business.Geo.UserBoundingBox;
import business.Index.Index;
import business.Index.IndexEntry;
import business.Index.IndexIO;
import business.OSMnx.Request.NetworkType;
import control.Control;
import gui.Map.MapComponent;
import gui.dialog.DialogUtils;
import javafx.scene.paint.Color;

public class Model {
	public enum SearchStrategy { DEFAULT; }
	
	private Control control;
	
	private UserBoundingBox boundingBox = null;
	private Grid currGrid = null;
	private Index currIndex = null;
	private IndexEntry currEntry = null;
	private int[] currEntryXY = null;
	private List<IndexEntry> matchedEntries = null;
	private List<String> places = new ArrayList<>();
	
	public boolean hasBoundingBox() {
		return (boundingBox != null);
	}
	public boolean hasGrid() {
		return (currGrid != null);
	}
	public boolean hasIndex() {
		return (currIndex != null);
	}
	public boolean hasSelectedEntry() {
		return (currEntry != null);
	}
	public boolean hasMatchedEntries() {
		return (matchedEntries != null && matchedEntries.size() > 0);
	}
	
	public UserBoundingBox getBoundingBox() {
		return boundingBox;
	}
	public void setBoundingBox(UserBoundingBox boundingBox)
			throws TransformException {
		if (!boundingBox.getCoordinateReferenceSystem()
				.equals(CRSUtils.defaultUtm.crs)) {
			this.boundingBox = boundingBox
					.toCRS(CRSUtils.defaultUtm.crs);
		} else {
			this.boundingBox = boundingBox;
		}
		clearIndex();
		currGrid = null;
	}
	
	public Grid getGrid() {
		return currGrid;
	}
	public void setGrid(Grid grid) {
		clearIndex();
		this.currGrid = grid;
	}
	
	public IndexEntry getCurrEntry() {
		return currEntry;
	}
	public Index getCurrIndex() {
		return currIndex;
	}
	public int[] getCurrEntryXY() {
		return currEntryXY.clone();
	}
	public List<IndexEntry> getMatchedEntries() {
		return new ArrayList<IndexEntry>(matchedEntries);
	}
	public List<String> getPlaces() {
		return new ArrayList<String>(places);
	}
	
	public void newIndex(Grid grid, String places, NetworkType networkType)
			throws MismatchedDimensionException, TransformException,
			FactoryException, IOException,
			InterruptedException, ExecutionException {
		currIndex = new Index(grid, places, networkType, false);
	}
	public void newOverlapIndex(Grid grid, String places,
			NetworkType networkType) throws MismatchedDimensionException,
			TransformException, FactoryException, IOException,
			InterruptedException, ExecutionException {
		currIndex = new Index(grid, places, networkType, true);
	}
	
	public void loadIndex(String indexID)
			throws ClassNotFoundException, IOException {
		File f = new File(IndexIO.I_FILE_PATH
				+ IndexIO.getFileName(indexID));
		if (f.exists()) {
			currIndex = Index.fromFile(indexID);
		} else {
			throw new IOException("Could not load index: File not found.");
		}
	}
	
	public String saveIndex() throws Exception {
		if (currIndex == null) throw new Exception(
				"Could not save current index: Is null.");
		IndexIO.indexToFile(currIndex);
		return currIndex.id;
	}
	
	public void clearIndex() {
		currEntry = null;
		currEntryXY = null;
		matchedEntries = null;
		currIndex = null;
	}
	
	public void selectEntry(int x, int y) throws Exception {
		if (currIndex == null)
			throw new Exception(
					"Could not select entry: No index loaded.");
		if (currIndex.entries.length <= x 
				|| currIndex.entries[0].length <= y)
			throw new IllegalArgumentException(
					"Could not select entry: Out of bounds.");
		currEntry = currIndex.entries[x][y];
		currEntryXY = new int[] {x, y};
		System.out.println("Selected " + x + " " + y); // DEBUG
		MapComponent.setSelectedTile(MapComponent
			.mapPointsFromTile(
					currGrid.tiles[x][y]),
					Color.BLUE, 1,
					Color.rgb(0, 0, 50, 0.5));
	}
	
	public void selectEntry(IndexEntry entry) {
		if (hasIndex()) {
			int[] xy = currIndex.find(entry);
			if (xy != null) {
				try {
					selectEntry(xy[0], xy[1]);
					return;
				} catch (Exception e) {
					DialogUtils.getErrorAlert("Select entry",
							e.getMessage()).show();
				}
			}
		}
		DialogUtils.getErrorAlert("Select entry",
				"Could not select entry: Entry not found in index.");
	}
	
	public void loadEntry(String entryID)
			throws ClassNotFoundException, IOException {
		File f = new File(IndexIO.E_FILE_PATH
				+ IndexIO.getFileName(entryID));
		if (f.exists()) {
			currEntry = IndexIO.entryFromFile(entryID);
			currEntryXY = currIndex.find(currEntry);
		}
	}
	
	public String saveCurrEntry() throws Exception {
		if (currEntry == null) throw new Exception(
				"Could not save current entry: Is null.");
		IndexIO.entryToFile(currEntry);
		return currEntry.id;
	}
	
	public List<String> saveMatchedEntries() throws Exception {
		if (matchedEntries == null || matchedEntries.isEmpty())
			throw new Exception(
					"Could not save matched entries: "
					+ "None were found.");
		List<String> ids = new ArrayList<String>();
		for (IndexEntry entry: matchedEntries) {
			IndexIO.entryToFile(entry);
			ids.add(entry.id);
		}
		return ids;
	}
	
	public void findClosest(int count, SearchStrategy strategy) {
		if (count <= 0) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "Count must be positive number.");
		if (!hasIndex()) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "Missing index.");
		
		matchedEntries = new ArrayList<IndexEntry>();
		int indexCols = currIndex.entries.length;
		int indexRows = currIndex.entries[0].length;
		System.out.println("cols " + indexCols); // DEBUG
		System.out.println("rows " + indexRows); // DEBUG
		IndexEntry[] linear = new IndexEntry[indexCols * indexRows];
		
		for (int i = 0; i < linear.length; i++)
			linear[i] = currIndex.entries[i % indexCols][i / indexCols];
		
		switch (strategy) {
		case DEFAULT:
			for (int i = 0; i < count && i < linear.length; i++) // TEST
				matchedEntries.add(linear[i]); // TEST
			// TODO
			break;
		}
	}
	
	public void clearCurrEntry() {
		currEntry = null;
		matchedEntries = null;
		currEntryXY = null; 
	}
	
	public void clearMatchedEntries() { matchedEntries = null; }
	
	public void addPlace(String place) {
		if (!places.contains(place))
			places.add(place); // TODO: Sanitize
	}
	
	public void removePlace(String place) {
		if (places.contains(place)) places.remove(place);
	}
	
	public void clearPlaces() {
		places.clear();
	}
	
	public Model(Control control) {
		this.control = control;
	}
}
