package business.Features;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class StreetEntry extends FeatureEntry implements Serializable {
	private static final long serialVersionUID = 1L;
	/**
	 * Used in combination with Stat. Tells whether a Stat is of type
	 * int, double, Map&ltInteger, Integer&gt, or Map&ltInteger, Double&gt.
	 */
	public enum StatType { intType, doubleType, intMap, doubleMap, undefined; }
	
	/**
	 * Contains type and OSMnx field for relevant statistics concerning
	 * street networks.
	 */
	public enum SStat {
		circuityAvg(StatType.doubleType,
				"circuity_avg"),
		cleanIntersectionCount(StatType.intType,
				"clean_intersection_count"),
		cleanIntersectionDensityKm(StatType.doubleMap,
				"clean_intersection_density_km"),
		edgeDensityKm(StatType.doubleType,
				"edge_density_km"),
		edgeLengthAvg(StatType.doubleType,
				"edge_length_avg"),
		edgeLengthTotal(StatType.doubleType,
				"edge_length_total"),
		intersectionCount(StatType.intType,
				"intersection_count"),
		intersectionDensityKm(StatType.doubleType,
				"intersection_density_km"),
		kAvg(StatType.doubleType, // Graph's avg node degree
				"k_avg"),
		m(StatType.intType, // Edges
				"m"),
		n(StatType.intType, // Nodes
				"n"),
		nodeDensityKm(StatType.doubleType,
				"node_density_km"),
		selfLoopProportion(StatType.doubleType,
				"self_loop_proportion"),
		streetDensityKm(StatType.doubleType,
				"street_density_km"),
		streetLengthAvg(StatType.doubleType,
				"street_length_avg"),
		streetLengthTotal(StatType.doubleType,
				"street_length_total"),
		streetSegmentCount(StatType.intType,
				"street_segment_count"),
		streetsPerNodeAvg(StatType.doubleType,
				"streets_per_node_avg"),
		streetsPerNodeCounts(StatType.intMap,
				"streets_per_node_counts"),
		streetsPerNodeProportions(StatType.doubleMap,
				"streets_per_node_proportions"),
		orientationEntropy(StatType.doubleType,
				"orientation_entropy"),
		undefined(StatType.undefined,
				"undefined");
		
		public StatType statType;
		public String originKey;
		
		public static SStat match(String key) {
			for (SStat stat: values()) {
				if(stat.originKey.equals(key))
					return stat;
			}
			return SStat.undefined;
		}
		
		SStat(StatType statType, String originKey) {
			this.statType = statType;
			this.originKey = originKey;
		}
	}
	
	private double circuityAvg = Double.NaN;
	private int cleanIntersectionCount = -1;
	private double cleanIntersectionDensityKm = Double.NaN; // clean_intersection_count per sq km
	private double edgeDensityKm = Double.NaN; // edge_length_total per sq km
	private double edgeLengthAvg = Double.NaN; // edge_length_total / m
	private double edgeLengthTotal = Double.NaN;
	private int intersectionCount = -1;
	private double intersectionDensityKm = Double.NaN; // intersection_count per sq km
	private double kAvg = Double.NaN; // graph’s average node degree (in-degree and out-degree)
	private int m = -1; // count of edges in graph
	private int n = -1; // count of nodes in graph
	private double nodeDensityKm = Double.NaN; // n per sq km
	private double selfLoopProportion = Double.NaN; // see self_loop_proportion function documentation
	private double streetDensityKm = Double.NaN; // street_length_total per sq km
	private double streetLengthAvg = Double.NaN; // street_length_total / street_segment_count
	private double streetLengthTotal = Double.NaN;
	private int streetSegmentCount = -1;
	private double streetsPerNodeAvg = Double.NaN;
	private Map<Integer, Integer> streetsPerNodeCounts = null;
	private Map<Integer, Double> streetsPerNodeProportions = null;
	private double orientationEntropy = Double.NaN;
	
	// Getters
	/** Gets any stat from this entry based on the passed Stat.
	 * Note that the returned objects must be cast. Stat.statType
	 * provides a hint for the intended type.
	 * <br><br>
	 * Note: Check returned Object for -1 (int), NaN (double),
	 * or null (other).
	 * 
	 * @param stat
	 * @return Object or null for Stat.undefined
	 */
	public Object get(SStat stat) {
		switch(stat) {
		case circuityAvg:
			return getCircuityAvg();
		case cleanIntersectionCount:
			return getCleanIntersectionCount();
		case cleanIntersectionDensityKm:
			return getCleanIntersectionDensityKm();
		case edgeDensityKm:
			return getEdgeDensityKm();
		case edgeLengthAvg:
			return getEdgeLengthAvg();
		case edgeLengthTotal:
			return getEdgeLengthTotal();
		case intersectionCount:
			return getIntersectionCount();
		case intersectionDensityKm:
			return getIntersectionDensityKm();
		case kAvg:
			return getkAvg();
		case m:
			return getM();
		case n:
			return getN();
		case nodeDensityKm:
			return getNodeDensityKm();
		case selfLoopProportion:
			return getSelfLoopProportion();
		case streetDensityKm:
			return getStreetDensityKm();
		case streetLengthAvg:
			return getStreetLengthAvg();
		case streetLengthTotal:
			return getStreetLengthTotal();
		case streetSegmentCount:
			return getStreetSegmentCount();
		case streetsPerNodeAvg:
			return getStreetsPerNodeAvg();
		case streetsPerNodeCounts:
			return getStreetsPerNodeCounts();
		case streetsPerNodeProportions:
			return getStreetsPerNodeProportions();
		case orientationEntropy:
			return getOrientationEntropy();
		default:
			return null;
		}
	}
	public Map<SStat, Object> getAll() {
		Map<SStat, Object> fields = new HashMap<SStat, Object>();
		for (SStat stat: SStat.values())
			if (stat != SStat.undefined)
				fields.put(stat, get(stat));
		return fields;
	}
	public double getCircuityAvg() {
		return circuityAvg;
	}
	public int getCleanIntersectionCount() {
		return cleanIntersectionCount;
	}
	public double getCleanIntersectionDensityKm() {
		return cleanIntersectionDensityKm;
	}
	public double getEdgeDensityKm() {
		return edgeDensityKm;
	}
	public double getEdgeLengthAvg() {
		return edgeLengthAvg;
	}
	public double getEdgeLengthTotal() {
		return edgeLengthTotal;
	}
	public int getIntersectionCount() {
		return intersectionCount;
	}
	public double getIntersectionDensityKm() {
		return intersectionDensityKm;
	}
	public double getkAvg() {
		return kAvg;
	}
	public int getM() {
		return m;
	}
	public int getN() {
		return n;
	}
	public double getNodeDensityKm() {
		return nodeDensityKm;
	}
	public double getSelfLoopProportion() {
		return selfLoopProportion;
	}
	public double getStreetDensityKm() {
		return streetDensityKm;
	}
	public double getStreetLengthAvg() {
		return streetLengthAvg;
	}
	public double getStreetLengthTotal() {
		return streetLengthTotal;
	}
	public int getStreetSegmentCount() {
		return streetSegmentCount;
	}
	public double getStreetsPerNodeAvg() {
		return streetsPerNodeAvg;
	}
	public Map<Integer, Integer> getStreetsPerNodeCounts() {
		return streetsPerNodeCounts;
	}
	public Map<Integer, Double> getStreetsPerNodeProportions() {
		return new HashMap<Integer, Double>(streetsPerNodeProportions);
	}
	public double getOrientationEntropy() {
		return orientationEntropy;
	}
	
	// Setters
	/** Sets any stat from this entry based on the passed Stat.
	 * Note that the passed objects will be cast and may throw
	 * an exception. Stat.statType provides a hint for the
	 * intended type.
	 * 
	 * @param stat
	 * @param value
	 */
	public void set(SStat stat, Object value)
			throws ClassCastException {
		switch(stat) {
		case circuityAvg:
			setCircuityAvg((double) value);
			break;
		case cleanIntersectionCount:
			setCleanIntersectionCount((int) value);
			break;
		case cleanIntersectionDensityKm:
			setCleanIntersectionDensityKm((double) value);
			break;
		case edgeDensityKm:
			setEdgeDensityKm((double) value);
			break;
		case edgeLengthAvg:
			setEdgeLengthAvg((double) value);
			break;
		case edgeLengthTotal:
			setEdgeLengthTotal((double) value);
			break;
		case intersectionCount:
			setIntersectionCount((int) value);
			break;
		case intersectionDensityKm:
			setIntersectionDensityKm((double) value);
			break;
		case kAvg:
			setkAvg((double) value);
			break;
		case m:
			setM((int) value);
			break;
		case n:
			setN((int) value);
			break;
		case nodeDensityKm:
			setNodeDensityKm((double) value);
			break;
		case selfLoopProportion:
			setSelfLoopProportion((double) value);
			break;
		case streetDensityKm:
			setStreetDensityKm((double) value);
			break;
		case streetLengthAvg:
			setStreetLengthAvg((double) value);
			break;
		case streetLengthTotal:
			setStreetLengthTotal((double) value);
			break;
		case streetsPerNodeAvg:
			setStreetsPerNodeAvg((double) value);
			break;
		case streetsPerNodeCounts:
			setStreetsPerNodeCounts((Map<Integer, Integer>) value);
			break;
		case streetsPerNodeProportions:
			setStreetsPerNodeProportions((Map<Integer, Double>) value);
			break;
		case orientationEntropy:
			setOrientationEntropy((double) value);
			break;
		default:
			return;
		}
	}
	public void setCircuityAvg(double circuityAvg) {
		this.circuityAvg = circuityAvg;
	}
	public void setCleanIntersectionCount(int cleanIntersectionCount) {
		this.cleanIntersectionCount = cleanIntersectionCount;
	}
	public void setCleanIntersectionDensityKm(double cleanIntersectionDensityKm) {
		this.cleanIntersectionDensityKm = cleanIntersectionDensityKm;
	}
	public void setEdgeDensityKm(double edgeDensityKm) {
		this.edgeDensityKm = edgeDensityKm;
	}
	public void setEdgeLengthAvg(double edgeLengthAvg) {
		this.edgeLengthAvg = edgeLengthAvg;
	}
	public void setEdgeLengthTotal(double edgeLengthTotal) {
		this.edgeLengthTotal = edgeLengthTotal;
	}
	public void setIntersectionCount(int intersectionCount) {
		this.intersectionCount = intersectionCount;
	}
	public void setIntersectionDensityKm(double intersectionDensityKm) {
		this.intersectionDensityKm = intersectionDensityKm;
	}
	public void setkAvg(double kAvg) {
		this.kAvg = kAvg;
	}
	public void setM(int m) {
		this.m = m;
	}
	public void setN(int n) {
		this.n = n;
	}
	public void setNodeDensityKm(double nodeDensityKm) {
		this.nodeDensityKm = nodeDensityKm;
	}
	public void setSelfLoopProportion(double selfLoopProportion) {
		this.selfLoopProportion = selfLoopProportion;
	}
	public void setStreetDensityKm(double streetDensityKm) {
		this.streetDensityKm = streetDensityKm;
	}
	public void setStreetLengthAvg(double streetLengthAvg) {
		this.streetLengthAvg = streetLengthAvg;
	}
	public void setStreetLengthTotal(double streetLengthTotal) {
		this.streetLengthTotal = streetLengthTotal;
	}
	public void setStreetSegmentCount(int streetSegmentCount) {
		this.streetSegmentCount = streetSegmentCount;
	}
	public void setStreetsPerNodeAvg(double streetsPerNodeAvg) {
		this.streetsPerNodeAvg = streetsPerNodeAvg;
	}
	public void setStreetsPerNodeCounts(Map<Integer, Integer> streetsPerNodeCounts) {
		if (streetsPerNodeCounts.isEmpty()) return;
		this.streetsPerNodeCounts = streetsPerNodeCounts;
	}
	public void setStreetsPerNodeProportions(Map<Integer, Double> streetsPerNodeProportions) {
		if (streetsPerNodeProportions.isEmpty()) return;
		this.streetsPerNodeProportions = streetsPerNodeProportions;
	}
	public void setOrientationEntropy(double orientationEntropy) {
		this.orientationEntropy = orientationEntropy;
	}
	
	public StreetEntry() {
		super(EntryType.street);
	}
}
