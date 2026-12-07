package business.Index;

import java.io.IOException;
import java.io.Serializable;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Features.Building;
import business.Features.BuildingsEntry;
import business.Features.BuildingsEntry.BStat;
import business.Features.FeatureEntry;
import business.Features.Landuse;
import business.Features.LanduseEntry;
import business.Features.LanduseEntry.LStat;
import business.Features.Stat;
import business.Features.StatType;
import business.Features.Street;
import business.Features.StreetEntry;
import business.Features.StreetEntry.SStat;
import business.Features.Tile;
import business.Geo.UserBoundingBox;
import business.Geo.Way;
import business.OSMnx.Request.NetworkType;
import business.Overpass.Element.Area;
import business.Overpass.Element.Type;
import business.Overpass.Request;
import business.Overpass.Request.ResponseUsage;

public class IndexEntry implements Serializable {
	private static final long serialVersionUID = 1L;
	private static final int DEFAULT_MIN_OVERRULE_COUNT = 3;
	private static final int DEFAULT_MIN_SUB_COUNT = 2;

	/** Used to bundle different entry types together. */
	public record FeatureRecord(
			StreetEntry streetEntry,
			BuildingsEntry buildingsEntry,
			Map<Landuse.Type, LanduseEntry> landuseEntries)
			implements Serializable {}
	
	public record VarRecord(
			int n, double avg,
			double var, double varCo) implements Serializable {}
	
	public record ConsolidatedEntry(
			Map<String, Stat<Object>> stats,
			Map<String, VarRecord> variances) implements Serializable {
		public String formatVarRecord() {
			String lines = "";
			List<String> keys = new ArrayList<>();
			
			keys.addAll(variances.keySet());
			Collections.sort(keys, (a, b) -> a.compareTo(b));
			
			for (String key: keys) {
				VarRecord varRec = variances.get(key);
				lines += String.format("%s"
						+ "\n\tn:     %d"
						+ "\n\tavg:   %f"
						+ "\n\tvarCo: %f\n",
						key, varRec.n(), varRec.avg(),
						varRec.varCo());
			}
			return lines;
		}
	}
	
	public String id;
	public Map<String, Stat<Object>> stats;
	public ConsolidatedEntry consolidated = null;
	
	public static String getDefaultPlaces() {
		String places = "{"
				+ "\"state\": \"North Rhine-Westphalia\", "
				+ "\"country\": \"Germany\""
				+ "}";
		return places;
	}
	
	@SuppressWarnings("unchecked")
	public static FeatureRecord getFeatures(Tile tile,
			String places, NetworkType networkType)
					throws MismatchedDimensionException,
					TransformException, FactoryException,
					IOException, InterruptedException,
					ExecutionException{
		Position2D[] corners = tile.getCorners(); // Q1, Q2, Q3, Q4
		Position2D q1 = CRSUtils.utmToGeo(corners[0]);
		Position2D q3 = CRSUtils.utmToGeo(corners[2]);
		double[] bounds = new double[] { q3.y, q3.x, q1.y, q1.x };
		// South West North East
		
		// StreetEntry already gets data from OSMnx API
		StreetEntry se = Street.getStreetEntry(
				new UserBoundingBox(bounds),
				places != null && places.length() > 2 ? places : getDefaultPlaces(),
				networkType);
		/*if (se == null) throw new IOException(
				"Could not get street features: "
				+ "Failed to parse.");*/
		
		// BuildingsEntry and Landuse require ways
		Request reqBuildings = new Request();
		reqBuildings.setBoundingBox(bounds);
		reqBuildings.addElement(Type.way, Area.bbox, "building");
		reqBuildings.addElement(Type.way, Area.bbox, "abandoned:building");
		List<Way> buildsWays = (List<Way>) Request.handleResponse(
				Request.sendRequest(reqBuildings.buildQuery(90), 90),
				ResponseUsage.PARSE_WAYS);
		BuildingsEntry be = Building
				.getBuildingsEntry(tile, buildsWays);
		
		Request reqLanduse = new Request();
		reqLanduse.setBoundingBox(bounds);
		reqLanduse.addElement(Type.way, Area.bbox, "landuse");
		List<Way> landWays = (List<Way>) Request.handleResponse(
				Request.sendRequest(reqLanduse.buildQuery(90), 90),
				ResponseUsage.PARSE_WAYS);
		Map<Landuse.Type, LanduseEntry> le = Landuse
				.getLanduse(tile, landWays);
		
		return new FeatureRecord(se, be, le);
	}
	
	private static double varOf(double[] values) {
		if (values == null || values.length < 2)
			return Double.NaN;
		
		// s^2 = 1/(n-1) * ∑(x_i - mean)^2
		double sum = 0.0;
		for (double value: values) sum += value;
		double mean = sum / values.length;
		
		sum = 0.0;
		for (double value: values) {
			double diff = value - mean;
			sum += diff * diff;
		}
		return sum / (values.length - 1.0); 
	}
	
	private static double varOf(int[] values) {
		if (values == null || values.length < 2)
			return Double.NaN;
		double[] copy = new double[values.length];
		for (int i = 0; i < values.length; i++)
			copy[i] = (double) values[i];
		return varOf(copy);
	}
	
	private static double avgOf(double[] values) {
		if (values == null || values.length < 2)
			return Double.NaN;
		double sum = 0.0;
		for (double value: values) sum += value;
		return sum / values.length;
	}
	
	private static double avgOf(int[] values) {
		double[] copy = new double[values.length];
		for (int i = 0; i < values.length; i++)
			copy[i] = values[i];
		return avgOf(copy);
	}
	
	@SuppressWarnings("unchecked")
	public static Map<String, Stat<Object>> getStats(FeatureRecord features) {
		Map<String, Stat<Object>> stats = new HashMap<>();
		Stat<Object> stat = null;
		
		if (features.streetEntry() != null) {
			for (SStat sStat: SStat.values()) {
				stat = null;
				switch(sStat.statType) {
				case intType:
					if ((int) features.streetEntry().get(sStat) != -1)
						stat = new Stat<Object>(sStat,
								(int) features.streetEntry().get(sStat));
					break;
				case doubleType:
					if ((double) features
							.streetEntry().get(sStat) != Double.NaN)
						stat = new Stat<Object>(sStat,
								(double) features.streetEntry().get(sStat));
						stats.put(stat.getKey(), stat);
					break;
				case intMap:
					Object temp1 = features.streetEntry().get(sStat);
					if (temp1 != null && temp1 instanceof Map<?, ?>)
						stat = new Stat<Object>(sStat,
								(Map<Integer, Integer>) features
								.streetEntry().get(sStat));
					break;
				case doubleMap:
					Object temp2 = features.streetEntry().get(sStat); 
					if (temp2 != null && temp2 instanceof Map<?, ?>)
						stat = new Stat<Object>(sStat,
								(Map<Integer, Double>) features
								.streetEntry().get(sStat));
					break;
				default:
					break;
				}
				if (stat != null)
					stats.put(stat.getKey(), stat);
			}
		}
		
		for (BStat bStat: BStat.values()) {
			stat = null;
			switch(bStat.statType) {
			case intType:
				if ((int) features.buildingsEntry().get(bStat) != -1)
					stat = new Stat<Object>(bStat,
							(int) features
							.buildingsEntry().get(bStat));
				break;
			case doubleType:
				if ((double) features
						.buildingsEntry().get(bStat) != Double.NaN)
					stat = new Stat<Object>(bStat,
							(double) features
							.buildingsEntry().get(bStat));
				break;
			default:
				break;
			}
			if (stat != null)
				stats.put(stat.getKey(), stat);
		}
		
		for (Landuse.Type landuse: features.landuseEntries().keySet()) {
			for (LStat lStat: LStat.values()) {
				stat = null;
				switch(lStat.statType) {
				case doubleType:
					double value = (double) features
					.landuseEntries().get(landuse).get(lStat);
					if(value != Double.NaN)
						stat = new Stat<Object>(lStat, landuse, value);
				default:
					break;
				}
				if (stat != null)
					stats.put(stat.getKey(), stat);
			}
		}
			
		return stats;
	}
	
	private static void log(String s) {
		// System.out.println(s); // TODO: File output instead?
	}
	
	/**
	 * 
	 * @param minOverruleCount is min key count among subs
	 * to include key despite missing in main 
	 * @param minSubKeyCount is min key count among subs
	 * for stat to be consolidated
	 * @param stats as map of key as and key-value pair as value
	 * @param subEntries same as stats but in a list
	 * @return
	 */
	public static Map<String, Integer> getFilteredKeys(
			int minOverruleCount, int minSubKeyCount,
			Map<String, Stat<Object>> stats,
			List<Map<String, Stat<Object>>> subEntries) {
		Set<String> keys = stats.keySet();
		Set<String> subKeys = new HashSet<>();
		for (Map<String, Stat<Object>> subEntry: subEntries)
			subKeys.addAll(subEntry.keySet());
		
		log("  Main entry has  " + keys.size() + " keys");
		log("  Subentries have " + subKeys.size() + " keys");
		
		Set<String> missingInMain = new HashSet<>(subKeys);
		Set<String> missingInSubs = new HashSet<>(keys);
		missingInMain.removeAll(keys);
		missingInSubs.removeAll(subKeys);
		
		log("  Not in main     " + missingInMain);
		log("  Not in subs     " + missingInSubs);
		
		Map<String, Integer> subKeyCount = new HashMap<>();
		if (minSubKeyCount > 0 && minSubKeyCount <= subEntries.size()) {
			for (Map<String, Stat<Object>> subEntry: subEntries) {
				for (String currKey: subEntry.keySet()) {
					if (!subKeyCount.containsKey(currKey)) {
						subKeyCount.put(currKey, 1);
					} else {
						subKeyCount.put(currKey, subKeyCount.get(currKey)+1);
					}
				}
			}
		}
		
		Set<String> excludedFromMain = new HashSet<>(); // Too few in subs
		Set<String> excludedFromSubs = new HashSet<>(); // Too few in subs or not in main
		for (String currKey: keys)
			if (missingInSubs.contains(currKey)
					|| subKeyCount.get(currKey) < minSubKeyCount)
				excludedFromMain.add(currKey);
		for (String currKey: subKeys)
			if ((missingInMain.contains(currKey)
					&& subKeyCount.get(currKey) < minOverruleCount)
					|| subKeyCount.get(currKey) < minSubKeyCount)
				excludedFromSubs.add(currKey);
		
		log("  Excluded (main) " + excludedFromMain);
		log("  Excluded (subs) " + excludedFromSubs);
		
		// TODO: Analyze which entry has which -> display in table?
		
		keys.removeAll(excludedFromMain);
		missingInMain.removeAll(excludedFromSubs);
		
		// Keys to return
		for (String currKey: excludedFromSubs) // Remove counts of excluded
			if (subKeyCount.containsKey(currKey))
				subKeyCount.remove(currKey);
		if (minSubKeyCount < 1)
			for (String currKey: keys) // Add main keys with count 0
				if (!subKeyCount.containsKey(currKey))
					subKeyCount.put(currKey, 0);
		
		return subKeyCount;
	}
	
	/**
	 * 
	 * @param id of the entry
	 * @param minOverruleCount is min key count among subs
	 * to include key despite missing in main 
	 * @param minSubKeyCount is min key count among subs
	 * for stat to be consolidated
	 * @param stats as map of key as and key-value pair as value
	 * @param subEntries same as stats but in a list
	 * @return
	 * @throws Exception 
	 */
	public static ConsolidatedEntry consolidate(
			String id, int minOverruleCount, int minSubKeyCount,
			Map<String, Stat<Object>> stats,
			List<Map<String, Stat<Object>>> subEntries) throws Exception {
		int subCount = subEntries.size();
		
		log(String.format("Consolidating %s and %d subentries...",
				id, subCount));
		
		Map<String, Integer> keyMap = getFilteredKeys(
				minOverruleCount, minSubKeyCount,
				stats, subEntries);
		
		// Consolidation
		Stat<Object> stat = null;
		Map<String, Stat<Object>> c_stats = new HashMap<>();
		Map<String, VarRecord> c_var = new HashMap<>();
		int[] intValues; double doubleValues[];
		int added; double avg; double var; double varCo;
		boolean inMain;
		
		log("  Looping through keys...");
		
		keyloop:
		for (String currKey: keyMap.keySet()) { // May contain keys not in main entry
			inMain = stats.containsKey(currKey);

			// Find stat type
			stat = null;
			if (inMain) {
				stat = stats.get(currKey);
			} else {
				for (Map<String, Stat<Object>> subEntry: subEntries)
					if (subEntry.containsKey(currKey))
						stat = subEntry.get(currKey);
			}
			added = 0;
			if (stat == null) continue;
			
			switch(stat.getStatType()) {
			case intType:
				intValues = new int[(inMain ? 1 : 0) + keyMap.get(currKey)];
				if (inMain) { // Make stat of main entry first first if present
					intValues[0] = (int) stats.get(currKey).getValue();
					added++;
				}
				
				// Fill values
				for (Map<String, Stat<Object>> currSubEntry: subEntries) {
					if (added == intValues.length) break;
					if (!currSubEntry.containsKey(currKey)) continue;
					intValues[added] = (int) currSubEntry
							.get(currKey).getValue();
					added++;
				}
				
				if (added != intValues.length) throw new Exception(
						"Could not consolidate entry: "
						+ "Key count mismatch for stat " + currKey + ".");
				
				// Calculate
				// Note: intType is converted to doubleType
				avg = avgOf(intValues);
				var = varOf(intValues);
				c_stats.put(currKey, new Stat<Object>(currKey, avg,
						stat.getEntryType().toC(), StatType.doubleType));
				break;
			case doubleType:
				doubleValues = new double[(inMain ? 1 : 0) + keyMap.get(currKey)];
				if (inMain) {
					doubleValues[0] = (double) stats.get(currKey).getValue();
					added++;
				}
				
				// Fill values
				for (Map<String, Stat<Object>> currSubEntry: subEntries) {
					if (added == doubleValues.length) break;
					if (!currSubEntry.containsKey(currKey)) continue;
					doubleValues[added] = (double) currSubEntry
							.get(currKey).getValue();
					added++;
				}
				
				if (added != doubleValues.length) throw new Exception(
						"Could not consolidate entry: "
						+ "Key count mismatch for stat " + currKey + ".");
				
				// Calculate
				avg = avgOf(doubleValues);
				var = varOf(doubleValues);
				c_stats.put(currKey, new Stat<Object>(currKey, avg,
						stat.getEntryType().toC(), StatType.doubleType));
				break;
			default:
				log("    Skipping " + currKey + " (map)");
				continue keyloop;
			}
			
			varCo = Math.sqrt(var) / avg;
			VarRecord varRec = new VarRecord(added, avg, var, varCo);
			c_var.put(currKey, varRec);
			
			log("    Consolidated " + varRec.n() + ": " + currKey
					+ (!inMain ? " (not in main)" : ""));
			log("      avg          " + varRec.avg());
			log("      varCo        " + Math.round(varRec.varCo()*100.0) + "%");
		}
		
		return new ConsolidatedEntry(c_stats, c_var);
	}
	
	/** Creates an IndexEntry from solely the main tile.
	 * 
	 * @param tile
	 * @param places
	 * @param networkType
	 * @throws MismatchedDimensionException
	 * @throws TransformException
	 * @throws FactoryException
	 * @throws IOException
	 * @throws InterruptedException
	 * @throws ExecutionException
	 */
	public IndexEntry(Tile tile, String places,
			NetworkType networkType)
					throws MismatchedDimensionException,
					TransformException, FactoryException,
					IOException, InterruptedException,
					ExecutionException {
		FeatureRecord mainRec = getFeatures(tile,
				places, networkType);
		this.stats = getStats(mainRec);
		this.id = tile.id().replace("tile", "index_entry");
	}
	
	/** Creates an IndexEntry and consolidates the main
	 * entry with subentries.
	 * 
	 * @param tile
	 * @param subTiles
	 * @param places
	 * @param networkType
	 * @param minOverruleCount is min key count among subs
	 * to include key despite missing in main 
	 * @param minSubKeyCount is min key count among subs
	 * for stat to be consolidated
	 * @throws Exception
	 */
	public IndexEntry(Tile tile, FeatureRecord[] subRecs,
			String places, NetworkType networkType,
			int minOverruleCount, int minSubKeyCount)
					throws Exception {
		FeatureRecord mainRec = getFeatures(tile,
				places, networkType);
		
		Map<String, Stat<Object>> stats = getStats(mainRec);
		List<Map<String, Stat<Object>>> subStats = new ArrayList<>();
		for (FeatureRecord subRec: subRecs)
			subStats.add(getStats(subRec));
		
		// TODO: Save stats of subentries somewhere? Maybe in another file?
		this.id = tile.id().replace("tile", "index_entry");
		this.stats = stats;
		this.consolidated = consolidate(this.id,
				minOverruleCount, minSubKeyCount,
				stats, subStats);
	}
	
	/** Creates an IndexEntry and consolidates the main
	 * entry with subentries.
	 * 
	 * @param tile
	 * @param subTiles
	 * @param places
	 * @param networkType
	 * @throws Exception
	 */
	public IndexEntry(Tile tile, FeatureRecord[] subRecs,
			String places, NetworkType networkType) throws Exception {
		this(tile, subRecs, places, networkType,
				DEFAULT_MIN_OVERRULE_COUNT, DEFAULT_MIN_SUB_COUNT);
	}
	
	public IndexEntry(FeatureRecord featureRecord) {
		this.stats = getStats(featureRecord);
	}
}
