package business;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.geotools.api.referencing.operation.TransformException;

import business.CRS.CRSUtils;
import business.Features.Grid;
import business.Features.Pair;
import business.Features.Stat;
import business.Features.StatType;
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
	
	private static final double MISSING_STAT_PENALTY = 1.0;
	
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
	
	public void newIndex(Grid grid, String places,
			NetworkType networkType) throws Exception {
		currIndex = new Index(grid, places, networkType, false);
	}
	public void newOverlapIndex(Grid grid, String places,
			NetworkType networkType) throws Exception {
		currIndex = new Index(grid, places, networkType, true);
	}
	
	public void loadIndex(String indexID)
			throws ClassNotFoundException, IOException {
		File f = new File(IndexIO.I_FILE_PATH
				+ IndexIO.getFileName(indexID));
		if (f.exists()) {
			currIndex = Index.fromFile(indexID);
			currGrid = currIndex.grid;
		} else {
			throw new IOException("Could not load index: File not found.");
		}
	}
	
	public String saveIndex(String fileName) throws Exception {
		if (currIndex == null) throw new Exception(
				"Could not save current index: Is null.");
		IndexIO.indexToFile(currIndex, fileName);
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
	
	public String saveCurrEntry(String fileName) throws Exception {
		if (currEntry == null) throw new Exception(
				"Could not save current entry: Is null.");
		IndexIO.entryToFile(currEntry, fileName);
		return currEntry.id;
	}
	
	public List<String> saveMatchedEntries(String fileName) throws Exception {
		if (matchedEntries == null || matchedEntries.isEmpty())
			throw new Exception(
					"Could not save matched entries: "
					+ "None were found.");
		List<String> ids = new ArrayList<String>();
		for (IndexEntry entry: matchedEntries) {
			IndexIO.entryToFile(entry, fileName);
			ids.add(entry.id);
		}
		return ids;
	}
	
	public double[] findMinMax(String statKey) {
		if (!hasIndex()) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "Missing index.");
		double min = Double.NaN;
		double max = Double.NaN;
		
		Stat<Object> stat = null;
		
		// Begin with first entry
		if (currEntry.consolidated != null) {
			stat = currIndex.entries[0][0]
					.consolidated.stats().get(statKey);
		} else {
			stat = currIndex.entries[0][0].stats.get(statKey);
		}
		
		if (stat == null) return null;
		
		if (stat.getStatType() == StatType.intType) {
			min = (double)(int) stat.getValue();
			max = min;
		} else if (stat.getStatType() == StatType.doubleType) {
			min = (double) stat.getValue();
			max = min;
		}
		
		// Loop through index
		for (int i = 0; i < currIndex.entries.length; i++) {
			for (int j = 0; j < currIndex.entries[0].length; j++) {
				if (stat.getStatType() == StatType.intType) {
					min = Math.min(min, (double)(int) stat.getValue());
					max = Math.max(max, (double)(int) stat.getValue());
				} else if (stat.getStatType() == StatType.doubleType) {
					min = Math.min(min, (double) stat.getValue());
					max = Math.max(max, (double) stat.getValue());
				}
			}
		}
		
		return new double[] {min, max};
	}
	
	public double norm(double x, double min, double max) {
		return (x - min) / (max - min);
	};
	
	public void findClosest(int count, SearchStrategy strategy,
			Map<String, Integer> weights) {
		if (count < 1) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "Count must be positive number.");
		if (weights.size() < 1) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "Emtpy weights.");
		if (!hasIndex()) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "Missing index.");
		if (!hasSelectedEntry()) throw new IllegalArgumentException(
				"Could not find closest matches: "
				+ "No entry selected.");
		
		matchedEntries = new ArrayList<IndexEntry>();
		int indexCols = currIndex.entries.length;
		int indexRows = currIndex.entries[0].length;
		
		Map<String, Stat<Object>> stats;
		Map<String, Stat<Object>> currEntryStats;
		
		if (currEntry.consolidated != null) {
			currEntryStats = currEntry.consolidated.stats();
		} else {
			currEntryStats = currEntry.stats;
		}
		
		List<Pair<IndexEntry, Double>> distances = new ArrayList<>();
		Map<String, Double[]> minMax = new HashMap<>();
		int currEntryKeyCount = currEntryStats.keySet().size();
		int missingKeysCount;
		double dist; double weightP; double diff;
		int weightsTotal = 0;
		
		for (Integer weight: weights.values()) weightsTotal += weight;
		
		switch (strategy) {
		case DEFAULT: // Per row
			weightloop:
			for (String key: weights.keySet()) {
				double[] mm = findMinMax(key);
				if (mm == null || !Double.isFinite(mm[0]))
					continue weightloop;
				minMax.put(key, new Double[] {mm[0], mm[1]});
			}
			
			entryloop:
			for (int y = 0; y < indexRows; y++) {
				for (int x = 0; x < indexCols; x++) {
					if (x == currEntryXY[0] && y == currEntryXY[1])
						distances.add(new Pair<IndexEntry, Double>(
								currEntry, 0.0));
					
					missingKeysCount = 0;
					dist = 0.0;
					IndexEntry entry = currIndex.entries[x][y];
					if (entry.consolidated != null) {
						stats = entry.consolidated.stats();
					} else {
						stats = entry.stats;
					}
					
					weightloop:
					for (String key: weights.keySet()) {
						weightP = (double) weights.get(key) / (double) weightsTotal;
						diff = 0.0;
						
						// Gower's distance for keys not in entry
						if (!stats.containsKey(key)) {
							if (currEntryStats.containsKey(key))
								missingKeysCount++;
							continue weightloop;
						}
						
						Stat<Object> stat = stats.get(key);
						switch(stat.getStatType()) {
						case intType:
							if ((int) stat.getValue() == -1) {
								if (currEntryStats.containsKey(key))
									missingKeysCount++;
								continue weightloop;
							}
							
							diff = currEntryStats.containsKey(key) ?
									(double)(int) stat.getValue()
									- (double)(int) currEntryStats.get(key).getValue() :
										(double)(int) stat.getValue();
							// Note: Zero padding for currEntry. Mostly affects landuse.
							dist += weightP * (diff * diff);
							break;
						case doubleType:
							if (!Double.isFinite((double) stat.getValue())) {
								if (currEntryStats.containsKey(key))
									missingKeysCount++;
								continue weightloop;
							}
							
							diff = currEntryStats.containsKey(key) ?
									(double) stat.getValue()
									- (double) currEntryStats.get(key).getValue() :
										(double) stat.getValue();
							// Note: Zero padding for currEntry. Mostly affects landuse.
							dist += weightP * (diff * diff);
							break;
						default:
							break;
						}
					}
					
					dist *= currEntryKeyCount / (currEntryKeyCount - missingKeysCount); // Gower's
					distances.add(new Pair<IndexEntry, Double>(entry,
							Math.sqrt(dist)));
					System.out.println(entry.id + " " + dist); // DEBUG
				}
			}
			Collections.sort(distances, (a, b)
					-> Double.compare(a.getValue(), b.getValue()));
			for (Pair<IndexEntry, Double> pair: distances)
				matchedEntries.add(pair.getKey());
			break;
		}
	}
	
	public Map<String, Integer> loadWeights(String name)
			throws IOException {
		return IndexIO.weightsFromFile(name);
	}
	
	public void saveWeights(String name,
			Map<String, Integer> weights)
			throws IOException {
		IndexIO.weightsToFile(name, weights);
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
