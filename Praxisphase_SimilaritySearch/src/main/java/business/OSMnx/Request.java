package business.OSMnx;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import business.Features.StreetEntry;
import business.Geo.BoundingBox;
import business.Geo.CoordUtils;

public class Request {
	public enum NetworkType { all, all_public, bike, drive, drive_service, walk; }
	
	final private static String URL = "http://localhost:12344/stats"; // TODO: .env
	final private static String DATA_TEMPLATE = "{\n"
			+ "    \"min_lon\": %s,\n"
			+ "    \"min_lat\": %s,\n"
			+ "    \"max_lon\": %s,\n"
			+ "    \"max_lat\": %s,\n"
			+ "    \"places\": %s,\n"
			+ "    \"network_type\": \"%s\"\n"
			+ "}";
	
	private static String formatPlaces(List<String> places) {
		if (places == null || places.isEmpty()) return "[]";
		String line = "[";
		for (int i = 0; i < places.size()-1; i++)
			line += "\"" + places.get(i) + "\", ";
		line += "\"" + places.get(places.size()-1) + "\"]";
		return line;
	}
	
	public static CompletableFuture<HttpResponse<String>> sendRequest(
			BoundingBox bbox, List<String> places, NetworkType type, int timeout) {
		String data = String.format(DATA_TEMPLATE,
				CoordUtils.format(bbox.getW(), 6),
				CoordUtils.format(bbox.getS(), 6),
				CoordUtils.format(bbox.getE(), 6),
				CoordUtils.format(bbox.getN(), 6),
				formatPlaces(places), type.toString());
		System.out.println(data); // DEBUG
		
		// Credit: https://www.baeldung.com/java-httpclient-post
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(URL))
				.header("Content-Type", "application/json")
				.POST(BodyPublishers.ofString(data))
				.version(HttpClient.Version.HTTP_1_1)
				.build();
		
		CompletableFuture<HttpResponse<String>> future = client
				.sendAsync(request, HttpResponse.BodyHandlers.ofString());
		return future;
	}
	
	public static StreetEntry handleResponse(
			CompletableFuture<HttpResponse<String>> future)
					throws IOException {
		HttpResponse<String> response;
		try {
			response = future.get();
		} catch (ExecutionException | InterruptedException e) {
			// TODO: Notify via GUI
			e.printStackTrace();
			return null;
		}
		
		System.out.println(response.body()); // DEBUG
		System.out.println("" + response.statusCode()); // DEBUG
		if (response.statusCode() != 200) return null;
		return Parser.parseStats(response.body());
	}
	
	public Request() {}
}
