package com.latticespace.app.t19;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.ui.map.ZoneBoundaryLines;
import com.latticespace.app.ui.map.ZoneBoundaryLines.Edge;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import com.latticespace.app.t11.TestData;
public class ZoneBoundaryLinesTest {
 private Edge edge(String z,double ax,double ay,double bx,double by){return new Edge(z,new WorldPoint(ax,ay),new WorldPoint(bx,by));}
 private double length(List<Edge> edges){double n=0;for(Edge e:edges)n+=Math.hypot(e.a.getX()-e.b.getX(),e.a.getY()-e.b.getY());return n;}
 @Test public void reversedSharedEdgeDrawsOnceWithStableOwner(){List<Edge> e=ZoneBoundaryLines.unique(Arrays.asList(edge("zone_b",10,0,0,0),edge("zone_a",0,0,10,0)));assertEquals(1,e.size());assertEquals("zone_a",e.get(0).owner);assertEquals(10,length(e),1e-6);}
 @Test public void partialSharedEdgeKeepsUnsharedEnds(){List<Edge> e=ZoneBoundaryLines.unique(Arrays.asList(edge("zone_b",6,0,2,0),edge("zone_a",0,0,10,0)));assertEquals(3,e.size());assertEquals(10,length(e),1e-6);}
 @Test public void separateParallelEdgesAreNeverCollapsed(){List<Edge> e=ZoneBoundaryLines.unique(Arrays.asList(edge("zone_m",0,0,10,0),edge("zone_d",0,1,10,1)));assertEquals(2,e.size());assertEquals(20,length(e),1e-6);}
 @Test public void diagonalDuplicateAndTJunctionKeepTheirTopology(){List<Edge> e=ZoneBoundaryLines.unique(Arrays.asList(edge("zone_a",0,0,4,4),edge("zone_b",3,3,1,1),edge("zone_c",2,2,2,4)));assertEquals(4*Math.sqrt(2)+2,length(e),1e-6);}
 @Test public void joiningEdgesNeverBridgesDisconnectedParts(){List<Edge> edges=ZoneBoundaryLines.unique(Arrays.asList(edge("zone_m",0,0,1,0),edge("zone_m",1,0,2,0),edge("zone_m",10,0,11,0)));List<List<WorldPoint>> chains=ZoneBoundaryLines.chains(edges);assertEquals(2,chains.size());double n=0;for(List<WorldPoint> c:chains)for(int i=1;i<c.size();i++)n+=Math.hypot(c.get(i).getX()-c.get(i-1).getX(),c.get(i).getY()-c.get(i-1).getY());assertEquals(3,n,1e-6);}
 @Test public void hOwnsTheWholeHallBlockAndSurroundingStrip(){double a=TestData.data().getFloorPlan().getRegions().stream().filter(r->r.getZoneId().equals("zone_h")).mapToDouble(r->r.getGeometry().area()).sum();assertEquals(47.25*23.4,a,1e-6);}
}
