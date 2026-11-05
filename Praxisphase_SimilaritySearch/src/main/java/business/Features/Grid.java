package business.Features;

import java.util.Map;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Geo.BoundingBox;
import business.Geo.Way;

public class Grid {
	// Grid class
	public Tile[][] tiles;
	public Map<Tile, Way> tileMap;
	private double tileWidth;
	private double tileHeight;
	private Position2D boundsStart;
	private Position2D boundsEnd;
	private Position2D gridStart;
	private Position2D gridEnd;
	
	public double getTileWidth() { return tileWidth; }
	public double getTileHeight() { return tileHeight; }
	public Position2D getBoundsStart() { return boundsStart.clone(); }
	public Position2D getBoundsEnd() { return boundsEnd.clone(); }
	public Position2D getGridStart() { return gridStart.clone(); }
	public Position2D getGridEnd() { return gridEnd.clone(); }
	
	public boolean contains(Position2D pos) {
		return !(pos.x < gridStart.x || pos.x > gridEnd.x
				|| pos.y < gridStart.y || pos.y > gridEnd.y);
	}
	
	public Tile find(Position2D pos) {
		if (!contains(pos)) return null;
		int i = (int) ((pos.x - gridStart.x) / tileWidth);
		int j = (int) ((pos.y - gridStart.y) / tileHeight);
		return tiles[i][j];
	}
	
	// Using EPSG:25832 (ETRS89/UTM zone 32N)
	public Grid(double tileWidth, double tileHeight,
			CoordinateReferenceSystem crs,
			BoundingBox bounds) throws MismatchedDimensionException,
			TransformException, FactoryException {
		if (!bounds.isValid()) throw new IllegalArgumentException(
					"Failed to generate grid: Invalid bounding box");
		this.tileWidth = tileWidth;
		this.tileHeight = tileHeight;
		
		// Transform bounding box to EPSG:25832
		boundsStart = new Position2D(CRSUtils.defaultGeo.crs,
				bounds.getS(), bounds.getW());
		boundsStart = CRSUtils.geoToUtm(boundsStart);
		boundsEnd = new Position2D(CRSUtils.defaultGeo.crs,
				bounds.getN(), bounds.getE());
		boundsEnd = CRSUtils.geoToUtm(boundsEnd);
		
		// Get grid containing entire bounding box
		gridStart = new Position2D(CRSUtils.defaultUtm.crs);
		gridStart.x = Math.floor(boundsStart.x / tileWidth) * tileWidth;
		gridStart.y = Math.floor(boundsStart.y / tileHeight) * tileHeight;
		gridEnd = new Position2D(CRSUtils.defaultUtm.crs);
		gridEnd.x = Math.ceil(boundsEnd.x / tileWidth) * tileWidth;
		gridEnd.y = Math.ceil(boundsEnd.y / tileHeight) * tileHeight;
		
		// Generate tiles
		int xCount = (int) ((gridEnd.x - gridStart.x) / tileWidth);
		int yCount = (int) ((gridEnd.y - gridStart.y) / tileHeight);
		tiles = new Tile[xCount][yCount];
		
		for (int i = 0; i < xCount; i++) {
			double x0 = gridStart.x + i * tileWidth;
			double x1 = x0 + tileWidth;
			for (int j = 0; j < yCount; j++) {
				String id = "tile_" + i + "_" + j;
				double y0 = gridStart.y + j * tileHeight;
				double y1 = y0 + tileHeight;
				tiles[i][j] = new Tile(crs, id, x0, x1, y0, y1);
			}
		}
	}
}
