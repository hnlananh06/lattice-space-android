package com.latticespace.app.t11;
import java.nio.file.*;
import com.latticespace.app.data.repository.MockEventRepository;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.spatial.Place;
public final class TestData {
 private static EventData data;
 public static synchronized EventData data() {try{if(data==null){Path p=Paths.get(System.getProperty("user.dir"));while(!Files.exists(p.resolve("settings.gradle")))p=p.getParent();final Path root=p;data=new MockEventRepository(n->Files.readAllBytes(root.resolve("app/src/main/assets/data/"+n))).load();}return data;}catch(Exception e){throw new AssertionError(e);}}
 public static Place open(){return data().getFloorPlan().getPlacesById().values().stream().filter(p->p.getRegistrationConfig()!=null&&p.getRegistrationConfig().isRegistrationOpen()&&p.getRegistrationConfig().getInitialAvailableSlots()>0).findFirst().get();}
 public static Place one(){return data().getFloorPlan().getPlacesById().values().stream().filter(p->p.getRegistrationConfig()!=null&&p.getRegistrationConfig().isRegistrationOpen()&&p.getRegistrationConfig().getInitialAvailableSlots()==1).findFirst().get();}
 public static Place facility(){return data().getFloorPlan().getPlacesById().values().stream().filter(p->!p.getCapabilities().isRegistrable()).findFirst().get();}
 public static com.latticespace.app.domain.model.navigation.RouteResult controlledResult(com.latticespace.app.domain.model.navigation.RouteRequest request){
  com.latticespace.app.domain.model.navigation.AccessPoint from=data().getNavigationGraph().getAccessPointsById().get(data().getFloorPlan().getPlacesById().get(request.getOriginId()).getAccessPointIds().get(0)),to=data().getNavigationGraph().getAccessPointsById().get(data().getFloorPlan().getPlacesById().get(request.getOrderedStopIds().get(0)).getAccessPointIds().get(0));
  com.latticespace.app.domain.model.geometry.Polyline line=new com.latticespace.app.domain.model.geometry.Polyline(java.util.Arrays.asList(from.getPoint(),to.getPoint()));
  com.latticespace.app.domain.model.navigation.RouteLeg leg=new com.latticespace.app.domain.model.navigation.RouteLeg(request.getOriginId(),request.getOrderedStopIds().get(0),from.getId(),to.getId(),java.util.Collections.emptyList(),line,line.length());
  return new com.latticespace.app.domain.model.navigation.RouteResult(request,java.util.Arrays.asList(from.getId(),to.getId()),java.util.Collections.singletonList(leg),line,line.length(),true);
 }
}
