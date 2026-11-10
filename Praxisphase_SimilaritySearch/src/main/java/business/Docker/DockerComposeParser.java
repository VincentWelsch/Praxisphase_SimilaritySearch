package business.Docker;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Map;
import java.util.Set;

import org.yaml.snakeyaml.Yaml;

public class DockerComposeParser {
	public static Set<String> getServiceNames() throws FileNotFoundException {
		Yaml yaml = new Yaml();
		
		Map<String, Object> config = yaml.load(
				new FileInputStream(Client.FILE_PATH));
		
		@SuppressWarnings("unchecked")
		Map<String, Object> services = (Map<String, Object>) config.get("services");
		
		return services.keySet();
	}
}
