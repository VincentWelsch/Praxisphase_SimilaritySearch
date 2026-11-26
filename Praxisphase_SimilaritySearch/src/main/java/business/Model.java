package business;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;

import business.Features.Grid;
import business.Index.Index;
import business.Index.IndexEntry;
import business.Index.IndexIO;
import business.OSMnx.Request.NetworkType;
import control.Control;

public class Model {
	public enum SearchStrategy { DEFAULT; }
	
	private Control control;
	
	private Index currIndex = null;
	private IndexEntry currEntry = null;
	private List<IndexEntry> matchedEntries = null;
	private List<String> places = new ArrayList<>();
	
	public boolean hasIndex() {
		return (currIndex != null);
	}
	public boolean hasSelectedEntry() {
		return (currEntry != null);
	}
	public boolean hasMatchedEntries() {
		return (matchedEntries != null && matchedEntries.size() > 0);
	}
	
	public IndexEntry getCurrEntry() {
		return currEntry;
	}
	public List<IndexEntry> getMatchedEntries() {
		return new ArrayList<IndexEntry>(matchedEntries);
	}
	
	public void newIndex(Grid grid, String places, NetworkType networkType)
			throws MismatchedDimensionException, TransformException,
			FactoryException, IOException,
			InterruptedException, ExecutionException {
		currIndex = new Index(grid, places, networkType);
	}
	
	public void loadIndex(String indexID)
			throws ClassNotFoundException, IOException {
		File f = new File(IndexIO.getFileName(indexID));
		if (f.exists())
			currIndex = Index.fromFile(indexID);
	}
	
	public String saveIndex() throws Exception {
		if (currIndex == null) throw new Exception(
				"Could not save current index: Is null.");
		IndexIO.indexToFile(currIndex);
		return currIndex.id;
	}
	
	public void clearIndex() {
		currEntry = null;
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
	}
	
	public void loadEntry(String entryID)
			throws ClassNotFoundException, IOException {
		File f = new File(IndexIO.getFileName(entryID));
		if (f.exists())
			currEntry = IndexIO.entryFromFile(entryID);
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
		switch (strategy) {
		case DEFAULT:
			// TODO
			break;
		}
		// TODO
		matchedEntries = new ArrayList<IndexEntry>();
		// for (...) matchedEntries.add(...);
	}
	
	public void clearCurrEntry() {
		currEntry = null; matchedEntries = null;
	}
	
	public void clearMatchedEntries() { matchedEntries = null; }
	
	public void addPlace(String place) {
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
