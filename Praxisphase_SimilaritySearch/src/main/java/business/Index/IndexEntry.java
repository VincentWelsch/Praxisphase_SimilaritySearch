package business.Index;

import java.io.IOException;
import java.io.Serializable;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

	/** Used to bundle different entry types together. */
	private record FeatureRecord(
			StreetEntry streetEntry,
			BuildingsEntry buildingsEntry,
			Map<Landuse.Type, LanduseEntry> landuseEntries) {}
	
	private record ConsolidatedEntry(
			FeatureEntry entry, Map<String, Double> variances) {}
	
	public String id;
	public StreetEntry streetEntry;
	public BuildingsEntry buildingsEntry;
	public Map<Landuse.Type, LanduseEntry> landuseEntries;
	
	public static String getDefaultPlaces() {
		String places = "{"
				+ "\"state\": \"North Rhine-Westphalia\", "
				+ "\"country\": \"Germany\""
				+ "}";
		return places;
	}
	
	@SuppressWarnings("unchecked")
	private FeatureRecord getFeatures(Tile tile,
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
	
	private static double varOf(List<Double> values) {
		if (values == null || values.isEmpty())
			return Double.NaN;
		
		// s^2 = 1/(n-1) * ∑(x_i - mean)^2
		double sum = 0.0;
		for (double value: values) sum += value;
		double mean = sum / values.size();
		
		sum = 0.0;
		for (double value: values)
			sum += Math.pow(value - mean, 2);
		return 1 / (values.size() - 1) * sum; 
	}
	
	private static double avgOf(double[] values) {
		if (values == null || values.length == 0)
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
	
	private static ConsolidatedEntry consolidateStreetEntries(
			String id, StreetEntry se0, // Main tile
			StreetEntry se1, StreetEntry se2, // Q1, Q2
			StreetEntry se3, StreetEntry se4) { // Q3, Q4
		Map<String, Double> variances = new HashMap<String, Double>();
		StreetEntry seCon = new StreetEntry();
		double temp;
		
		statloop:
		for (SStat stat: SStat.values()) {
			switch(stat.statType) {
			case intType:
				int[] intValues = new int[] {
						se0 == null || (int) se0.get(stat) == -1 ? 0 : (int) se0.get(stat),
						se1 == null || (int) se0.get(stat) == -1 ? 0 : (int) se1.get(stat),
						se2 == null || (int) se0.get(stat) == -1 ? 0 : (int) se2.get(stat),
						se3 == null || (int) se0.get(stat) == -1 ? 0 : (int) se3.get(stat),
						se4 == null || (int) se0.get(stat) == -1 ? 0 : (int) se4.get(stat)};
				/*for (int value: intValues)
					if (value == -1) continue statloop;*/
				seCon.set(stat, (int) Math.round(avgOf(intValues)));
				
				// Between all
				variances.put(id + "_" + stat.toString() + "_all",
						varOf(List.of((double) intValues[0],
								(double) intValues[1], (double) intValues[2],
								(double) intValues[3], (double) intValues[4])));
				// Between main and consolidated entry (which includes main)
				variances.put(id + "_" + stat.toString() + "_consolidated",
						varOf(List.of((double) intValues[0],
								(double)(int) seCon.get(stat))));
				// Between main and aggregated subtiles (which exclude main)
				temp = ((double)(int) seCon.get(stat) * 5 - intValues[0]) / 4; 
				variances.put(id + "_" + stat.toString() + "_subtiles",
						varOf(List.of((double) intValues[0], temp)));
				break;
			case doubleMap:
				continue statloop;
			case doubleType:
				double[] doubleValues = new double[] {
						se0 == null || (double) se0.get(stat) == Double.NaN ?
								0.0 : (double) se0.get(stat),
						se1 == null || (double) se1.get(stat) == Double.NaN ?
								0.0 : (double) se1.get(stat),
						se2 == null || (double) se2.get(stat) == Double.NaN ?
								0.0 : (double) se2.get(stat),
						se3 == null || (double) se3.get(stat) == Double.NaN ?
								0.0 : (double) se3.get(stat),
						se4 == null || (double) se4.get(stat) == Double.NaN ?
								0.0 : (double) se4.get(stat)};
				for (double value: doubleValues)
					if (!Double.isFinite(value)) continue statloop;
				seCon.set(stat, avgOf(doubleValues));
				
				// Between all
				variances.put(id + "_" + stat.toString() + "_all",
						varOf(List.of(doubleValues[0],
								doubleValues[1], doubleValues[2],
								doubleValues[3], doubleValues[4])));
				// Between main and consolidated entry (which includes main)
				variances.put(id + "_" + stat.toString() + "_consolidated",
						varOf(List.of(doubleValues[0],
								(double) seCon.get(stat))));
				// Between main and aggregated subtiles (which exclude main)
				temp = ((double) seCon.get(stat) * 5 - doubleValues[0]) / 4; 
				variances.put(id + "_" + stat.toString() + "_subtiles",
						varOf(List.of(doubleValues[0], temp)));
				break;
			case intMap:
				continue statloop;
			default:
				continue statloop;
			}
		}
		
		return new ConsolidatedEntry(seCon, variances);
	}
	
	private static ConsolidatedEntry consolidateBuildingsEntries(
			String id, BuildingsEntry be0, // Main tile
			BuildingsEntry be1, BuildingsEntry be2, // Q1, Q2
			BuildingsEntry be3, BuildingsEntry be4) { // Q3, Q4
		BuildingsEntry beCon = new BuildingsEntry();
		Map<String, Double> variances = new HashMap<String, Double>();
		
		// Count
		double conCount = avgOf(new int[] {
				be0.getCount(),
				be1.getCount(), be2.getCount(),
				be3.getCount(), be4.getCount()});
		beCon.set(BStat.count, conCount);
		variances.put(id + "_count_all",
				varOf(List.of((double) be0.getCount(),
				(double) be1.getCount(), (double) be2.getCount(),
				(double) be3.getCount(), (double) be4.getCount())));
		variances.put(id + "_count_consolidated",
				varOf(List.of((double) be0.getCount(), conCount)));
		variances.put(id + "_count_subtiles",
				varOf(List.of((double) be0.getCount(),
						(conCount * 5 - be0.getCount()) / 4)));
		
		// Remaining
		for (BStat stat: BStat.values()) {
			if (stat == BStat.count) continue;
			double conValue = avgOf(new double[] {
					be0.get(stat),
					be1.get(stat), be2.get(stat),
					be3.get(stat), be4.get(stat)});
			beCon.set(stat, conValue);
			variances.put(id + "_" + stat.toString() + "_all",
					varOf(List.of(be0.get(stat),
							be1.get(stat), be2.get(stat),
							be3.get(stat), be4.get(stat))));
			variances.put(id + "_" + stat.toString() + "_consolidated",
					varOf(List.of(be0.get(stat), conValue)));
			variances.put(id + "_" + stat.toString() + "_subtiles",
					varOf(List.of(be0.get(stat),
							(conValue * 5 - be0.get(stat)) / 4)));
		}
		
		return new ConsolidatedEntry(beCon, variances);
	}
	
	private static Map<Landuse.Type, ConsolidatedEntry> consolidateLanduseEntries(
			String id,
			Map<Landuse.Type, LanduseEntry> le0, // Main tile
			Map<Landuse.Type, LanduseEntry> le1, // Q1
			Map<Landuse.Type, LanduseEntry> le2, // Q2
			Map<Landuse.Type, LanduseEntry> le3, // Q3
			Map<Landuse.Type, LanduseEntry> le4) { // Q4
		Map<Landuse.Type, LanduseEntry> leCon =
				new HashMap<Landuse.Type, LanduseEntry>();
		Map<Landuse.Type, ConsolidatedEntry> wrapper = new HashMap<>();
		Map<String, Double> variances = new HashMap<>();
		
		for (Landuse.Type landuse: Landuse.Type.values()) {
			variances.clear();
			// Area
			double[] areas = new double[] { // Handle missing landuse in entry
					le0.containsKey(landuse) ?
							le0.get(landuse).getArea() : Double.NaN,
					le1.containsKey(landuse) ?
							le1.get(landuse).getArea() : Double.NaN,
					le2.containsKey(landuse) ?
							le2.get(landuse).getArea() : Double.NaN,
					le3.containsKey(landuse) ?
							le3.get(landuse).getArea() : Double.NaN,
					le4.containsKey(landuse) ?
							le4.get(landuse).getArea() : Double.NaN};
			for (int i = 0; i < areas.length; i++) // Handle NaN
				if (!Double.isFinite(areas[i]))
					areas[i] = 0.0;
			
			double conArea = avgOf(areas);
			if (!leCon.containsKey(landuse))
				leCon.put(landuse, new LanduseEntry(landuse));
			leCon.get(landuse).setArea(conArea);
			
			if (!Double.isFinite(conArea) || !le0.containsKey(landuse)) continue;
			variances.put(id + landuse + "_area_all",
					varOf(List.of(areas[0],
							areas[1], areas[2], areas[3], areas[4])));
			variances.put(id + landuse + "_area_consolidated",
					varOf(List.of(areas[0],
							conArea)));
			variances.put(id + landuse + "_area_subtiles",
					varOf(List.of(areas[0],
							(conArea * 5 - areas[0]) / 4)));
			
			// Area share
			double[] areaShares = new double[] { // Handle missing landuse in entry
					le0.containsKey(landuse) ?
							le0.get(landuse).getAreaShare() : Double.NaN,
					le1.containsKey(landuse) ?
							le1.get(landuse).getAreaShare() : Double.NaN,
					le2.containsKey(landuse) ?
							le2.get(landuse).getAreaShare() : Double.NaN,
					le3.containsKey(landuse) ?
							le3.get(landuse).getAreaShare() : Double.NaN,
					le4.containsKey(landuse) ?
							le4.get(landuse).getAreaShare() : Double.NaN};
			for (int i = 0; i < areaShares.length; i++) // Handle NaN
				if (!Double.isFinite(areaShares[i]))
					areaShares[i] = 0.0;
			
			double conAreaShare = avgOf(areaShares);
			if (leCon.containsKey(landuse))
				leCon.put(landuse, new LanduseEntry(landuse));
			leCon.get(landuse).setAreaShare(conAreaShare);
			
			variances.put(id + landuse + "_areaShare_all",
					varOf(List.of(areaShares[0],
							areaShares[1], areaShares[2],
							areaShares[3], areaShares[4])));
			variances.put(id + landuse + "_areaShare_consolidated",
					varOf(List.of(areaShares[0],
							conAreaShare)));
			variances.put(id + landuse + "_areaShare_subtiles",
					varOf(List.of(areaShares[0],
							(conAreaShare * 5 - areaShares[0]) / 4)));
			
			// Put singular LanduseEntry
			wrapper.put(landuse, new ConsolidatedEntry(leCon.get(landuse), variances));
		}
			
		return wrapper;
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
		FeatureRecord tileRec = getFeatures(tile,
				places, networkType);
		this.id = tile.id().replace("tile", "index_entry");
		this.streetEntry = tileRec.streetEntry();
		this.buildingsEntry = tileRec.buildingsEntry();
		this.landuseEntries = tileRec.landuseEntries();
	}
	
	/** Creates an IndexEntry. Consolidates features
	 * from the main tile and its sub-tiles.
	 * 
	 * @param tile
	 * @param subTiles
	 * @param places
	 * @param networkType
	 * @throws MismatchedDimensionException
	 * @throws TransformException
	 * @throws FactoryException
	 * @throws IOException
	 * @throws InterruptedException
	 * @throws ExecutionException
	 */
	public IndexEntry(Tile tile, Tile[] subTiles,
			String places, NetworkType networkType)
					throws MismatchedDimensionException,
					TransformException, FactoryException,
					IOException, InterruptedException,
					ExecutionException {
		FeatureRecord tileRec = getFeatures(tile,
				places, networkType);
		FeatureRecord tileQ1Rec = getFeatures(subTiles[0],
				places, networkType);
		FeatureRecord tileQ2Rec = getFeatures(subTiles[1],
				places, networkType);
		FeatureRecord tileQ3Rec = getFeatures(subTiles[2],
				places, networkType);
		FeatureRecord tileQ4Rec = getFeatures(subTiles[3],
				places, networkType);
		
		this.id = tile.id().replace("tile", "index_entry");
		ConsolidatedEntry seCon = consolidateStreetEntries(
				this.id, tileRec.streetEntry(),
				tileQ1Rec.streetEntry(), tileQ2Rec.streetEntry(),
				tileQ3Rec.streetEntry(), tileQ4Rec.streetEntry());
		ConsolidatedEntry beCon = consolidateBuildingsEntries(
				this.id, tileRec.buildingsEntry(),
				tileQ1Rec.buildingsEntry(), tileQ2Rec.buildingsEntry(),
				tileQ3Rec.buildingsEntry(), tileQ4Rec.buildingsEntry());
		Map<Landuse.Type, ConsolidatedEntry> leCon = consolidateLanduseEntries(
				this.id, tileRec.landuseEntries(),
				tileQ1Rec.landuseEntries(), tileQ2Rec.landuseEntries(),
				tileQ3Rec.landuseEntries(), tileQ4Rec.landuseEntries());
		
		Map<Landuse.Type, LanduseEntry> landuseEntries = new HashMap<>();
		for (Landuse.Type landuse: leCon.keySet())
			landuseEntries.put(landuse, (LanduseEntry) leCon.get(landuse).entry());
		this.landuseEntries = landuseEntries;
		this.streetEntry = (StreetEntry) seCon.entry();
		this.buildingsEntry = (BuildingsEntry) beCon.entry();
		for (String s: seCon.variances().keySet()) System.out.println(s + " " + Math.sqrt(seCon.variances().get(s))); // DEBUG
	}
}
