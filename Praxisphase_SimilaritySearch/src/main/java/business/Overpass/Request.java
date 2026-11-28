package business.Overpass;

import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import business.Geo.UserBoundingBox;
import business.Geo.CoordUtils;
import business.Geo.Point;
import business.Geo.Tag;
import business.Overpass.Element.Area;
import business.Overpass.Element.Type;
import business.Overpass.Parser.ParsedPoints;

public class Request {
	// Note: Breaking Java conventions so enums can easily be used as Strings for requests.
	public enum OutType { BB, BODY, GEOM, JSON; }
	public enum ResponseUsage { PARSE_WAYS, POINTS_TO_BOUNDS, PARSE_BOUNDS, NONE; }
	
	final private static String URL = "http://localhost:12345/api/interpreter"; // TODO: .env
	private double[] boundingBox = null;
	private ArrayList<String> searchArea = new ArrayList<String>();
	private ArrayList<Element> elements = new ArrayList<Element>();
	
	
	// Validation
	public boolean hasValidBoundingBox() {
		return CoordUtils.isValidBoundingBox(boundingBox);
	}
	
	public boolean isLegalString(String s) {
		return true; // TODO: Use regex
	}
	
	
	// Area methods
	/** Sets a valid bounding box for the request.
	 * 
	 * @param boundingBox
	 * @return true if successful
	 */
	public boolean setBoundingBox(double[] boundingBox) {
		if (!CoordUtils.isValidBoundingBox(boundingBox))
			return false;
		this.boundingBox = boundingBox;
		return true;
	}
	
	/** Formats boundingBox for use in an Overpass request.
	 * 
	 * @return formatted String or null if boundingBox is invalid
	 */
	public String formatBoundingBox() {
		CoordUtils.validateBoundingBox(boundingBox);
		String line = CoordUtils.formatBoundingBox(boundingBox);
		return line.replace('[', '(').replace(']', ')');
	}
	
	public void addSearchArea(String s) {
		if (isLegalString(s))
			searchArea.add(s);
	}
	
	public ArrayList<String> getSearchArea() {
		ArrayList<String> copy = new ArrayList<String>();
		for (String area: searchArea)
			copy.add(new String(area));
		return copy;
	}
	
	/** Formats searchArea for use in an Overpass request.
	 * 
	 * @return formatted String or empty String if searchArea is empty
	 */
	public String formatSearchArea() {
		if (searchArea.isEmpty()) return "";
		
		String lines = "(\n";
		String line = "  area[\"name\"=\"%s\"]"
				+ "[boundary=administrative]"
				+ "->.searchArea;\n";
		
		for (String area: searchArea)
			lines += String.format(line, area);
		lines += ");\n";
		return lines;
	}
	
	
	// Elements methods
	/** Adds an element with tags to elements for use in an Overpass request.
	 * Multiple elements need to be added if types should be combined.
	 * 
	 * @param type
	 * @param area determines whether to use searchArea or boundingBox to filter
	 * @param tags can be a key or a key-value-pair
	 */
	public void addElement(Element.Type type, Element.Area area,
			Tag[] tags) {
		elements.add(new Element(type, area, tags));
	}
	
	/** See addElement(Element.Type type, Element.Area area,Element.Tag[] tags) */
	public void addElement(Element.Type type, Element.Area area,
			Tag tag) {
		Tag[] tags = {tag};
		elements.add(new Element(type, area, tags));
	}
	
	/** Add an element with a single tag. 
	 * See addElement(Element.Type type, Element.Area area,Element.Tag[] tags) for more
	 */
	public void addElement(Element.Type type, Element.Area area,
			String key) {
		Tag tag = new Tag(key);
		addElement(type, area, tag);
	}
	
	/** Add an element with a single tag. 
	 * See addElement(Element.Type type, Element.Area area,Element.Tag[] tags) for more
	 */
	public void addElement(Element.Type type, Element.Area area,
			String key, String value) {
		Tag tag = new Tag(key, value);
		addElement(type, area, tag);
	}
	
	public ArrayList<Element> getElements() {
		ArrayList<Element> copy = new ArrayList<Element>();
		for (Element e: elements)
			copy.add(e.clone());
		return copy;
	}
	
	/** Formats elements for use in aa Overpass request
	 * Example:
	 * (
	 *   way["highway"](area.searchArea);
	 * );
	 * @return formatted String
	 */
	public String formatElements() {
		String lines = "(\n";
		String line;
		
		for (Element e: elements) {
			// Element
			line = "  " + e.type;
			
			// Tags (each in their own [])
			// Allowed: key | "key" | key=value | "key"="value"
			for (Tag tag: e.tags) line += "[" + tag.toString() + "]";
			
			// Area
			switch(e.area) {
				case geocode:
					if (searchArea.isEmpty())
						throw new IllegalArgumentException("Element cound not be added: "
								+ "Undefined search area (used 'geocode' as area)");
					line += "(area.searchArea)";
					break;
				case bbox:
					if (!hasValidBoundingBox())						
						throw new IllegalArgumentException("Element cound not be added: "
								+ "Invalid bounding box (used 'bbox' as area)");
					line += formatBoundingBox(); // Example: "(51.0, 7.0, 52.0, 8.0)"
					break;
				case admin:
					break;
			}
			lines += line + ";\n";
		}
		
		lines += ");\n";
		return lines;
	}
	
	
	// Requests methods
	public String buildQuery(int timeout) {
		// Test
		/* addElement(Element.Type.way, Element.Area.bbox, "highway");
		addElement(Element.Type.way, Element.Area.bbox, "building");
		addElement(Element.Type.relation, Element.Area.bbox, "building"); */
		if (timeout < 0 || timeout > 900) throw new IllegalArgumentException(
					"Failed to build request: Timeout must be in range [0:900]");
		
		// Build query
		String query = String.format("[out:%s][timeout:%d];\n",
				OutType.JSON.toString().toLowerCase(), timeout);
		query += formatSearchArea() + formatElements();
		query += "out geom;";
		/*query += "out body;\n"; // Include attributes and meta tags
		query += ">;\n"; // Search recursively for nodes making up objects
		query += "out skel qt;\n"; // Only get coordinates of those nodes, sort geographically
		*/
		
		return query;
	}
	
	public static CompletableFuture<HttpResponse<String>> sendRequest(String query, int timeout) {
		// Credit: https://www.baeldung.com/java-httpclient-post
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(URL))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(BodyPublishers.ofString("data="
						+ URLEncoder.encode(query, StandardCharsets.UTF_8)))
				.timeout(Duration.ofSeconds(timeout))
				.build();
		
		CompletableFuture<HttpResponse<String>> future = client
				.sendAsync(request, HttpResponse.BodyHandlers.ofString());
		return future;
	}
	
	/** Gets the bounding box containing the given areas.
	 * Primarily used to find limits for a grid.
	 * Queries ways with tags "highway" and "building=yes".
	 * 
	 * @param areas
	 * @param timeout
	 * @return bounding box
	 * @throws IOException 
	 */
	@Deprecated
	static public UserBoundingBox queryAreaBBox(String[] searchArea, int timeout)
			throws IOException {
		Request request = new Request();
		for (String area: searchArea) request.addSearchArea(area);
		request.addElement(Type.way, Area.geocode, "highway", "residential");
		request.addElement(Type.way, Area.geocode, "building");
		
		// Extract points with coords
		ParsedPoints pp = (ParsedPoints) handleResponse(
				sendRequest(request.buildQuery(timeout), timeout),
				ResponseUsage.POINTS_TO_BOUNDS);
		if (pp == null)
			throw new IOException("Failed to query area bounding box"
					+ ": Empty response");
		List<Point> points = pp.points();
		System.out.println("Points: " + points.size()); // DEBUG
		
		// Determine min/max for lat/lon
		double[] bbox = {
				points.get(0).lat(), // South
				points.get(0).lon(), // West
				points.get(0).lat(), // North
				points.get(0).lon(), // East
				};
		for (Point point: points) {
			bbox[0] = Math.min(bbox[0], point.lat()); // South
			bbox[1] = Math.min(bbox[1], point.lon()); // West
			bbox[2] = Math.max(bbox[2], point.lat()); // North
			bbox[3] = Math.max(bbox[3], point.lon()); // East
		}
		
		return new UserBoundingBox(bbox);
	}
	
	static public UserBoundingBox queryAreaBBox(String searchArea, int timeout)
			throws IOException {
		for (int adminLevel = 3; adminLevel < 9; adminLevel++) {
			Request req = new Request();
			Tag[] tags = new Tag[] {
					new Tag("boundary", "administrative"),
					new Tag("admin_level", "" + adminLevel),
					new Tag("name", "" + searchArea)};
			req.addElement(Type.relation, Area.admin, tags);
			// System.out.println(req.buildQuery(timeout)); // DEBUG
			
			UserBoundingBox bbox = (UserBoundingBox) handleResponse(sendRequest(
					req.buildQuery(timeout), timeout), ResponseUsage.PARSE_BOUNDS);
			if (bbox != null) return bbox;
		}
		return null;
	}
	
	/** Gets and processes the body of a furutre response.
	 * 
	 * @param future
	 * @param usage
	 * @return ParsedPoints, List&ltWay&gt, or HttpResponse&tlString&gt
	 * @throws IOException
	 */
	public static Object handleResponse(
			CompletableFuture<HttpResponse<String>> future,
			ResponseUsage usage) throws IOException {
		HttpResponse<String> response;
		try {
			response = future.get();
		} catch (ExecutionException | InterruptedException e) {
			// TODO: Notify via GUI
			e.printStackTrace();
			return null;
		}
		
		// System.out.println(response.body()); // DEBUG
		if (response.statusCode() != 200) return null;
		switch (usage) {
		case POINTS_TO_BOUNDS: // Get bbox containing all points
			return Parser.parsePoints(response.body());
		case PARSE_WAYS:
			return Parser.parseWays(response.body());
		case PARSE_BOUNDS:
			FileOutputStream fos = new FileOutputStream("test.json");
			DataOutputStream dos = new DataOutputStream(fos);
			dos.writeChars(response.body());
			dos.close();
			dos.flush();
			return Parser.parseBounds(response.body());
		default:
			return response;
		}
	}
	
	public Request() {}
}
