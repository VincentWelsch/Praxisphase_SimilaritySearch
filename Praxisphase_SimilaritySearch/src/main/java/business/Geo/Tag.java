package business.Geo;

public class Tag {
	protected String key;
	protected String value = null;
	
	public String getKey() { return new String(key); }
	public String getValue() { return new String(value); }
	
	public Tag clone() {
		if (value != null) return new Tag(key, value);
		return new Tag(key);
	}
	
	public String toString() {
		if (value != null)
			return String.format("\"%s\"=\"%s\"", key, value);
		// Allowed: key | "key" | key=value | "key"="value"
		return "\"" + key + "\"";
	}
	
	public boolean match(String key) {
		return this.key.contentEquals(key);
	}
	
	public boolean match(String key, String value) {
		return this.key.contentEquals(value) && (
				(this.value == null && value == null)
				|| this.value.contentEquals(value));
	}
	
	public Tag(String key) { this.key= key; }
	public Tag(String key, String value) {
		this.key = key; this.value = value;
	}
}