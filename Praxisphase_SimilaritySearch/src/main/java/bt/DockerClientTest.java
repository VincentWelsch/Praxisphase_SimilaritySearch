package bt;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import business.Docker.Client;
import business.Docker.DockerComposeRunner;

public class DockerClientTest {

	public static void main(String[] args) {
		Client client = Client.getInstance();
		Set<String> services = new HashSet<String>();
		services.add("osmnx-api");
		client.servicesExist(services);
		
		DockerComposeRunner.build("osmnx-api");
	}
}
