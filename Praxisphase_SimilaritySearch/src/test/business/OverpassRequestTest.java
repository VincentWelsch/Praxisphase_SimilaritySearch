package test.business;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

import business.CoordUtils;
import business.Overpass.OverpassRequest;
import business.Overpass.Element.Area;
import business.Overpass.Element.Type;

public class OverpassRequestTest {
	private static void formatBoundingBoxTest() {
		OverpassRequest request = new OverpassRequest();
		request.setBoundingBox(CoordUtils.getBoundingBoxDeg(0, 0, 1));
		System.out.println(request.formatBoundingBox());
	}
	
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
		
		System.out.println(request.buildQuery(30));
	}
	
	private static void sendRequestTest(Area which) {
		OverpassRequest request = new OverpassRequest();
		if (which == Area.geocode) {
			String[] searchArea = new String[] {"Solingen"};
			for (String area: searchArea) request.addSearchArea(area);
			request.addElement(Type.nwr, Area.geocode, "tourism", "museum");
		} else {
			request.setBoundingBox(CoordUtils.getBoundingBoxMeters(51.162639, 7.016780, 50));
			request.addElement(Type.way, Area.bbox, "highway");
		}
		try {
			System.out.println(OverpassRequest.sendRequest(
					request.buildQuery(90), 90).get().body());
		} catch (InterruptedException | ExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private static void queryAreaBBoxTest() {
		// String[] searchArea = {"Solingen", "Nordrhein-Westfalen"};
		String[] searchArea = {"Solingen"};
		try {
			System.out.println(CoordUtils
					.formatBoundingBox(OverpassRequest
							.queryAreaBBox(searchArea, 30)));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		System.out.println("--- formatBoundingBoxTest() ---");
		formatBoundingBoxTest();
		System.out.println("--- formatSearchAreaTest() ---");
		formatSearchAreaTest();
		System.out.println("--- formatElementsTest() ---");
		formatElementsTest();
		System.out.println("--- buildQueryTest() ---");
		buildQueryTest();
		// System.out.println("--- sendRequestTest() ---");
		// sendRequestTest(Area.bbox);
		
		// System.out.println("--- queryAreaBBoxTest() ---");
		// queryAreaBBoxTest();
	}
}
