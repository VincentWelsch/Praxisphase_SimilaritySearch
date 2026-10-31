package bt;

import java.io.FileReader;
import java.io.IOException;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import business.Geo.Tag;
import business.Geo.Way;
import business.Overpass.Parser;
import business.Overpass.Parser.ParsedPoints;

public class OverpassParserTest {
	private final static String TEST_JSON = """
{
  "version": 0.6,
  "generator": "Overpass API 0.7.62.11 87bfad18",
  "osm3s": {
    "timestamp_osm_base": "2026-10-19T08:04:01Z",
    "timestamp_areas_base": "2026-10-19T02:22:17Z",
    "copyright": "The data included in this document is from www.openstreetmap.org. The data is made available under ODbL."
  },
  "elements": [

{
  "type": "way",
  "id": 5980247,
  "bounds": {
    "minlat": 51.1541956,
    "minlon": 6.9927131,
    "maxlat": 51.1550615,
    "maxlon": 6.9932075
  },
  "nodes": [
    10312201891,
    1499474186,
    2344685163
  ],
  "geometry": [
    { "lat": 51.1541956, "lon": 6.9927131 },
    { "lat": 51.1543349, "lon": 6.9927873 },
    { "lat": 51.1550615, "lon": 6.9932075 }
  ],
  "tags": {
    "bicycle": "use_sidepath",
    "highway": "primary",
    "lanes": "2",
    "lit": "yes",
    "maxspeed": "50",
    "name": "Bonner Straße",
    "ref": "L 288",
    "shoulder": "no",
    "sidewalk:both": "separate",
    "source:maxspeed": "sign",
    "surface": "asphalt",
    "zone:traffic": "DE:rural"
  }
},
{
  "type": "way",
  "id": 5980267,
  "bounds": {
    "minlat": 51.1852963,
    "minlon": 7.0568702,
    "maxlat": 51.1856420,
    "maxlon": 7.0581919
  },
  "nodes": [
    10587523333,
    10587523332,
    10671905102
  ],
  "geometry": [
    { "lat": 51.1856420, "lon": 7.0568702 },
    { "lat": 51.1855467, "lon": 7.0572747 },
    { "lat": 51.1852963, "lon": 7.0581919 }
  ],
  "tags": {
    "cycleway": "track",
    "highway": "secondary",
    "lanes": "3",
    "lanes:forward": "1",
    "lit": "yes",
    "maxspeed": "50",
    "name": "Frankfurter Damm",
    "surface": "asphalt",
    "zone:traffic": "DE:urban"
  }
}
    ]
}
""";
	
	private static void parsePointsTest() {
		try {
			ParsedPoints pp = (ParsedPoints) Parser
					.parsePoints(TEST_JSON);
			System.out.println("Points parsed: "
					+ pp.points().size());
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private static void parseWaysTest() {
		try {
			Instant start = Instant.now();
			List<Way> ws = Parser.parseWays(TEST_JSON);
			Instant end = Instant.now();
			System.out.println("Time to parse: " + (end.toEpochMilli() - start.toEpochMilli()));
			for (Way w: ws)
				System.out.println(w.format());
			
			Set<String> s = new HashSet<String>();
			s.add("highway"); s.add("surface");
			
			for (Tag tag: Parser.filterTags(ws.get(0).tags(), s))
				System.out.println(tag.toString());
			
			start = Instant.now();
			ws.get(0).nodesToUTM32N();
			end = Instant.now();
			System.out.println("Time to transform: " + (end.toEpochMilli() - start.toEpochMilli()));
		} catch(Exception e) {}
	}
	
	public static void main(String[] args) {
		System.out.println("--- parsePointsTest() ---");
		parsePointsTest();
		System.out.println("--- parseWaysTest() ---");
		parseWaysTest();
	}
}
