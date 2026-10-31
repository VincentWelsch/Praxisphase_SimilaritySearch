package bt;

import business.BoundingBox;
import business.Grid;
import business.Overpass.OverpassRequest;

public class GridTest {
	private static void rasterizeTest() {
		try {
			BoundingBox bbox = OverpassRequest
					.queryAreaBBox(new String[] {"Solingen"}, 90);
			
			Grid grid = new Grid(1000, 1000, bbox);
			
			for (int i = 0; i < grid.tiles.length; i++)
				for (int j = 0; j < grid.tiles[0].length; j++)
					System.out.println(grid.tiles[i][j].toString());
			
			System.out.println("BBox:\t" + bbox.format());
			System.out.println("Rows:\t" + grid.tiles.length);
			System.out.println("Cols:\t" + grid.tiles[0].length);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		System.out.println("--- rasterizeTest() ---");
		rasterizeTest();
	}
}
