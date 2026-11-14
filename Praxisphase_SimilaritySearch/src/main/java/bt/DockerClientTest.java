package bt;

import java.util.HashSet;
import java.util.Set;

import business.Docker.Client;
import business.Geo.CoordUtils;

public class DockerClientTest {

	public static void main(String[] args) {
		Client client = Client.getInstance();
		Set<String> services = new HashSet<String>();
		
		services.add("osmnx-api");
		System.out.println("Services exist: " + client.servicesExist(services));
		
		services.add("overpass-api");
		System.out.println("Services exist: " + client.servicesExist(services));
	}
}
