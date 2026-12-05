package business.Features;

import java.io.Serializable;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.TransformException;
import org.geotools.geometry.Position2D;

import business.CRS.CRSUtils;
import business.Geo.UserBoundingBox;

public class Grid implements Serializable {
	private static final long serialVersionUID = 1L;
	// Grid class
	public Tile[][] tiles;
	public Tile[][] subTiles;
	private double tileWidth;
	private double tileHeight;
	private Position2D boundsStart;
	private Position2D boundsEnd;
	private Position2D gridStart;
	private Position2D gridEnd;
	// CRS is intended to be UTM
	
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
	
	public int[] find(Position2D pos) throws MismatchedDimensionException,
	TransformException, FactoryException {
		if (pos == null) return null;
		if (!contains(pos)) return null;
		Position2D posCopy = pos;
		if (pos.getCoordinateReferenceSystem().equals(CRSUtils.defaultUtm.crs))
			posCopy = CRSUtils.transform(pos.getCoordinateReferenceSystem(),
					CRSUtils.defaultUtm.crs, pos);
		int i = (int) ((posCopy.x - gridStart.x) / tileWidth);
		int j = (int) ((posCopy.y - gridStart.y) / tileHeight);
		return new int[] {i, j};
	}
	
	public Tile findTile(Position2D pos) throws MismatchedDimensionException,
			TransformException, FactoryException {
		int[] ij = find(pos);
		return tiles[ij[0]][ij[1]];
	}
	
	// Using EPSG:25832 (ETRS89/UTM zone 32N)
	public Grid(double tileWidth, double tileHeight,
			CoordinateReferenceSystem crs,
			UserBoundingBox bounds) throws MismatchedDimensionException,
			TransformException, FactoryException {
		this.tileWidth = tileWidth;
		this.tileHeight = tileHeight;
		
		
		// Transform bounding box to UTM
		UserBoundingBox bbox = bounds;
		if (!bounds.getCoordinateReferenceSystem()
				.equals(CRSUtils.defaultUtm.crs))
			bbox = UserBoundingBox
					.fromSuper(bounds.toBounds(CRSUtils.defaultUtm.crs));
		
		boundsStart = (Position2D) bbox.getLowerCorner();
		boundsEnd = (Position2D) bbox.getUpperCorner();
		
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
		
		 // DEBUG
		System.out.println(bounds.getWidthInMeters());
		System.out.println(bounds.getHeightInMeters());
		System.out.println("xCount: " + xCount);
		System.out.println("yCount: " + yCount);
		System.out.println("gridStart: " + gridStart.toString());
		System.out.println("gridEnd: " + gridEnd.toString());
		
		tiles = new Tile[xCount][yCount];
		subTiles = new Tile[xCount+1][yCount+1];
		
		for (int i = 0; i < xCount; i++) {
			double x0 = gridStart.x + i * tileWidth;
			double x1 = x0 + tileWidth;
			for (int j = 0; j < yCount; j++) {
				double y0 = gridStart.y + j * tileHeight;
				double y1 = y0 + tileHeight;
				String id = "tile_" + (int) (x0)+ "_" + (int) (y0);
				tiles[i][j] = new Tile(crs, id, x0, x1, y0, y1);
				
				Tile[] overlap = tiles[i][j].getOverlap();
				// Keep bottom left sub (always) (Q3)
				subTiles[i][j] = overlap[2];
				// Keep top left sub if at very top (Q2)
				if (j == yCount-1) subTiles[i][j+1] = overlap[1];
				// Keep bottom right sub if at very right (Q4)
				if (i == xCount-1) subTiles[i+1][j] = overlap[3];
				// Keep top right sub if at very top-right (Q1)
				if (i == xCount-1 && j == yCount-1)
					subTiles[i+1][j+1] = overlap[0];
			}
		}
	}
}
