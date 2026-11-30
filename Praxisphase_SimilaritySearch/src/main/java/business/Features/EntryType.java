package business.Features;

public enum EntryType {
	street, building, landuse, undefined;
	
	public EntryType match(String s) {
		for (EntryType type: EntryType.values()) {
			if (type.toString().equals(s))
				return type;
		}
		return EntryType.undefined;
	}
}
