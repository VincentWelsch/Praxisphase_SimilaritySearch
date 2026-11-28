package bt;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

import business.Geo.CoordUtils;
import business.Overpass.Request;
import business.Overpass.Element.Area;
import business.Overpass.Element.Type;

public class OverpassRequestTest {
	private static void formatBoundingBoxTest() {
		Request request = new Request();
		request.setBoundingBox(CoordUtils.getBoundingBoxDeg(0, 0, 1));
		System.out.println(request.formatBoundingBox());
	}
	
	private static void formatSearchAreaTest() {
		Request request = new Request();
		System.out.print("Empty searchArea:\n" + request.formatSearchArea() + "\n");
		request.addSearchArea("Solingen");
		System.out.print("One element:\n" + request.formatSearchArea());
		request.addSearchArea("Nordrhein-Westfalen");
		System.out.print("Two elements:\n" + request.formatSearchArea());
	}
	
	private static void formatElementsTest() {
		Request request1 = new Request();
		System.out.print("Empty elements:\n" + request1.formatElements() + "\n");
		
		request1.addSearchArea("Solingen");
		request1.addElement(Type.way, Area.geocode, "highway");
		System.out.print("One element (geocode):\n" + request1.formatElements());
		request1.addElement(Type.way, Area.geocode, "building", "yes");
		System.out.print("Two elements (geocode):\n" + request1.formatElements());
		
		Request request2 = new Request();
		
		try {
		request2.setBoundingBox(CoordUtils.getBoundingBoxMeters(51.0, 7.0, 1000));
		request2.addElement(Type.way, Area.bbox, "highway");
		System.out.print("One element (bbox):\n" + request2.formatElements());
		request2.addElement(Type.way, Area.bbox, "building", "yes");
		System.out.print("Two elements (bbox):\n" + request2.formatElements());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void buildQueryTest() {
		Request request = new Request();
		request.addSearchArea("Solingen");
		request.addElement(Type.way, Area.geocode, "highway");
		request.addElement(Type.way, Area.geocode, "building", "yes");
		
		System.out.println(request.buildQuery(30));
	}
	
	private static void sendRequestTest(Area which) {
		try {
			Request request = new Request();
			if (which == Area.geocode) {
				String[] searchArea = new String[] {"Solingen"};
				for (String area: searchArea) request.addSearchArea(area);
				request.addElement(Type.nwr, Area.geocode, "tourism", "museum");
			} else {
				request.setBoundingBox(CoordUtils.getBoundingBoxMeters(51.162639, 7.016780, 50));
				request.addElement(Type.way, Area.bbox, "highway");
			}
			System.out.println(Request.sendRequest(
					request.buildQuery(90), 90).get().body());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void queryAreaBBoxTest() {
		// String[] searchArea = {"Solingen", "Nordrhein-Westfalen"};
		String[] searchArea = {"Solingen"};
		try {
			/* System.out.println(Request
							.queryAreaBBox(searchArea, 30)
							.format()); */
			// System.out.println(Request.queryAreaBBox("Solingen", 90));
			System.out.println(Request.queryAreaBBox("Nordrhein-Westfalen", 90));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		System.setProperty("org.geotools.referencing.forceXY", "true");
		/*System.out.println("--- formatBoundingBoxTest() ---");
		formatBoundingBoxTest();
		System.out.println("--- formatSearchAreaTest() ---");
		formatSearchAreaTest();
		System.out.println("--- formatElementsTest() ---");
		formatElementsTest();
		System.out.println("--- buildQueryTest() ---");
		buildQueryTest();*/
		// System.out.println("--- sendRequestTest() ---");
		// sendRequestTest(Area.bbox);
		
		System.out.println("--- queryAreaBBoxTest() ---");
		queryAreaBBoxTest();
	}
}
