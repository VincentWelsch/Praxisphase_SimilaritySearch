package business.Docker;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.Set;

public class DockerComposeRunner {
	private static Set<String> filter(Set<String> services) {
		try {
			Set<String> legal = DockerComposeParser.getServiceNames();
			Set<String> filtered = new HashSet<String>(services);
			filtered.retainAll(legal);
			return filtered;
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private static String format(Set<String> services) {
		if (services == null) return "";
		String line = "";
		for (String service: services)
			line += " " + service;
		return line.trim();
	}
	
	protected static void compose(Command cmd, Set<String> services) {
		ProcessBuilder pb;
		if (services == null || services.isEmpty()) {
			pb = new ProcessBuilder("docker", "compose", "-f",
					Client.FILE_PATH, cmd.toString());
		} else {
			String line = format(filter(services));
			pb = new ProcessBuilder("docker", "compose", "-f",
					Client.FILE_PATH, cmd.toString(), line);
		}
		
		pb.directory(new File("."));
		pb.inheritIO();
		
		try {
			Process process = pb.start();
			int exitCode = process.waitFor();
			System.out.println("DockerComposeRunner " + exitCode);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
