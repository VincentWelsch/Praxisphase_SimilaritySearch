package business;

/** Used for Overpass requests.
 * 
 */
public class Element {
	// Inner classes
	public enum Type { node, way, relation, nwr; }
	public enum Area { geocode, bbox }
	
	static class Tag {
		protected String key;
		protected String value = null;
		
		public String getKey() { return new String(key); }
		public String getValue() { return new String(value); }
		
		public Tag clone() {
			if (value != null) return new Tag(key, value);
			return new Tag(key);
		}
		
		public String toString() {
			if (value != null) return key + "=" + value;
			return key; // Allowed: key | "key" | key=value | "key"="value"
		}
		
		public Tag(String key) { this.key= key; }
		public Tag(String key, String value) {
			this.key = key; this.value = value;
		}
	}
	
	// Element class itself
	Type type;
	Area area;
	Tag[] tags;
	
	protected Element(Type type, Area area, Tag[] tags) {
		this.type = type;
		this.area = area;
		
		if (tags.length == 0) {
			this.tags = null;
		} else {
			this.tags = tags;
		}
	}
	
	/**
	 * @return deep copy of this element
	 */
	public Element clone() {
		Tag[] tagsCopy = new Tag[tags.length];
		for (int i = 0; i < tags.length; i++)
			tagsCopy[i] = tags[i].clone();
		return new Element(type, area, tagsCopy);
	}
}
