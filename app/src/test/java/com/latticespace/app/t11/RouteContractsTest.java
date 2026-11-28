package com.latticespace.app.t11;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.geometry.*;
public class RouteContractsTest {
 @Test public void draftIsOrderedAndUnique(){List<String> a=new ArrayList<>(Arrays.asList("plc_0002","plc_0003"));RouteDraft d=new RouteDraft("plc_0001",a);a.clear();assertEquals(2,d.getOrderedStopIds().size());assertThrows(UnsupportedOperationException.class,()->d.getOrderedStopIds().clear());assertThrows(IllegalArgumentException.class,()->new RouteDraft(null,Arrays.asList("plc_0002","plc_0002")));assertThrows(IllegalArgumentException.class,()->new RouteDraft("plc_0002",Arrays.asList("plc_0002")));}
 @Test public void requestRequiresExplicitOriginAndStop(){assertThrows(IllegalArgumentException.class,()->new RouteRequest(null,Collections.singletonList("plc_0002"),1,"1.0.1"));assertThrows(IllegalArgumentException.class,()->new RouteRequest("plc_0001",Collections.emptyList(),1,"1.0.1"));}
 @Test public void resultRejectsPartialOrWrongDistance(){RouteRequest q=new RouteRequest("plc_0001",Collections.singletonList("plc_0002"),1,"1.0.1");Polyline line=new Polyline(Arrays.asList(new WorldPoint(0,0),new WorldPoint(1,0)));RouteLeg leg=new RouteLeg("plc_0001","plc_0002","ent_0001","ent_0002",Collections.emptyList(),line,1);assertThrows(IllegalArgumentException.class,()->new RouteResult(q,Arrays.asList("ent_0001","ent_0002"),Collections.emptyList(),line,1,true));assertThrows(IllegalArgumentException.class,()->new RouteResult(q,Arrays.asList("ent_0001","ent_0002"),Arrays.asList(leg),line,2,true));assertEquals(1,new RouteResult(q,Arrays.asList("ent_0001","ent_0002"),Arrays.asList(leg),line,1,true).getTotalDistance(),0);}
}
