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

import business.Geo.BoundingBox;

public class Request {
	public enum NetworkType { all, all_public, bike, drive, drive_service, walk; }
	
	final private static String URL = "http://localhost:12344/"; // TODO: .env
	final private static String DATA_TEMPLATE ="{"
			+ "min_lon:%f,"
			+ "min_lat:%f,"
			+ "max_lon:%f,"
			+ "max_lat:%f,"
			+ "network_type:%s,"
			+ "places:%s"
			+ "}";
	
	private static String formatPlaces(List<String> places) {
		if (places == null || places.isEmpty()) return "[]";
		String line = "[";
		for (int i = 0; i < places.size()-1; i++)
			line += places.get(i);
		line += places.getLast() + "}";
		return line;
	}
	
	public static CompletableFuture<HttpResponse<String>> sendRequest(
			BoundingBox bbox, List<String> places, NetworkType type, int timeout) {
		String data = String.format(DATA_TEMPLATE,
				bbox.getW(), bbox.getS(), bbox.getE(), bbox.getN(),
				type.toString(), formatPlaces(places));
		
		// Credit: https://www.baeldung.com/java-httpclient-post
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(URL))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(BodyPublishers.ofString(URLEncoder
						.encode(data, StandardCharsets.UTF_8)))
				.timeout(Duration.ofSeconds(timeout))
				.build();
		
		CompletableFuture<HttpResponse<String>> future = client
				.sendAsync(request, HttpResponse.BodyHandlers.ofString());
		return future;
	}
	
	public static Map<String, Double> handleResponse(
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
		if (response.statusCode() != 200) return null;
		return Parser.parseStats(response.body());
	}
	
	public Request() {}
}
