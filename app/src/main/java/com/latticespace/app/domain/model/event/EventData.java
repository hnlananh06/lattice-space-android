package com.latticespace.app.domain.model.event;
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

public final class EventData  {
    private final DatasetMetadata metadata;
    private final Event event;
    private final FloorPlan floorPlan;
    private final Map<String,ExhibitorProfile> exhibitorsById;
    private final NavigationGraph navigationGraph;
    public EventData(DatasetMetadata metadata, Event event, FloorPlan floorPlan, Map<String,ExhibitorProfile> exhibitorsById, NavigationGraph navigationGraph) {
        this.metadata = ModelChecks.present(metadata,"metadata");
        this.event = ModelChecks.present(event,"event");
        this.floorPlan = ModelChecks.present(floorPlan,"floorPlan");
        this.exhibitorsById = ModelChecks.map(exhibitorsById);
        this.navigationGraph = ModelChecks.present(navigationGraph,"navigationGraph");
ModelChecks.require(metadata.getDatasetId().equals(event.getId())&&navigationGraph.getFloorId().equals(floorPlan.getId()),"Aggregate dataset/floor mismatch");
Map<String,Integer> actualCounts=new LinkedHashMap<>();actualCounts.put("places",floorPlan.getPlacesById().size());actualCounts.put("zones",floorPlan.getZonesById().size());actualCounts.put("zoneRegions",floorPlan.getRegions().size());actualCounts.put("walkways",floorPlan.getWalkways().size());actualCounts.put("nodes",navigationGraph.getNodesById().size());actualCounts.put("edges",navigationGraph.getEdgesById().size());actualCounts.put("accessPoints",navigationGraph.getAccessPointsById().size());ModelChecks.require(actualCounts.equals(metadata.getCounts()),"Aggregate counts mismatch");
Set<String> allAccess=new HashSet<>();for(Place p:floorPlan.getPlacesById().values()){
 if(p.getDetails().getExhibitorId()!=null)ModelChecks.require(this.exhibitorsById.containsKey(p.getDetails().getExhibitorId()),"Missing exhibitor");
 for(String id:p.getAccessPointIds()){AccessPoint a=navigationGraph.getAccessPointsById().get(id);ModelChecks.require(a!=null&&a.getPlaceId().equals(p.getId())&&allAccess.add(id),"Access/place join mismatch");if(a.getLength()==0)ModelChecks.require(p.getGeometry() instanceof Point&&(p.getSubtype()==PlaceSubtype.ENTRANCE||p.getSubtype()==PlaceSubtype.EXIT)&&GeometryMath.distance(((Point)p.getGeometry()).getPoint(),a.getPoint())<=1e-6,"Zero connector only at coincident entrance/exit marker");}
}
ModelChecks.require(allAccess.equals(navigationGraph.getAccessPointsById().keySet()),"Orphan access point");for(Map.Entry<String,ExhibitorProfile> row:this.exhibitorsById.entrySet())ModelChecks.require(row.getKey().equals(row.getValue().getId()),"Exhibitor index mismatch");
    }
    public DatasetMetadata getMetadata() { return metadata; }
    public Event getEvent() { return event; }
    public FloorPlan getFloorPlan() { return floorPlan; }
    public Map<String,ExhibitorProfile> getExhibitorsById() { return exhibitorsById; }
    public NavigationGraph getNavigationGraph() { return navigationGraph; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;EventData value=(EventData)other;return Objects.equals(metadata, value.metadata) && Objects.equals(event, value.event) && Objects.equals(floorPlan, value.floorPlan) && Objects.equals(exhibitorsById, value.exhibitorsById) && Objects.equals(navigationGraph, value.navigationGraph); }
    @Override public int hashCode() { return Objects.hash(metadata, event, floorPlan, exhibitorsById, navigationGraph); }

}
