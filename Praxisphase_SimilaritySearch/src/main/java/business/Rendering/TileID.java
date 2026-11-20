package business.Rendering;

public record TileID(int z, int x, int y) {
	public String format() {
		return String.format("%d/%d/%d", z, x, y);
	}
}
