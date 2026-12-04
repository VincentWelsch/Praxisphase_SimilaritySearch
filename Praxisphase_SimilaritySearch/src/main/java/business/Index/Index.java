package business.Index;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import business.Features.BuildingsEntry.BStat;
import business.Features.Grid;
import business.Features.LanduseEntry.LStat;
import business.Features.Pair;
import business.Features.StatType;
import business.Features.StreetEntry.SStat;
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
			for (int j = 0; j < entries[i].length; j++)
				if (entries[i][j].equals(entry))
					return new int[] {i, j};
		return null;
	}
	
	public static Set<String> getKeys(IndexEntry[][] entries,
			boolean useConsolidated) {
		Set<String> keys = new HashSet<>();

		for (int i = 0; i < entries.length; i++)
			for (int j = 0; j < entries[i].length; j++)
				keys.addAll(useConsolidated ?
						entries[i][j].consolidated.stats().keySet() :
						entries[i][j].stats.keySet());
		
		return keys;
	}
	
	public static Set<Pair<String, StatType>> getTypedKeys(Set<String> keys) {
		Set<Pair<String, StatType>> typedKeys = new HashSet<>();
		System.out.println(keys.size()); // DEBUG
		for (String key: keys) {
			StatType statType = SStat.match(key).statType;
			if (statType == StatType.undefined)
				statType = BStat.match(key).statType;
			if (statType == StatType.undefined)
				statType = LStat.match(key).statType;
			if (statType != StatType.undefined) {
				typedKeys.add(new Pair<String, StatType>(key, statType));
			} else {
				System.out.println(key); // DEBUG
			}
		}
		System.out.println(typedKeys.size()); // DEBUG
		
		return typedKeys;
	}
	
	public Set<String> getKeys(boolean useConsolidated) {
		return getKeys(entries, useConsolidated);
	}
	
	public void toFile() throws IOException {
		IndexIO.indexToFile(this, null);
	}
	
	public static Index fromFile(String indexID) 
			throws ClassNotFoundException, IOException {
		return IndexIO.indexFromFile(indexID);
	}
	
	public Index(Grid grid, String places,
			NetworkType networkType, boolean overlap)
					throws Exception {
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
