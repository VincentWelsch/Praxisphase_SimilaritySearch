package business.Index;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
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
import business.Features.Landuse;
import business.Features.LanduseEntry;
import business.Features.Street;
import business.Features.StreetEntry;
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
				places != null ? places : getDefaultPlaces(),
				networkType);
		/*if (se == null) throw new IOException(
				"Could not get street features: "
				+ "Failed to parse.");*/
		
		// BuildingsEntry and Landuse require ways
		Request reqBuildings = new Request();
		reqBuildings.setBoundingBox(bounds);
		List<Way> buildsWays = (List<Way>) Request.handleResponse(
				Request.sendRequest(reqBuildings.buildQuery(90), 90),
				ResponseUsage.parseWays);
		BuildingsEntry be = Building
				.getBuildingsEntry(tile, buildsWays);
		
		Request reqLanduse = new Request();
		reqLanduse.setBoundingBox(bounds);
		reqLanduse.addElement(Type.way, Area.bbox, "landuse");
		List<Way> landWays = (List<Way>) Request.handleResponse(
				Request.sendRequest(reqLanduse.buildQuery(90), 90),
				ResponseUsage.parseWays);
		Map<Landuse.Type, LanduseEntry> le = Landuse
				.getLanduse(tile, landWays);
		
		return new FeatureRecord(se, be, le);
	}
	
	private static StreetEntry consolidateStreetEntries(
			StreetEntry se0, // Main tile
			StreetEntry se1, StreetEntry se2, // Q1, Q2
			StreetEntry se3, StreetEntry se4) { // Q3, Q4
		// TODO
		return se0;
	}
	
	private static BuildingsEntry consolidateBuildingsEntries(
			BuildingsEntry be0, // Main tile
			BuildingsEntry be1, BuildingsEntry be2, // Q1, Q2
			BuildingsEntry be3, BuildingsEntry be4) { // Q3, Q4
		// TODO
		return be0;
	}
	
	private static Map<Landuse.Type, LanduseEntry> consolidateLanduseEntries(
			Map<Landuse.Type, LanduseEntry> le0, // Main tile
			Map<Landuse.Type, LanduseEntry> le1, // Q1
			Map<Landuse.Type, LanduseEntry> le2, // Q2
			Map<Landuse.Type, LanduseEntry> le3, // Q3
			Map<Landuse.Type, LanduseEntry> le4) { // Q4
		// TODO
		return le0;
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
		
		this.streetEntry = consolidateStreetEntries(
				tileRec.streetEntry(),
				tileQ1Rec.streetEntry(), tileQ2Rec.streetEntry(),
				tileQ3Rec.streetEntry(), tileQ4Rec.streetEntry());
		
		this.buildingsEntry = consolidateBuildingsEntries(
				tileRec.buildingsEntry(),
				tileQ1Rec.buildingsEntry(), tileQ2Rec.buildingsEntry(),
				tileQ3Rec.buildingsEntry(), tileQ4Rec.buildingsEntry());
		
		this.landuseEntries = consolidateLanduseEntries(
				tileRec.landuseEntries(),
				tileQ1Rec.landuseEntries(), tileQ2Rec.landuseEntries(),
				tileQ3Rec.landuseEntries(), tileQ4Rec.landuseEntries());
	}
}
