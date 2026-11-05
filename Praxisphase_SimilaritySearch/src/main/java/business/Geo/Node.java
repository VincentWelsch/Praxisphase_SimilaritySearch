package business.Geo;

public record Node(
		int id,
		double lat,
		double lon) {
	public Node clone() {
		return new Node(id, lat, lon);
	}
}
