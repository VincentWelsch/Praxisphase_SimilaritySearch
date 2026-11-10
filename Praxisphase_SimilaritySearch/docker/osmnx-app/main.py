from fastapi import FastAPI
import osmnx as ox

app = FastAPI(title="OSMnx API")

@app.get("/")
def root():
    return {"message": "OSMnx API is running"}

# TODO: Endpoints for street statistics