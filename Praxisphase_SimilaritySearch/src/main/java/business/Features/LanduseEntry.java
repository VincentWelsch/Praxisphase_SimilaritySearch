package business.Features;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.locationtech.jts.geom.Polygon;

import business.Features.BuildingsEntry.Build;

public class LanduseEntry extends FeatureEntry implements Serializable{
	private static final long serialVersionUID = 1L;
	
	public enum LStat {
		area(StatType.doubleType, "area"),
		areaShare(StatType.doubleType, "area_share"),
		undefined(StatType.undefined, "undefined");
		
		public StatType statType;
		public String altKey;
		
		public static LStat match(String key) {
			for (LStat stat: LStat.values()) {
				String temp = "_%s$";
				Pattern regex = Pattern.compile(String
						.format(temp, stat.toString()));
				Matcher matcher = regex.matcher(key);
				if (matcher.find()) return stat;
			}
			return LStat.undefined;
		}
		
		LStat(StatType statType, String altKey) {
			this.statType = statType;
			this.altKey = altKey;
		}
	}
	
	private Landuse.Type type = Landuse.Type.undefined;
	private List<Polygon> polygons = new ArrayList<Polygon>();
	private double area = Double.NaN;
	private double areaShare = Double.NaN;
	
	public Landuse.Type getType() { return type; }
	public double getArea() { return area; }
	public double getAreaShare() { return areaShare; }
	
	public Object get(LStat lStat) {
		switch(lStat) {
		case area:
			return this.area;
		case areaShare:
			return this.areaShare;
		default:
			return Double.NaN;
		}
	}
	
	public void setType(Landuse.Type type) { this.type = type; }
	
	public void setArea(double area) {
		if (!Double.isFinite(area) || area < 0)
			throw new IllegalArgumentException(
					"Could not set area of landuse entry: Invalid area.");
		this.area = area;
	}
	
	public void setAreaShare(double share) {
		if (!Double.isFinite(share)) throw new IllegalArgumentException(
				"Could not set area share of landuse entry: Number not finite.");
		if (share < 0.0 || share > 1.0) throw new IllegalArgumentException(
				"Could not set area share of landuse entry: Invalid range.");
		this.areaShare = share;
	}
	
	public void addArea(double area) {
		if (!Double.isFinite(area) || area < 0)
			throw new IllegalArgumentException(
					"Could not add area of landuse entry: Invalid area.");
		if (!Double.isFinite(this.area)) {
			setArea(area);
		} else {
			setArea(this.area + area);
		}
	}
	
	// Checking buildings
	public void addPolygon(Polygon polygon) { polygons.add(polygon); }
	
	public boolean containsBuilding(Polygon buildPoly)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		for (Polygon landusePoly: polygons)
			if (Building.containsMajority(landusePoly, buildPoly))
				return true;
		return false;
	}
	
	public BuildingsEntry getContainedBuildings(BuildingsEntry entry)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		List<Build> builds = entry.getBuilds();
		BuildingsEntry newEntry = new BuildingsEntry();
		
		for (Build build: builds)
			if (containsBuilding(build.poly()))
				newEntry.addBuild(build.poly());
		
		return newEntry;
	}
	
	/** Gets buildings of entry that are inside the LanduseEntry
	 * and calculates the building coverage.
	 * 
	 * @param entry
	 * @return
	 * @throws MismatchedDimensionException
	 * @throws TransformException
	 * @throws FactoryException
	 */
	public double getBuildingCoverage(BuildingsEntry entry)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		if (!Double.isFinite(area) || area < 0)
			throw new IllegalArgumentException(
					"Could not calculate building coverage: Invalid area.");
		return getContainedBuildings(entry).getArea() / area;
	}
	
	// Constructors
	public LanduseEntry(String type, double area, double areaShare) {
		super(EntryType.landuse);
		this.type = Landuse.Type.fromString(type);
		setArea(area); setAreaShare(areaShare);
	}
	
	public LanduseEntry(Landuse.Type type) {
		super(EntryType.landuse);
		this.type = type;
	}
}
