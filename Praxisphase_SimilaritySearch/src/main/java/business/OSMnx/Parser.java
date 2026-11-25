package business.OSMnx;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import business.Features.StreetEntry;
import business.Features.StreetEntry.SStat;
import business.Features.StreetEntry.StatType;

public class Parser {
	// TODO: Make env
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final boolean SKIP_MAPS = false;
	
	public static StreetEntry parseStats(String json)
			throws IOException {
		JsonNode root = MAPPER.readTree(json);
		
		StreetEntry entry = new StreetEntry();
		if (!root.isObject()) return entry;
		Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
		
		while(fields.hasNext()) {
			Map.Entry<String, JsonNode> field = fields.next();
			
			String key = field.getKey();
			JsonNode value = field.getValue();
			SStat stat = SStat.match(key);
			StatType statType = stat.statType;
			
			switch(statType) {
			case intType:
				entry.set(stat, value.asInt());
				break;
			case doubleType:
				entry.set(stat, value.asDouble());
				break;
			case intMap:
				if (SKIP_MAPS || !value.isObject()) break;
				Map<Integer, Integer> intMap = new HashMap<Integer, Integer>();
				Iterator<Map.Entry<String, JsonNode>> intFields = value.fields();
				while(intFields.hasNext()) {
					Map.Entry<String, JsonNode> intField = intFields.next();
					int intKey = Integer.parseInt(intField.getKey());
					int intValue = intField.getValue().asInt();
					intMap.put(intKey, intValue);
				}
				entry.set(stat, intMap);
				break;
			case doubleMap:
				if (SKIP_MAPS || !value.isObject()) break;
				Map<Integer, Double> doubleMap = new HashMap<Integer, Double>();
				Iterator<Map.Entry<String, JsonNode>> doubleFields = value.fields();
				while(doubleFields.hasNext()) {
					Map.Entry<String, JsonNode> doubleField = doubleFields.next();
					int doubleKey = Integer.parseInt(doubleField.getKey());
					double doubleValue = doubleField.getValue().asDouble();
					doubleMap.put(doubleKey, doubleValue);
				}
				entry.set(stat, doubleMap);
				break;
			case undefined:
				break;
			}
		}
		
		return entry;
	}
}