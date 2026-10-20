package business;

import java.util.ArrayList;

public class OverpassRequest {
	enum OutType { geom; }
	
	final String URL = "https://overpass-api.de/";
	private double[] boundingBox = null;
	private ArrayList<String> searchArea = new ArrayList<String>();
	private ArrayList<Element> elements = new ArrayList<Element>();
	
	public boolean hasValidBoundingBox() {
		return CoordUtils.isValidBoundingBox(boundingBox);
	}
	
	public String formatBoundingBox() {
		if (!hasValidBoundingBox()) return null;
		String line = "(";
		
		for (int i = 0; i < boundingBox.length; i++) {
			if (i != 0) line += ", ";
			line += CoordUtils.format(boundingBox[i], 6);
		}
		
		return line + ")";
	}
	
	public ArrayList<String> getSearchArea() {
		ArrayList<String> copy = new ArrayList<String>();
		for (String area: searchArea)
			copy.add(new String(area));
		return copy;
	}
	
	public String formatSearchArea() {
		if (searchArea.isEmpty()) return "";
		
		String areas = searchArea.get(0);
		for (int i = 1; i < searchArea.size(); i++)
			areas += ", " + searchArea.get(i);
		
		// Example: {{geocodeArea:Bochum, Nordrhein-Westfalen}}->.searchArea;
		return String.format("{{geocodeArea:%s}}->.searchArea;\n", areas);
	}
	
	public void addElement(Element.Type type, Element.Area area,
			Element.Tag[] tags) {
		elements.add(new Element(type, area, tags));
	}
	
	public ArrayList<Element> getElements() {
		ArrayList<Element> copy = new ArrayList<Element>();
		for (Element e: elements)
			copy.add(e.clone());
		return copy;
	}
	
	public String formatElements() {
		// way["highway"](area.searchArea);
		String lines = "";
		String line;
		
		// Can contain one element of Element.Type
		// Combinations are surrounded by "(" and ");"
		if (elements.size() > 1) lines += "(\n";
		
		for (Element e: elements) {
			// Element
			line = "";
			if (elements.size() > 1) line += "  ";
			line += e.type;
			
			// Tags (each in their own [])
			// Allowed: key | "key" | key=value | "key"="value"
			for (Element.Tag tag: e.tags) line += "[" + tag.toString() + "]";
			
			// Area
			switch(e.area) {
				case geocode:
					if (searchArea.isEmpty())
						throw new IllegalArgumentException("Element cound not be added: "
								+ "Undefined search area (used 'geocode' as area)");
					line += "(area.searchArea)";
				case bbox:
					if (!hasValidBoundingBox())
						throw new IllegalArgumentException("Element cound not be added: "
								+ "Invalid bounding box (used 'bbox' as area)");
					line += boundingBox.toString();
					// Example: "(51.0, 7.0, 52.0, 8.0)"
			}
			
			lines += line + ";\n";
		}
		
		if (elements.size() > 1) lines += ");";
		return lines;
	}
	
	public String buildRequest() {
		// TODO
		// formatSearchArea();
		// formatElements();
		
		return "";
	}
}
