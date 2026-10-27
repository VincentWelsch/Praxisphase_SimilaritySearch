package business.Object;

public record Way(Type type, double[] bounds,
		Node[] nodes, Tag[] tags) {
	public enum Type { highway, building }
	
}
