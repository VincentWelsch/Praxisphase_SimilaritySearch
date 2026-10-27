package test.business;

import java.io.IOException;

import business.BoundingBox;
import business.CoordUtils;
import business.Grid;
import business.Overpass.OverpassRequest;

public class GridTest {
	private static void rasterizeTest() {
		try {
			BoundingBox bbox = OverpassRequest
					.queryAreaBBox(new String[] {"Solingen"}, 90);
			Grid grid = new Grid();
			grid.rasterizeDeg(CoordUtils.metersToLat(1000),
					CoordUtils.metersToLon(1000, bbox.getCenter()[0]),
					bbox);
			
			for (int i = 0; i < grid.tiles.length; i++)
				for (int j = 0; j < grid.tiles[0].length; j++)
					System.out.println(grid.tiles[i][j].toString());
			
			System.out.println("BBox:\t" + bbox.format());
			System.out.println("Rows:\t" + grid.tiles.length);
			System.out.println("Cols:\t" + grid.tiles[0].length);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		System.out.println("--- rasterizeTest() ---");
		rasterizeTest();
	}
}
