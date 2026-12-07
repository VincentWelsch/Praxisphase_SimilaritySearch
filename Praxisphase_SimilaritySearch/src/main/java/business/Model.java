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
					Color.rgb(0, 0, 50, 0.2));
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
		double value;
		
		Map<String, Stat<Object>> stats; Stat<Object> stat;
		boolean useConsolidated = (currEntry.consolidated != null);
		
		// Loop through index
		for (int i = 0; i < currIndex.entries.length; i++) {
			for (int j = 0; j < currIndex.entries[0].length; j++) {
				stats = !useConsolidated ? currIndex.entries[i][j].stats :
					currIndex.entries[i][j].consolidated.stats();
				if (!stats.containsKey(statKey)) continue;
				stat = stats.get(statKey);
				
				if (stat.getStatType() == StatType.intType) {
					value = (double)(int) stat.getValue();
				} else if (stat.getStatType() == StatType.doubleType) {
					value = (double) stat.getValue();
				} else {
					continue;
				}
				
				if (value == -1.0 || !Double.isFinite(value)) continue;
				if (!Double.isFinite(min)) {
					min = value; max = value;
				} else {
					min = Math.min(min, value);
					max = Math.max(max, value);
				}
			}
		}
		
		if (!Double.isFinite(min)) return null;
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
		boolean useConsolidated;
		
		Stat<Object> stat;
		Map<String, Double[]> minMax = new HashMap<>();
		double min; double max; double value; double normValue;
		
		double weightP; int weightsTotal = 0;
		for (Integer weight: weights.values()) weightsTotal += weight;
		
		int missingKeysCount;
		
		Map<String, Double> normCurrEntryStats = new HashMap<>();
		List<Pair<IndexEntry, Double>> distances = new ArrayList<>();
		double dist; double diff;
		
		// Get currEntryStats
		useConsolidated = (currEntry.consolidated != null);
		currEntryStats = !useConsolidated ?
				currEntry.stats :
					currEntry.consolidated.stats();
		
		// Get min and max of each key
		weightloop:
		for (String key: weights.keySet()) {
			double[] mm = findMinMax(key);
			if (mm == null || !Double.isFinite(mm[0]))
				continue weightloop;
			minMax.put(key, new Double[] {mm[0], mm[1]});
		}
		
		switch (strategy) {
		case DEFAULT:
			currentryloop: // Get reference score
			for (String key: currEntryStats.keySet()) {
				stat = currEntryStats.get(key);
				if (!minMax.containsKey(key)) continue;
				min = minMax.get(key)[0];
				max = minMax.get(key)[1];
				switch(stat.getStatType()) {
				case intType:
					value = (double)(int) stat.getValue();
					break;
				case doubleType:
					value = (double) stat.getValue();
					break;
				default:
					continue currentryloop;
				}
				if (value != -1 || Double.isFinite(value))
					normCurrEntryStats.put(key, min == max ?
							1.0 : (value - min) / (max - min));
			}
			
			// Get individual scores
			for (int y = 0; y < indexRows; y++) {
				entryloop:
				for (int x = 0; x < indexCols; x++) {
					if (x == currEntryXY[0] && y == currEntryXY[1]) {
						distances.add(new Pair<IndexEntry, Double>(
								currEntry, 0.0));
						continue;
					}
					
					missingKeysCount = 0;
					dist = 0.0;
					IndexEntry entry = currIndex.entries[x][y];
					stats = !useConsolidated ?
							entry.stats : entry.consolidated.stats();
					
					weightloop:
					for (String key: minMax.keySet()) {
						// Zero padding (assumes that data is complete and missing means 0)
						if (!stats.containsKey(key)) {
							if (currEntryStats.containsKey(key))
								missingKeysCount++;
							continue weightloop;
						}
						
						weightP = (double) weights.get(key) / (double) weightsTotal;
						min = minMax.get(key)[0];
						max = minMax.get(key)[1];
						diff = 0.0;
						
						stat = stats.get(key);
						
						switch(stat.getStatType()) {
						case intType:
							value = (double)(int) stat.getValue();
							break;
						case doubleType:
							value = (double) stat.getValue();
							break;
						default:
							continue weightloop;
						}
						
						if (value == -1 || !Double.isFinite(value)) {
							if (currEntryStats.containsKey(key))
								missingKeysCount++;
							continue weightloop;
						}
						
						normValue = (value - min) / (max - min);
						diff = normCurrEntryStats.containsKey(key) ?
								normValue - normCurrEntryStats.get(key) :
									normValue - 0.0; // Zero padding
						dist += weightP * (diff * diff);
					}
					
					dist = Math.sqrt(dist);
					distances.add(new Pair<IndexEntry, Double>(entry, dist));
					System.out.println(String.format(
							"dist curr to %s:\t%.4f (missing %d keys)",
							entry.id, dist, missingKeysCount)); // DEBUG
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
