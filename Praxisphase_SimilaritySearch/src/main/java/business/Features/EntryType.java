package business.Features;

public enum EntryType {
	street, building, landuse,
	c_street, c_building, c_landuse,
	undefined;
	
	public EntryType match(String s) {
		for (EntryType type: EntryType.values()) {
			if (type.toString().equals(s))
				return type;
		}
		return EntryType.undefined;
	}
	
	public EntryType toC() {
		return toC(this);
	}
	
	public static EntryType toC(EntryType type) {
		switch(type) {
		case street:
			return c_street;
		case building:
			return c_building;
		case landuse:
			return c_landuse;
		default:
			return undefined;
		}
	}
}
