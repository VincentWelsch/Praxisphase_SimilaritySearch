package business.Docker;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.model.Image;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;

public class Client {
	// Note: DockerClient can not execute compose commands.
	protected static final String FILE_PATH = "docker/docker-compose.yaml";
	
	private DockerClientConfig config = null;
	private DockerHttpClient httpClient = null;
	private DockerClient client = null;
	private static Client instance = null;
	
	private void init() {
		config = DefaultDockerClientConfig
				.createDefaultConfigBuilder().build();
		
		httpClient = new ApacheDockerHttpClient.Builder()
				.dockerHost(config.getDockerHost())
				.sslConfig(config.getSSLConfig()).build();
		
		client = DockerClientImpl.getInstance(config, httpClient);
	}
	
	public boolean isValid() {
		if (client == null) return false;
		try {
			client.pingCmd().exec();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public static Client getInstance() {
		if (instance == null) {
			Client client = new Client();
			client.init();
			return client;
		}
		return instance;
	}
	
	protected DockerClient getDockerClient() {
		if (!isValid()) return null;
		return client;
	}
	
	public boolean servicesExist(Set<String> serviceNames) {
		Set<String> missingNames = new HashSet<String>(serviceNames);
		
		List<Image> images = client.listImagesCmd()
				.exec();
		
		for (Image image: images)
			for (String tag: image.getRepoTags())
				if (missingNames.contains(tag.replace(":latest", "")))
					missingNames.remove(tag.replace(":latest", ""));
		
		for (String missingName: missingNames)
			System.out.println("Missing docker service" + missingName);
		
		return (!missingNames.isEmpty());
	}
	
	/**
	 * @param services (empty or null to build all)
	 * @throws Exception
	 */
	public void buildServices(Set<String> services) throws Exception {
		if (!isValid()) throw new Exception("Refused to build services: "
				+ "Invalid client");
		DockerComposeRunner.compose(Command.build, services);
	}
	
	/**
	 * @param services (empty or null to start all)
	 * @throws Exception
	 */
	public void startServices(Set<String> services) throws Exception {
		if (!isValid()) throw new Exception("Refused to start services: "
				+ "Invalid client");
		DockerComposeRunner.compose(Command.up, services);
	}
	
	/**
	 * @param services (empty or null to stop all)
	 * @throws Exception
	 */
	public void stopServices(Set<String> services) throws Exception {
		if (!isValid()) throw new Exception("Refused to stop services: "
				+ "Invalid client");
		DockerComposeRunner.compose(Command.down, services);
	}
	
	private Client() {}
}
