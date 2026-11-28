package business.Overpass;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.geotools.geometry.Position2D;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import business.CRS.CRSUtils;
import business.Geo.UserBoundingBox;
import business.Geo.CoordUtils;
import business.Geo.Node;
import business.Geo.Point;
import business.Geo.Tag;
import business.Geo.Way;

public class Parser {
	private static final ObjectMapper MAPPER = new ObjectMapper();
	
	// TODO: Add other elements (ways, relations, ...)
	public record ParsedPoints(List<Point> points) {}
	
	public static ParsedPoints parsePoints(String json)
			throws IOException {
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
	
	public static UserBoundingBox parseBounds(String json)
			throws IOException {
		JsonNode root = MAPPER.readTree(json);
		JsonNode elements = root.path("elements");
		UserBoundingBox relBounds = null;
		
		for (JsonNode element: elements) {
			JsonNode type = element.path("type");
			if (!type.asText().contentEquals("relation")) continue;
			
			// Bounds
			JsonNode bounds = element.path("bounds");
			relBounds = new UserBoundingBox(new double[] {
					bounds.get("minlat").asDouble(),
					bounds.get("minlon").asDouble(),
					bounds.get("maxlat").asDouble(),
					bounds.get("maxlon").asDouble()});
		}
		
		return relBounds;
	}
	
	/**
	 * @param tags
	 * @param allowedKeys is a white list (null for no filter)
	 * @return same List without white-listed tags
	 */
	public static List<Tag> filterTags(List<Tag> tags,
			Set<String> allowedKeys) {
		if (tags == null || allowedKeys == null) return tags;
		
		for (int i = 0; i < tags.size();) {
			if (!allowedKeys.contains(tags.get(i).getKey())) {
				tags.remove(i);
			} else {
				i++;
			}
		}
		return tags;
	}
	
	/** Removes tags without matching key and value
	 * as defined by a filter map. Tags with keys
	 * not in the filter can be ignored.
	 * 
	 * @param tags
	 * @param filter with key-value-pairs
	 * @param ignoreOther
	 * @return same List without the filtered tags
	 */
	public static List<Tag> filterTags(List<Tag> tags,
			Map<String, String> filter, boolean ignoreOther) {
		if (tags == null || filter == null) return tags;
		for (int i = 0; i < tags.size(); i++) {
			String key = tags.get(i).getKey();
			String value = tags.get(i).getValue();
			if (!filter.containsKey(tags.get(i).getKey())) {
				if (ignoreOther) continue;
				tags.remove(i);
			}
			if (value == null && filter.get(key) == null) continue;
			if (!filter.get(key).contentEquals(value)) tags.remove(i);
		}
		return tags;
	}
	
	public static List<Way> parseWays(String json) throws IOException {
		JsonNode root = MAPPER.readTree(json);
		JsonNode elements = root.path("elements");
		
		List<Way> ways = new ArrayList<Way>();
		String wayID;
		Way.Type wayType;
		UserBoundingBox wayBounds;
		List<Position2D> wayNodes;
		List<Tag> wayTags;
		
		for (JsonNode element: elements) {
			JsonNode type = element.path("type");
			if (!type.asText().contentEquals("way")) continue;
			
			JsonNode id = element.path("id");
			JsonNode geometry = element.path("geometry");
			JsonNode tags = element.path("tags");
			if (!geometry.isArray()) continue;
			
			// Bounds
			JsonNode bounds = element.path("bounds");
			wayBounds = new UserBoundingBox(new double[] {
					bounds.get("minlat").asDouble(),
					bounds.get("minlon").asDouble(),
					bounds.get("maxlat").asDouble(),
					bounds.get("maxlon").asDouble()});
			
			// Nodes (geometry)
			wayNodes = new ArrayList<Position2D>();
			for (JsonNode point: geometry) {
				JsonNode latNode = point.get("lat");
				JsonNode lonNode = point.get("lon");
				if (latNode == null || !latNode.isNumber()
						|| lonNode == null || !lonNode.isNumber())
					continue;
				double lat = latNode.asDouble();
				double lon = lonNode.asDouble();
				if (!CoordUtils.isValid(lat, lon)) continue;
				wayNodes.add(new Position2D(CRSUtils.defaultGeo.crs, lon, lat));
			}
			if (wayNodes.isEmpty()) continue;
			
			// Tags
			wayTags = new ArrayList<Tag>();
			Iterator<Map.Entry<String, JsonNode>> fields = tags.fields();
			while(fields.hasNext()) {
				Map.Entry<String, JsonNode> field = fields.next();
				String key = field.getKey();
				String value = field.getValue().asText();
				wayTags.add(new Tag(key, value));
			}
			
			wayID = id.asText();
			wayType = Way.deriveType(wayTags);
			
			Way way = new Way(wayID, wayType, wayBounds, wayNodes, wayTags);
			ways.add(way);
		}
		return ways;
	}
	
	private Parser() {}
}
