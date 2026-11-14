from fastapi import FastAPI, Body
import osmnx as ox
from networkx import MultiDiGraph
from shapely.geometry import box

from typing import List, Tuple, Optional
from pydantic import BaseModel

ox.settings.log_console = True
ox.settings.overpass_url = "http://overpass.api/api"
ox.settings.overpass_rate_limit = False

app = FastAPI(title="OSMnx API")

class StreetRequest(BaseModel):
    min_lon: float
    min_lat: float
    max_lon: float
    max_lat: float
    places: List[str] = None
    network_type: Optional[str] = None
    consolidate: Optional[int] = 1

network_types = {"all", "all_public", "bike", "drive", "drive_service", "walk"}

def get_street_graph(req: StreetRequest):
    if req.places == None or len(req.places) == 0:
        raise ValueError("Could not get street graph: No places specified.")
    
    # Getting the graph either by place or by bbox might include unwanted data.
    # Getting by polygon (intersection of both) instead.
    places_gdf = ox.geocoder.geocode_to_gdf(req.places)
    places_poly = places_gdf.geometry.union_all()

    bbox_poly = box(req.min_lon, req.min_lat, req.max_lon, req.max_lat)
    inter_poly = places_poly.intersection(bbox_poly)

    if inter_poly.is_empty:
        raise ValueError("Could not get street graph: Bounding box and places do not match.")

    G = ox.graph.graph_from_polygon(
        inter_poly,
        network_type=req.network_type if req.network_type in network_types else "all",
    )
    
    return G

@app.post("/stats")
async def getStreetStats(req: StreetRequest = Body(...)) -> dict:
    if req == None:
        return None
    G = get_street_graph(req)
    if req.consolidate == 1:
        ox.simplification.consolidate_intersections(G)
    return ox.stats.basic_stats(G)

@app.get("/")
def root():
    return {"message": "OSMnx API is running"}
