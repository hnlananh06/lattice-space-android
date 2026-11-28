package com.latticespace.app.domain.model.spatial;
import java.util.*;
import java.time.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.exhibitor.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;

public final class FloorPlan  {
    private final String id;
    private final CoordinateSystem coordinateSystem;
    private final Polygon boundary;
    private final Map<String,Zone> zonesById;
    private final List<ZoneRegion> regions;
    private final Map<String,Place> placesById;
    private final List<Walkway> walkways;
    private final List<Obstacle> obstacles;
    private final List<Wall> walls;
    private final Polygon walkableArea;
    public FloorPlan(String id, CoordinateSystem coordinateSystem, Polygon boundary, Map<String,Zone> zonesById, List<ZoneRegion> regions, Map<String,Place> placesById, List<Walkway> walkways, List<Obstacle> obstacles, List<Wall> walls, Polygon walkableArea) {
        this.id = ModelChecks.id(id,"flr");
        this.coordinateSystem = ModelChecks.present(coordinateSystem,"coordinateSystem");
        this.boundary = ModelChecks.present(boundary,"boundary");
        this.zonesById = ModelChecks.map(zonesById);
        this.regions = ModelChecks.list(regions);
        this.placesById = ModelChecks.map(placesById);
        this.walkways = ModelChecks.list(walkways);
        this.obstacles = ModelChecks.list(obstacles);
        this.walls = ModelChecks.list(walls);
        this.walkableArea = ModelChecks.present(walkableArea,"walkableArea");
Set<String> ids=new HashSet<>(),codes=new HashSet<>();for(Map.Entry<String,Zone> row:this.zonesById.entrySet())ModelChecks.require(row.getKey().equals(row.getValue().getId())&&ids.add(row.getKey()),"Zone index mismatch");
for(ZoneRegion r:this.regions)ModelChecks.require(this.zonesById.containsKey(r.getZoneId())&&ids.add(r.getId()),"Invalid region reference/ID");
for(Map.Entry<String,Place> row:this.placesById.entrySet()){Place p=row.getValue();Zone z=this.zonesById.get(p.getZoneId());ModelChecks.require(row.getKey().equals(p.getId())&&ids.add(p.getId())&&codes.add(p.getCode())&&z!=null&&p.getCode().startsWith(z.getCode()),"Invalid place index/zone/code");}
for(Walkway v:this.walkways)ModelChecks.require(ids.add(v.getId()),"Duplicate walkway ID");for(Obstacle v:this.obstacles)ModelChecks.require(ids.add(v.getId()),"Duplicate obstacle ID");for(Wall v:this.walls)ModelChecks.require(ids.add(v.getId()),"Duplicate wall ID");
    }
    public String getId() { return id; }
    public CoordinateSystem getCoordinateSystem() { return coordinateSystem; }
    public Polygon getBoundary() { return boundary; }
    public Map<String,Zone> getZonesById() { return zonesById; }
    public List<ZoneRegion> getRegions() { return regions; }
    public Map<String,Place> getPlacesById() { return placesById; }
    public List<Walkway> getWalkways() { return walkways; }
    public List<Obstacle> getObstacles() { return obstacles; }
    public List<Wall> getWalls() { return walls; }
    public Polygon getWalkableArea() { return walkableArea; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;FloorPlan value=(FloorPlan)other;return (( FloorPlan) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
