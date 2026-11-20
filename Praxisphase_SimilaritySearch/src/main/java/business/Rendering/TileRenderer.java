package business.Rendering;

import java.util.ArrayList;
import java.util.List;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Features.Tile;

public class TileRenderer {
	public static void downloadOSMTiles(Tile tile, int z)
			throws MismatchedDimensionException,
			TransformException, FactoryException {
		Position2D[] corners = tile.getCorners();
		List<TileID> tileIDs = new ArrayList<TileID>();
		
		for (int i = 0; i < corners.length; i++) {
			// Convert
			if (!tile.crs().equals(CRSUtils.defaultGeo.crs))
				corners[i] = CRSUtils.transform(tile.crs(),
						CRSUtils.defaultGeo.crs, corners[i]);
			
			// Get tile IDs
			TileID tileID = OSMTile.toTileID(z, corners[i].y, corners[i].x);
			if (tileIDs.isEmpty() || !tileIDs.contains(tileID)) {
				tileIDs.add(tileID);
			} else {
				tileIDs.add(null);
			}
		}
		
		for (TileID tileID: tileIDs) {
			if (tileID != null) {
				// TODO: Request PNG and save to download or return.
				// TODO: Resolve grid tile size to zoom level?
			}
		}
	}
}
