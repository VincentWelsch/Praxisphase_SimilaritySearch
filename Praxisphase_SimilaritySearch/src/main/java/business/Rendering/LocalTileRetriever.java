package business.Rendering;

import java.util.concurrent.CompletableFuture;

import com.gluonhq.maps.tile.TileRetriever;

import javafx.scene.image.Image;

public class LocalTileRetriever implements TileRetriever {
	private static final String HOST = "http://localhost:12346/styles/basic-preview/"; 
	
	@Override
	public CompletableFuture<Image> loadTile(int zoom, long i, long j) {
		String imageSource = String.format("%s%d/%d/%d.png",
				HOST, zoom, i, j);
		return CompletableFuture
				.completedFuture(new Image(imageSource, true));
	}
}
