from fastapi import FastAPI, Body, HTTPException
import osmnx as ox
from osmnx._errors import InsufficientResponseError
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
    area: float
    places: List[str] | dict = None
    network_type: Optional[str] = None
    consolidate: Optional[int] = 1
    orientation_entropy_min_length: Optional[float] = 0

network_types = {"all", "all_public", "bike", "drive", "drive_service", "walk"}

def get_street_graph(req: StreetRequest):
    if req.places == None or len(req.places) == 0:
        raise ValueError("Could not get street graph: No places specified.")

    # Getting the graph either by place or by bbox might include unwanted data.
    # Getting by polygon (intersection of both) instead.
    places_gdf = ox.geocoder.geocode_to_gdf(req.places)

    if places_gdf.empty:
        raise HTTPException(status_code=404, detail="Places not found")

    places_poly = places_gdf.geometry.union_all()

    bbox_poly = box(req.min_lon, req.min_lat, req.max_lon, req.max_lat)
    inter_poly = places_poly.intersection(bbox_poly)

    if inter_poly.is_empty:
        # raise HTTPException(status_code=404, detail="Bounding box and places do not match")
        return None

    try:
        G = ox.graph.graph_from_polygon(
            inter_poly,
            network_type=req.network_type if req.network_type in network_types else "all",
            truncate_by_edge=True
        )
    except ValueError as e:
        if "Found no graph nodes" in str(e):
            print("Could not get street graph: Found no graph nodes in queried area.")
            raise HTTPException(status_code=404, detail="Found no graph nodes in queried area")
        raise HTTPException(status_code=404, detail="Unknown value error")
    except InsufficientResponseError:
        raise HTTPException(status_code=404, detail="Insufficient map data in queried area")
    return G

@app.post("/stats")
async def getStreetStats(req: StreetRequest = Body(...)) -> dict:
    if req == None:
        raise HTTPException(status_code=422, detail="Missing request data")
    G = get_street_graph(req)
    if not G:
        return dict()

    G_proj = ox.project_graph(G)

    if req.consolidate == 1:
        print("Before:", G_proj.number_of_nodes())
        G_proj = ox.simplification.consolidate_intersections(G_proj, dead_ends=True)
        print("After: ", G_proj.number_of_nodes())
        # Note: Needs a projected graph since tolerance is in meters
        # Default tolerance of 10 previously consolidated all nodes to one...

    if G_proj.number_of_edges() < 1:
        return dict()

    stats = ox.stats.basic_stats(G_proj, area=req.area if req.area else None)

    # Note: Logs warned that undirected graphs should be used for bearing.
    # Using a directed graph can count two-way streets double and distort stats.
    G_undi = ox.convert.to_undirected(G)
    G_undi = ox.bearing.add_edge_bearings(G_undi)
    stats["orientation_entropy"] = ox.bearing.orientation_entropy(
        G_undi, weight="length", min_length=req.orientation_entropy_min_length
    )
    return stats

@app.get("/")
def root():
    return {"message": "OSMnx API is running"}
