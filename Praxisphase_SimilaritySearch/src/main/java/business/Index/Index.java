package business.Index;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.operation.TransformException;

import business.Features.Grid;
import business.OSMnx.Request.NetworkType;

public class Index implements Serializable {
	private static final long serialVersionUID = 1L;
	
	// TODO: Make private?
	public String id;
	public Grid grid;
	public IndexEntry[][] entries;
	
	public static double closeness() {
		// TODO
		return Double.NaN;
	}
	
	public int[] find(IndexEntry entry) {
		for (int i = 0; i < entries.length; i++)
			for (int j = 0; j < entries[i].length; j++) {
				if (entries[i][j].equals(entry))
					return new int[] {i, j};
			}
		return null;
	}
	
	public void toFile() throws IOException {
		IndexIO.indexToFile(this);
	}
	
	public static Index fromFile(String indexID) 
			throws ClassNotFoundException, IOException {
		return IndexIO.indexFromFile(indexID);
	}
	
	public Index(Grid grid, String places,
			NetworkType networkType, boolean overlap)
					throws MismatchedDimensionException,
					TransformException, FactoryException,
					IOException, InterruptedException,
					ExecutionException {
		this.id = String.format("index_%d_%d",
				(int) grid.getTileWidth(),
				(int) grid.getTileHeight());
		this.grid = grid;
		int xCount = grid.tiles.length;
		int yCount = grid.tiles[0].length;
		this.entries = new IndexEntry[xCount][yCount];
		
		for (int i = 0; i < xCount; i++) {
			for (int j = 0; j < yCount; j++) {
				if (overlap) {
					this.entries[i][j] = new IndexEntry(
							grid.tiles[i][j],
							grid.tiles[i][j].getOverlap(),
							places, networkType);
				} else {
					this.entries[i][j] = new IndexEntry(
							grid.tiles[i][j],
							places, networkType);
				}
			}
		}
	}
}
