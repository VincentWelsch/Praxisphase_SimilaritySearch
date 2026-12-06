package business.Features;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

import business.Geo.UserBoundingBox;
import business.OSMnx.Request;
import business.OSMnx.Request.NetworkType;

public class Street {
	public static StreetEntry getStreetEntry(UserBoundingBox bbox,
			String places, NetworkType networkType)
					throws IOException, InterruptedException,
					ExecutionException {
		StreetEntry entry = Request.handleResponse(Request
				.sendRequest(bbox, places, networkType, 90));
		return entry;
	}
}
