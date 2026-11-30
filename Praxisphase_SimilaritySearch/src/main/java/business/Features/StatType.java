package business.Features;

/**
 * Used in combination with Stat. Tells whether a Stat is of type
 * int, double, Map&ltInteger, Integer&gt, or Map&ltInteger, Double&gt.
 */
public enum StatType {
	intType, doubleType, intMap, doubleMap, undefined;
	
	public StatType match(String s) {
		for (StatType type: StatType.values()) {
			if (type.toString().equals(s))
				return type;
		}
		return StatType.undefined;
	}
}