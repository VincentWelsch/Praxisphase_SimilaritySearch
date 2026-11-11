package business.OSMnx;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Parser {
	private static final ObjectMapper MAPPER = new ObjectMapper();
	
	public static Map<String, Double> parseStats(String json)
			throws IOException {
		JsonNode root = MAPPER.readTree(json);
		
		Map<String, Double> stats = new HashMap<String, Double>();
		if (!root.isObject()) return stats;
		Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
		
		while(fields.hasNext()) {
			Map.Entry<String, JsonNode> field = fields.next();
			String key = field.getKey();
			JsonNode value = field.getValue();
			if (value.isNumber())
				stats.put(key, value.asDouble());
		}
		
		return stats;
	}
}