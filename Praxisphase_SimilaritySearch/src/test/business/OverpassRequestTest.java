package test.business;

import business.CoordUtils;
import business.Element.Area;
import business.Element.Type;
import business.OverpassRequest;

public class OverpassRequestTest {
	private static void formatSearchAreaTest() {
		OverpassRequest request = new OverpassRequest();
		System.out.print("Empty searchArea:\n" + request.formatSearchArea() + "\n");
		request.addSearchArea("Solingen");
		System.out.print("One element:\n" + request.formatSearchArea());
		request.addSearchArea("Nordrhein-Westfalen");
		System.out.print("Two elements:\n" + request.formatSearchArea());
	}
	
	private static void formatElementsTest() {
		OverpassRequest request1 = new OverpassRequest();
		System.out.print("Empty elements:\n" + request1.formatElements() + "\n");
		
		request1.addSearchArea("Solingen");
		request1.addElement(Type.way, Area.geocode, "highway");
		System.out.print("One element (geocode):\n" + request1.formatElements());
		request1.addElement(Type.way, Area.geocode, "building", "yes");
		System.out.print("Two elements (geocode):\n" + request1.formatElements());
		
		OverpassRequest request2 = new OverpassRequest();
		
		request2.setBoundingBox(CoordUtils.getBoundingBoxMeters(51.0, 7.0, 1000));
		request2.addElement(Type.way, Area.bbox, "highway");
		System.out.print("One element (bbox):\n" + request2.formatElements());
		request2.addElement(Type.way, Area.bbox, "building", "yes");
		System.out.print("Two elements (bbox):\n" + request2.formatElements());
	}
	
	private static void buildQueryTest() {
		OverpassRequest request = new OverpassRequest();
		request.addSearchArea("Solingen");
		request.addElement(Type.way, Area.geocode, "highway");
		request.addElement(Type.way, Area.geocode, "building", "yes");
		
		System.out.println(request.buildQuery(OverpassRequest.OutType.json, 30));
	}
	
	private static void sendRequestTest() {
		OverpassRequest request = new OverpassRequest();
		// request.addSearchArea("Solingen");
		// request.addElement(Type.way, Area.geocode, "tourism", "museum");
		request.setBoundingBox(CoordUtils.getBoundingBoxMeters(51.0, 7.0, 50));
		request.addElement(Type.way, Area.bbox, "tourism", "museum");
		request.sendRequest(90);
		
		// TODO: Host local Overpass API instance
		// https://github.com/b1tw153/Overpass-API/blob/main/README.md
	}
	
	private static void queryAreaBBoxTest() {
		OverpassRequest.queryAreaBBox(new String[] {"Solingen"}, 30);
	}
	
	public static void main(String[] args) {
		/*System.out.println("--- formatSearchAreaTest() ---");
		formatSearchAreaTest();
		System.out.println("--- formatElementsTest() ---");
		formatElementsTest();
		System.out.println("--- buildQueryTest() ---");
		buildQueryTest();
		System.out.println("--- sendRequestTest() ---");
		// sendRequestTest();
		*/
		queryAreaBBoxTest();
	}
}
