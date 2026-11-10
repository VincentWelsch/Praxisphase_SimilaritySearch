package bt;

import java.util.HashSet;
import java.util.Set;

import business.Docker.Client;

public class DockerClientTest {

	public static void main(String[] args) {
		Client client = Client.getInstance();
		Set<String> services = new HashSet<String>();
		services.add("osmnx-api");
		client.servicesExist(services);
		
		try {
			client.buildServices(services);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
