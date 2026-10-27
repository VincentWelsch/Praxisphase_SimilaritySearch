package business.Overpass;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import business.CoordUtils;
import business.Object.Point;

public class OverpassParser {
	private static final ObjectMapper MAPPER = new ObjectMapper();
	
	// TODO: Add other elements (ways, relations, ...)
	public record ParsedPoints(List<Point> points) {}
	
	public static ParsedPoints parsePoints(String json) throws IOException {
		JsonNode root = MAPPER.readTree(json);
		JsonNode elements = root.path("elements");
		
		List<Point> points = new ArrayList<Point>();
		for (JsonNode element: elements) {
			JsonNode geometry = element.path("geometry");
			if (!geometry.isArray()) continue;
			for (JsonNode point: geometry) {
				JsonNode latNode = point.get("lat");
				JsonNode lonNode = point.get("lon");
				if (latNode == null || !latNode.isNumber()
						|| lonNode == null || !lonNode.isNumber())
					continue;
				double lat = latNode.asDouble();
				double lon = lonNode.asDouble();
				if (!CoordUtils.isValid(lat, lon)) continue;
				points.add(new Point(lat, lon));
			}
		}
		return new ParsedPoints(List.copyOf(points));
	}
	
	private OverpassParser() {}
}
