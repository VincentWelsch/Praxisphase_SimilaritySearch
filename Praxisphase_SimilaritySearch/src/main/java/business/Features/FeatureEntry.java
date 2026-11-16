package business.Features;

import java.io.Serializable;

public abstract class FeatureEntry implements Serializable {
	private static final long serialVersionUID = 1L;
	private EntryType entryType;
	
	public EntryType getEntryType() {
		return entryType;
	}
	
	public EntryType setEntryType(EntryType entryType) {
		return this.entryType = entryType;
	}
	
	public FeatureEntry(EntryType entryType) {
		this.entryType = entryType;
	}
}
