package business.Features;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;

import business.Geo.BoundingBox;
import business.OSMnx.Request;
import business.OSMnx.Request.NetworkType;

public class Street {
	public static StreetEntry getStreetEntry(BoundingBox bbox,
			List<String> places) throws IOException {
		StreetEntry entry = Request.handleResponse(Request
				.sendRequest(bbox, places, NetworkType.drive, 90));
		return entry;
	}
}
