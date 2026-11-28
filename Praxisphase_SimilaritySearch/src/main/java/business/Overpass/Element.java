package business.Overpass;

import business.Geo.Tag;

/** Used for Overpass requests.
 * 
 */
public class Element {
	// Inner classes
	public enum Type { node, way, relation, nwr; }
	public enum Area { geocode, bbox, admin; }
	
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
