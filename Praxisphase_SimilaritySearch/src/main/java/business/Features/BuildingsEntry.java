package business.Features;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Polygon;

public class BuildingsEntry extends FeatureEntry implements Serializable{
	private static final long serialVersionUID = 1L;
	public final String FORMAT_HEAD = "";
	
	// Note: poly was added retrospectively to get buildings per landuse
	// area and circ are saved redundantly for faster sorting
	public record Build(Polygon poly, double area, double circ)
		implements Serializable {}
	private List<Build> builds = new ArrayList<Build>();
	
	public void addBuild(Polygon poly, double area, double circ) {
		builds.add(new Build(poly, area, circ));
	}
	
	public void addBuild(Polygon buildPoly) {
		addBuild(buildPoly, buildPoly.getArea(), buildPoly.getLength());
	}
	
	// Fields
	public double getArea(int i) { return builds.get(i).area(); }
	public double getCirc(int i) { return builds.get(i).circ(); }
	
	public List<Build> getBuilds() {
		return new ArrayList<Build>(builds);
	}
	
	// Total
	public int getCount() { return builds.size(); }
	
	public double getArea() {
		if (builds.isEmpty()) return Double.NaN;
		double sum = 0;
		for (Build build: builds) sum += build.area();
		return sum;
	}
	
	public double getCirc() {
		if (builds.isEmpty()) return Double.NaN;
		double sum = 0;
		for (Build build: builds) sum += build.circ();
		return sum;
	}
	
	// Average
	public double getAvgArea() {
		if (builds.isEmpty()) return Double.NaN;
		return getArea() / getCount();
	}
	
	public double getAvgCirc() {
		if (builds.isEmpty()) return Double.NaN;
		return getCirc() / getCount();
	}
	
	// Median
	public double getMedArea() {
		if (builds.isEmpty()) return Double.NaN;
		
		List<Build> builds = new ArrayList<Build>(this.builds);
		Collections.sort(builds, (build, other) ->
				Double.compare(build.area(), other.area()));
		
		int c = getCount();
		if (getCount() % 2 != 0)
			return builds.get(c/2).area();
		return (builds.get(c/2-1).area() + builds.get(c/2).area()) / 2.0;
	}
	
	public double getMedCirc() {
		if (builds.isEmpty()) return Double.NaN;
		
		List<Build> builds = new ArrayList<Build>(this.builds);
		Collections.sort(builds, (build, other) ->
				Double.compare(build.circ(), other.circ()));
		
		int c = getCount();
		if (getCount() % 2 != 0)
			return builds.get(c/2).circ();
		return (builds.get(c/2-1).circ() + builds.get(c/2).circ()) / 2.0;
	}
	
	// Variance: 1/(n-1) * sum((x - avg)^2)
	public double getVarArea() {
		if (builds.isEmpty()) return Double.NaN;
		double sqSum = 0; double avg = getAvgArea();
		for (int i = 0; i < builds.size(); i++)
			sqSum += Math.pow(builds.get(i).area() - avg, 2);
		return sqSum / (builds.size()-1);
	}
	
	public double getVarCirc() {
		if (builds.isEmpty()) return Double.NaN;
		double sqSum = 0; double avg = getAvgCirc();
		for (int i = 0; i < builds.size(); i++)
			sqSum += Math.pow(builds.get(i).circ() - avg, 2);
		return sqSum / (builds.size()-1);
	}
	
	// All stats
	private final String[] statsKeys = new String[] {"total", "avg", "med", "var"};
	
	/**
	 * @param sep
	 * @param end
	 * @return area stats, then circ stats
	 */
	public String formatKeys(String sep, String end) {
		String line = "";
		for (String key: statsKeys) line += key + sep;
		for (String key: statsKeys) line += key + sep;
		line = line.substring(0, line.length() - sep.length());
		return line + end;
	}
	
	public Map<String, Double> getAreaStats() {
		Map<String, Double> stats = new HashMap<String, Double>();
		stats.put(statsKeys[0], getArea());
		stats.put(statsKeys[1], getAvgArea());
		stats.put(statsKeys[2], getMedArea());
		stats.put(statsKeys[3], getVarArea());
		return stats;
	}
	
	public Map<String, Double> getCircStats() {
		Map<String, Double> stats = new HashMap<String, Double>();
		stats.put(statsKeys[0], getCirc());
		stats.put(statsKeys[1], getAvgCirc());
		stats.put(statsKeys[2], getMedCirc());
		stats.put(statsKeys[3], getVarCirc());
		return stats;
	}
	
	/**
	 * @param sep
	 * @param end
	 * @return area stats, then circ stats
	 */
	public String format(String sep, String end) {
		if (builds.isEmpty()) throw new IllegalArgumentException(
				"Could not format BuildingsEntry: No buildings added.");
		Map<String, Double> areaStats = getAreaStats();
		Map<String, Double> circStats = getCircStats();
		String line = "";
		for (String key: statsKeys) line += areaStats.get(key) + sep;
		for (String key: statsKeys) line += circStats.get(key) + sep;
		line = line.substring(0, line.length() - sep.length());
		return line + end;
	}
	
	/** Formats values using ", " as sep and ";" as end.
	 * Note that the returned String does not include a
	 * line break.
	 * 
	 * @return String
	 */
	public String fomrat() { return format(", ", ";"); }
	
	public BuildingsEntry() {
		super(EntryType.building);
	}
}
