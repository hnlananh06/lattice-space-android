package com.latticespace.app;
import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;
import com.latticespace.app.domain.model.event.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.geometry.*;
public class MappingAndModelTest {
 @Test public void nullableUnavailableReasonIsPreservedForDerivedFallback() {assertNull(new RegistrationConfig(false,5,1,null).getUnavailableReason());assertNull(new RegistrationConfig(true,5,0,null).getUnavailableReason());}
 private Place place(PlaceGeometry geometry) {return new Place("plc_0001","A001",PlaceType.BOOTH,PlaceSubtype.EXHIBITION_BOOTH,"zone_a","Name","A001",geometry,new WorldPoint(1,1),new WorldPoint(1,1),new PlaceCapabilities(true,true,true,true,false),new PlaceDetails("Description",null,null,Collections.emptyList(),null),new RegistrationConfig(true,5,5,null),Collections.emptyList(),BoothClass.STANDARD);}
 @Test public void placePolygonMustNotHaveHoles() {
  Polygon poly=new Polygon(Arrays.asList(new WorldPoint(0,0),new WorldPoint(10,0),new WorldPoint(10,10),new WorldPoint(0,10)),Arrays.asList(Arrays.asList(new WorldPoint(2,2),new WorldPoint(2,3),new WorldPoint(3,3),new WorldPoint(3,2))));
  assertThrows(IllegalArgumentException.class,()->place(poly));
 }
 @Test public void entityIdentityAndPointValueEquality() {Place a=place(new Rectangle(0,0,2,2));Place b=place(new Rectangle(0,0,3,3));assertEquals(a,b);assertEquals(a.hashCode(),b.hashCode());assertNotEquals(new WorldPoint(1,2),new WorldPoint(2,1));}
 @Test public void holesAreNormalizedButNotFlattened() {List<WorldPoint> r=Arrays.asList(new WorldPoint(0,0),new WorldPoint(0,10),new WorldPoint(10,10),new WorldPoint(10,0));List<WorldPoint> h=Arrays.asList(new WorldPoint(2,2),new WorldPoint(3,2),new WorldPoint(3,3),new WorldPoint(2,3));Polygon p=new Polygon(r,Arrays.asList(h));assertTrue(GeometryMath.signedArea(p.getOuterRing())>0);assertTrue(GeometryMath.signedArea(p.getHoles().get(0))<0);assertEquals(99,p.area(),1e-8);}
 @Test public void overlappingHolesRejected() {List<WorldPoint> r=Arrays.asList(new WorldPoint(0,0),new WorldPoint(10,0),new WorldPoint(10,10),new WorldPoint(0,10));List<WorldPoint> h=Arrays.asList(new WorldPoint(2,2),new WorldPoint(3,2),new WorldPoint(3,3),new WorldPoint(2,3));assertThrows(IllegalArgumentException.class,()->new Polygon(r,Arrays.asList(h,h)));}
 @Test public void nodeRoleAndPolylineInputCopies() {Set<NodeRole> roles=EnumSet.of(NodeRole.ACCESS);GraphNode n=new GraphNode("nod_0001",new WorldPoint(0,0),roles);roles.clear();assertEquals(1,n.getRoles().size());assertThrows(UnsupportedOperationException.class,()->n.getRoles().clear());List<WorldPoint> points=new ArrayList<>(Arrays.asList(new WorldPoint(0,0),new WorldPoint(2,0)));Polyline line=new Polyline(points);points.clear();assertEquals(2,line.length(),0);assertThrows(UnsupportedOperationException.class,()->line.getPoints().clear());}
 @Test public void localAssetPathsAndHoursValidated() {assertThrows(IllegalArgumentException.class,()->new PlaceDetails("d",null,"../bad",Collections.emptyList(),null));assertThrows(IllegalArgumentException.class,()->new OpeningHours(java.time.LocalTime.NOON,java.time.LocalTime.NOON));}
 @Test public void duplicatePhysicalEdgeWithRedundantCollinearPointRejected() {
  Map<String,GraphNode> nodes=new LinkedHashMap<>();nodes.put("nod_0001",new GraphNode("nod_0001",new WorldPoint(0,0),EnumSet.of(NodeRole.ACCESS)));nodes.put("nod_0002",new GraphNode("nod_0002",new WorldPoint(2,0),EnumSet.of(NodeRole.ACCESS)));
  Map<String,GraphEdge> edges=new LinkedHashMap<>();edges.put("edg_0001",new GraphEdge("edg_0001","nod_0001","nod_0002",WalkwayType.MAIN_WALKWAY,new Polyline(Arrays.asList(new WorldPoint(0,0),new WorldPoint(2,0))),2,true));edges.put("edg_0002",new GraphEdge("edg_0002","nod_0001","nod_0002",WalkwayType.MAIN_WALKWAY,new Polyline(Arrays.asList(new WorldPoint(0,0),new WorldPoint(1,0),new WorldPoint(2,0))),2,true));
  assertThrows(IllegalArgumentException.class,()->new NavigationGraph("flr_0001",nodes,edges,Collections.emptyMap()));
 }
}
