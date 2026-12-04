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
	
	public enum BStat {
		count(StatType.intType, "count"),
		circ(StatType.doubleType, "circ"),
		area(StatType.doubleType, "area"),
		avgCirc(StatType.doubleType, "avg_circ"),
		avgArea(StatType.doubleType, "avg_area"),
		medCirc(StatType.doubleType, "med_circ"),
		medArea(StatType.doubleType, "med_area"),
		varCirc(StatType.doubleType, "var_circ"),
		varArea(StatType.doubleType, "var_area"),
		undefined(StatType.undefined, "undefined");
		
		public StatType statType;
		public String altKey;
		
		public static BStat match(String key) {
			for (BStat stat: BStat.values()) {
				if (stat.toString().equals(key)
						|| stat.altKey.equals(key))
					return stat;
			}
			return BStat.undefined;
		}
		
		BStat(StatType statType, String altKey) {
			this.statType = statType;
			this.altKey = altKey;
		}
	}
	
	private List<Build> builds = new ArrayList<Build>();
	private int count = 0;
	private double circ = Double.NaN;
	private double area = Double.NaN;
	private double avgCirc = Double.NaN;
	private double avgArea = Double.NaN;
	private double medCirc = Double.NaN;
	private double medArea = Double.NaN;
	private double varCirc = Double.NaN;
	private double varArea = Double.NaN;
	
	// Fields
	public int getCount() { return count; }
	public double getCirc() { return circ; }
	public double getArea() { return area; }
	public double getAvgCirc() { return avgCirc; }
	public double getAvgArea() { return avgArea; }
	public double getMedCirc() { return medCirc; }
	public double getMedArea() { return medArea; }
	public double getVarCirc() { return varCirc; }
	public double getVarArea() { return varArea; }
	
	public double get(BStat stat) {
		switch(stat) {
		case count:
			return count;
		case circ:
			return circ;
		case area:
			return area;
		case avgCirc:
			return avgCirc;
		case avgArea:
			return avgArea;
		case medCirc:
			return medCirc;
		case medArea:
			return medArea;
		case varCirc:
			return varCirc;
		case varArea:
			return varArea;
		default:
			return Double.NaN;
		}
	}
	
	public void set(BStat stat, double value) {
		switch(stat) {
		case count:
			count = (int) value; break;
		case circ:
			circ = value; break;
		case area:
			area = value; break;
		case avgCirc:
			avgCirc = value; break;
		case avgArea:
			avgArea = value; break;
		case medCirc:
			medCirc = value; break;
		case medArea:
			medArea = value; break;
		case varCirc:
			varCirc = value; break;
		case varArea:
			varArea = value; break;
		}
	}
	
	// Builds
	public void addBuild(Polygon poly, double area, double circ) {
		builds.add(new Build(poly, area, circ));
	}
	
	public void addBuild(Polygon buildPoly) {
		addBuild(buildPoly, buildPoly.getArea(), buildPoly.getLength());
	}
	
	public double getBuildArea(int i) {
		try { return builds.get(i).area(); }
		catch (Exception e) { return Double.NaN; }
	}
	
	public double getBuildCirc(int i) {
		try { return builds.get(i).circ(); }
		catch (Exception e) { return Double.NaN; }
	}
	
	public List<Build> getBuilds() {
		return new ArrayList<Build>(builds);
	}
	
	// Total
	private void calcCount() { this.count = builds.size(); }
	
	private void calcArea() {
		if (builds.isEmpty()) return;
		double sum = 0;
		for (Build build: builds) sum += build.area();
		this.area = sum;
	}
	
	private void calcCirc() {
		if (builds.isEmpty()) return;
		double sum = 0;
		for (Build build: builds) sum += build.circ();
		this.circ = sum;
	}
	
	// Average
	private void calcAvgArea() {
		if (builds.isEmpty()) return;
		this.avgArea = getArea() / getCount();
	}
	
	private void calcAvgCirc() {
		if (builds.isEmpty()) return;
		this.avgCirc = getCirc() / getCount();
	}
	
	// Median
	private void calcMedArea() {
		if (builds.isEmpty()) return;
		
		List<Build> builds = new ArrayList<Build>(this.builds);
		Collections.sort(builds, (build, other) ->
				Double.compare(build.area(), other.area()));
		
		int c = getCount();
		if (getCount() % 2 != 0) {
			this.medArea = builds.get(c/2).area();
			return;
		}
		this.medArea = (builds.get(c/2-1).area() + builds.get(c/2).area()) / 2.0;
	}
	
	private void calcMedCirc() {
		if (builds.isEmpty()) return;
		
		List<Build> builds = new ArrayList<Build>(this.builds);
		Collections.sort(builds, (build, other) ->
				Double.compare(build.circ(), other.circ()));
		
		int c = getCount();
		if (getCount() % 2 != 0) {
			this.medCirc = builds.get(c/2).circ();
			return;
		}
		this.medCirc = (builds.get(c/2-1).circ() + builds.get(c/2).circ()) / 2.0;
	}
	
	// Variance: 1/(n-1) * sum((x - avg)^2)
	private void calcVarArea() {
		if (builds.isEmpty()) return;
		double sqSum = 0; double avg = getAvgArea();
		for (int i = 0; i < builds.size(); i++)
			sqSum += Math.pow(builds.get(i).area() - avg, 2);
		this.varArea = sqSum / (builds.size()-1);
	}
	
	private void calcVarCirc() {
		if (builds.isEmpty()) return;
		double sqSum = 0; double avg = getAvgCirc();
		for (int i = 0; i < builds.size(); i++)
			sqSum += Math.pow(builds.get(i).circ() - avg, 2);
		this.varCirc = sqSum / (builds.size()-1);
	}
	
	// All stats
	public void calcAll() {
		calcCount();
		calcCirc();
		calcArea();
		calcAvgCirc();
		calcAvgArea();
		calcMedCirc();
		calcMedArea();
		calcVarCirc();
		calcVarArea();
	}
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
	public String format() { return format(", ", ";"); }
	
	public BuildingsEntry() {
		super(EntryType.building);
	}
	
	public BuildingsEntry(
			int count, double circ, double area,
			double avgCirc, double avgArea, double medCirc,
			double medArea, double varCirc, double varArea) {
		super(EntryType.building);
		this.count = count;
		this.circ = circ;
		this.area = area;
		this.avgCirc = avgCirc;
		this.avgArea = avgArea;
		this.medCirc = medCirc;
		this.medArea = medArea;
		this.varCirc = varCirc;
		this.varArea = varArea;
	}
}
