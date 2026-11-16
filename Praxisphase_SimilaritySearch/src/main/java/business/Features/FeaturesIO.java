package business.Features;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class FeaturesIO {
	private final static String FILE_PATH = "entries/";
	
	public static String getFileName(EntryType type,
			Landuse.Type landuseType, String tileID) {
		String fileName;
		switch(type) {
		case street, building:
			fileName = tileID + "_" + type + ".txt";
			break;
		case landuse:
			fileName = tileID + "_" + type
					+ "_" + landuseType + ".text";
			break;
		default:
			throw new IllegalArgumentException(
					"Could not write to file: Invalid entry type.");
		}
		return fileName;
	}
	
	public static String getFileName(EntryType type, 
			FeatureEntry entry, String tileID) {
		if (type != EntryType.landuse)
			return getFileName(type, Landuse.Type.undefined, tileID);
		return getFileName(
				type, ((LanduseEntry) entry).getType(), tileID);
	}
	
	public static String entryToFile(EntryType type,
			FeatureEntry entry, Tile tile) throws IOException {
		String fileName = getFileName(type, entry, tile.id());
		FileOutputStream fos = new FileOutputStream(
				FILE_PATH + fileName);
		ObjectOutputStream oos = new ObjectOutputStream(fos);
		oos.writeObject(entry);
		oos.close();
		return fileName;
	}
	
	public static FeatureEntry entryFromFile(EntryType type,
			Landuse.Type landuseType, Tile tile)
					throws IOException, ClassNotFoundException {
		String fileName = getFileName(type, landuseType, tile.id());
		FileInputStream fis = new FileInputStream(
				FILE_PATH + fileName);
		ObjectInputStream ois = new ObjectInputStream(fis);
		
		FeatureEntry entry;
		switch(type) {
		case street, building, landuse:
			entry = (FeatureEntry) ois.readObject();
			entry.setEntryType(type);
			break;
		default:
			ois.close();
			throw new IllegalArgumentException(
					"Could not read from file: "
					+ "Invalid entry type.");
		}
		ois.close();
		return entry;
	}
	
	public static FeatureEntry entryFromFile(EntryType type,
			Tile tile) throws ClassNotFoundException, IOException {
		if (type != EntryType.landuse)
			return entryFromFile(type, Landuse.Type.undefined, tile);
		throw new IllegalArgumentException(
				"Could not read from file: Missing landuse type.");
	}
}
