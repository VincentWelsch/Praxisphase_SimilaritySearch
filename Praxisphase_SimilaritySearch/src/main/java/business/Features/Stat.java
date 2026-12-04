package business.Features;

import business.Features.BuildingsEntry.BStat;
import business.Features.LanduseEntry.LStat;
import business.Features.StreetEntry.SStat;

public class Stat<T> extends Pair<String, T> {
	private static final long serialVersionUID = 1L;
	
	protected EntryType entryType;
	protected StatType statType;
	
	public EntryType getEntryType() { return entryType; }
	public StatType getStatType() { return statType; }
	
	public String formatValue() {
		switch(statType) {
		case intType:
			return String.format(java.util.Locale.ROOT, "%d", value);
		case doubleType:
			return String.format(java.util.Locale.ROOT, "%.6f", value);
		case intMap, doubleMap:
			return value.toString();
		default:
			return "";
		}
	}
	
	public String format() {
		return String.format("%s,%s,%s,%s;",
				entryType, key, statType, formatValue());
	}
	
	public static String formatHeader() {
		return "entry_type, key, stat_type, value;";
	}
	
	public Stat(SStat sStat, T value) {
		this(sStat.toString(), value,
				EntryType.street, sStat.statType);
	}
	
	public Stat(BStat bStat, T value) {
		this(bStat.toString(), value,
				EntryType.building, bStat.statType);
	}
	
	public Stat(LStat lStat, Landuse.Type landuse, T value) {
		this(landuse + "_" + lStat.toString(), value,
				EntryType.landuse, lStat.statType);
	}
	
	public Stat(String key, T value,
			EntryType entryType, StatType statType) {
		super(key, value);
		this.entryType = entryType;
		this.statType = statType;
	}
}
