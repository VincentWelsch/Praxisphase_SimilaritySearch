package business.Index;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

public class IndexIO {
	public final static String E_FILE_PATH = "entries/";
	public final static String I_FILE_PATH = "indices/";
	public final static String W_FILE_PATH = "weights/";
	
	private static final ObjectMapper MAPPER = new ObjectMapper();
	
	public static String getFileName(String entryID) {
		return entryID + ".txt";
	}
	
	public static String entryToFile(
			IndexEntry indexEntry, String name)
			throws IOException {
		String fileName = getFileName(indexEntry.id);
		if (name != null && name.length() != 0)
			getFileName(name);
		
		FileOutputStream fos = new FileOutputStream(
				E_FILE_PATH + fileName);
		ObjectOutputStream oos = new ObjectOutputStream(fos);
		oos.writeObject(indexEntry);
		oos.close();
		oos.flush();
		return fileName;
	}
	
	public static IndexEntry entryFromFile(String indexEntryID)
			throws IOException, ClassNotFoundException {
		String fileName = getFileName(indexEntryID);
		
		FileInputStream fis = new FileInputStream(
				E_FILE_PATH + fileName);
		ObjectInputStream ois = new ObjectInputStream(fis);
		
		IndexEntry entry = (IndexEntry) ois.readObject();
		ois.close();
		return entry;
	}
	
	public static String indexToFile(
			Index index, String name)
			throws IOException {
		String fileName = getFileName(index.id);
		if (name != null && name.length() != 0)
			fileName = getFileName(name);
		
		FileOutputStream fos = new FileOutputStream(
				I_FILE_PATH + fileName);
		System.out.println(I_FILE_PATH + fileName); // DEBUG
		ObjectOutputStream oos = new ObjectOutputStream(fos);
		oos.writeObject(index);
		oos.close();
		oos.flush();
		return fileName;
	}
	
	public static Index indexFromFile(String indexID)
			throws IOException, ClassNotFoundException {
		String fileName = getFileName(indexID);
		
		System.out.println(I_FILE_PATH + fileName); // DEBUG
		FileInputStream fis = new FileInputStream(
				I_FILE_PATH + fileName);
		ObjectInputStream ois = new ObjectInputStream(fis);
		
		Index index = (Index) ois.readObject();
		ois.close();
		return index;
	}
	
	public static String weightsToFile(String name,
			Map<String, Integer> weights) throws IOException {
		String fileName = name + ".json";
		ObjectWriter ow = new ObjectMapper()
				.writer().withDefaultPrettyPrinter();
		
		System.out.println(W_FILE_PATH + fileName);
		FileOutputStream fos = new FileOutputStream(
				W_FILE_PATH + fileName);
		DataOutputStream dos = new DataOutputStream(fos);
		dos.writeChars(ow.writeValueAsString(weights));
		dos.close();
		dos.flush();
		
		return fileName;
	}
	
	public static Map<String, Integer> weightsFromFile(String name)
			throws IOException {
		String fileName = name + ".json";
		
		FileInputStream fos = new FileInputStream(
				W_FILE_PATH + fileName);
		JsonNode root = MAPPER.readTree(fos);
		
		Map<String, Integer> weights = new HashMap<>();
		Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
		
		while(fields.hasNext()) {
			Map.Entry<String, JsonNode> field = fields.next();
			String key = field.getKey();
			Integer value = field.getValue().asInt();
			weights.put(key, value);
		}
		
		fos.close();
		return weights;
	}
}
