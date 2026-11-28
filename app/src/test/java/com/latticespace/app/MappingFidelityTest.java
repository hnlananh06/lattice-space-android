package com.latticespace.app;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import com.google.gson.*;
import com.latticespace.app.data.repository.MockEventRepository;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.geometry.*;

/** Independent wire-to-domain fidelity over the actual reviewed dataset, not mocked DTOs. */
public class MappingFidelityTest {
    private Path data() {Path p=Paths.get(System.getProperty("user.dir"));while(!Files.exists(p.resolve("settings.gradle")))p=p.getParent();return p.resolve("app/src/main/assets/data");}
    private JsonObject raw(String name) throws Exception {return JsonParser.parseString(new String(Files.readAllBytes(data().resolve(name+".json")),StandardCharsets.UTF_8)).getAsJsonObject();}
    private EventData load() throws Exception {return new MockEventRepository(name->Files.readAllBytes(data().resolve(name))).load();}
    private WorldPoint point(JsonObject o){return new WorldPoint(o.get("x").getAsDouble(),o.get("y").getAsDouble());}
    private void pointEquals(JsonObject o,WorldPoint p){assertEquals(point(o),p);}
    private void ringEquals(JsonArray expected,List<WorldPoint> actual){
        List<WorldPoint> points=new ArrayList<>();for(JsonElement e:expected)points.add(point(e.getAsJsonObject()));assertEquals(points.size(),actual.size());
        boolean equal=false;for(int n=0;n<points.size();n++){List<WorldPoint> rotated=new ArrayList<>();for(int k=0;k<points.size();k++)rotated.add(points.get((n+k)%points.size()));if(rotated.equals(actual))equal=true;Collections.reverse(rotated);if(rotated.equals(actual))equal=true;}assertTrue("Directed boundary may normalize winding, never reorder geometry",equal);
    }
    private void geometryEquals(JsonObject raw,Geometry model){
        assertEquals(raw.get("type").getAsString(),model.getType().name());
        if(model instanceof Rectangle){Rectangle r=(Rectangle)model;assertEquals(raw.get("x").getAsDouble(),r.getX(),0);assertEquals(raw.get("y").getAsDouble(),r.getY(),0);assertEquals(raw.get("width").getAsDouble(),r.getWidth(),0);assertEquals(raw.get("height").getAsDouble(),r.getHeight(),0);}
        else if(model instanceof Point)pointEquals(raw.getAsJsonObject("point"),((Point)model).getPoint());
        else if(model instanceof Polygon){Polygon p=(Polygon)model;ringEquals(raw.getAsJsonArray("outerRing"),p.getOuterRing());JsonArray holes=raw.getAsJsonArray("holes");assertEquals(holes.size(),p.getHoles().size());for(int i=0;i<holes.size();i++)ringEquals(holes.get(i).getAsJsonArray(),p.getHoles().get(i));}
        else {List<WorldPoint> points=((Polyline)model).getPoints();JsonArray wire=raw.getAsJsonArray("points");assertEquals(wire.size(),points.size());for(int i=0;i<wire.size();i++)pointEquals(wire.get(i).getAsJsonObject(),points.get(i));}
    }
    @Test public void everyPlaceKeepsIdentityGeometryAnchorsAndBusinessJoin() throws Exception {
        EventData data=load();Map<String,JsonObject> details=new HashMap<>();for(JsonElement e:raw("place-details").getAsJsonArray("details")){JsonObject d=e.getAsJsonObject();details.put(d.get("placeId").getAsString(),d);}
        for(JsonElement e:raw("floor-plan").getAsJsonArray("places")){
            JsonObject wire=e.getAsJsonObject();Place p=data.getFloorPlan().getPlacesById().get(wire.get("id").getAsString());assertNotNull(p);
            assertEquals(wire.get("code").getAsString(),p.getCode());assertEquals(wire.get("zoneId").getAsString(),p.getZoneId());assertEquals(wire.get("type").getAsString(),p.getType().name());assertEquals(wire.get("subtype").getAsString(),p.getSubtype().name());assertEquals(wire.get("displayName").getAsString(),p.getDisplayName());assertEquals(wire.get("shortName").getAsString(),p.getShortName());
            geometryEquals(wire.getAsJsonObject("geometry"),p.getGeometry());pointEquals(wire.getAsJsonObject("labelAnchor"),p.getLabelAnchor());pointEquals(wire.getAsJsonObject("focusAnchor"),p.getFocusAnchor());
            JsonObject d=details.get(p.getId());assertEquals(d.get("description").getAsString(),p.getDetails().getDescription());assertEquals(d.getAsJsonArray("tags").size(),p.getDetails().getTags().size());
            if(d.get("registrationConfig").isJsonNull())assertNull(p.getRegistrationConfig());else {JsonObject c=d.getAsJsonObject("registrationConfig");assertEquals(c.get("initialAvailableSlots").getAsInt(),p.getRegistrationConfig().getInitialAvailableSlots());assertEquals(c.get("totalCapacity").getAsInt(),p.getRegistrationConfig().getTotalCapacity());assertEquals(c.get("registrationOpen").getAsBoolean(),p.getRegistrationConfig().isRegistrationOpen());}
        }
    }
    @Test public void spatialAreasGraphAndAccessReferencesSurviveMapping() throws Exception {
        EventData d=load();JsonObject floor=raw("floor-plan"),graph=raw("navigation-graph");geometryEquals(floor.getAsJsonObject("boundary"),d.getFloorPlan().getBoundary());geometryEquals(floor.getAsJsonObject("walkableArea"),d.getFloorPlan().getWalkableArea());
        for(int i=0;i<floor.getAsJsonArray("zoneRegions").size();i++)geometryEquals(floor.getAsJsonArray("zoneRegions").get(i).getAsJsonObject().getAsJsonObject("geometry"),d.getFloorPlan().getRegions().get(i).getGeometry());
        for(JsonElement e:graph.getAsJsonArray("edges")){JsonObject wire=e.getAsJsonObject();GraphEdge edge=d.getNavigationGraph().getEdgesById().get(wire.get("id").getAsString());assertEquals(wire.get("fromNodeId").getAsString(),edge.getFromNodeId());assertEquals(wire.get("toNodeId").getAsString(),edge.getToNodeId());assertEquals(wire.get("weight").getAsDouble(),edge.getWeight(),0);geometryEquals(wire.getAsJsonObject("geometry"),edge.getGeometry());}
        for(JsonElement e:graph.getAsJsonArray("accessPoints")){JsonObject wire=e.getAsJsonObject();AccessPoint a=d.getNavigationGraph().getAccessPointsById().get(wire.get("id").getAsString());assertEquals(wire.get("placeId").getAsString(),a.getPlaceId());assertEquals(wire.get("accessNodeId").getAsString(),a.getAccessNodeId());assertEquals(wire.get("connectorId").getAsString(),a.getConnectorId());assertEquals(wire.get("length").getAsDouble(),a.getLength(),0);pointEquals(wire.getAsJsonObject("point"),a.getPoint());geometryEquals(wire.getAsJsonObject("connector"),a.getConnector());}
    }
}
