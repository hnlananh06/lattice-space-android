package com.latticespace.app.application.projection;
import java.util.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.service.*;
/** Instance-scoped memoization. Keys contain only the dependencies of each projection. */
public final class StateProjection {
 private final AvailabilityResolver availability=new AvailabilityResolver();
 private final DiscoveryEngine engine=new DiscoveryEngine();
 private static final class Cache {EventData data;Set<String> selected;Map<String,RegistrationStatus> registrations;String query;FilterCriteria filters;DiscoveryResult result;}
 private final Cache appliedCache=new Cache(),draftCache=new Cache();
 private static final class ListCache {EventData data;Collection<String> ids;List<Place> result;}
 private final ListCache selectedCache=new ListCache(),favoriteCache=new ListCache(),registeredCache=new ListCache();
 private Map<String,RegistrationStatus> lastRegistrations;
 private Set<String> lastRegisteredIds;
 public MapVisualState visual(EventUiState s,String id){Place p=s.getEventData().getFloorPlan().getPlacesById().get(id);if(!p.getCapabilities().isRegistrable())return MapVisualState.NOT_APPLICABLE;if(s.getVisitor().status(id)==RegistrationStatus.REGISTERED)return MapVisualState.REGISTERED;if(availability.resolve(p,s.getVisitor().status(id))==AvailabilityStatus.UNAVAILABLE)return MapVisualState.UNAVAILABLE;return s.getVisitor().getSelectedIds().contains(id)?MapVisualState.SELECTED:MapVisualState.AVAILABLE;}
 public boolean matches(EventUiState s,Place p,FilterCriteria f){if(!f.getZoneIds().isEmpty()&&!f.getZoneIds().contains(p.getZoneId()))return false;if(!f.getTypes().isEmpty()&&!f.getTypes().contains(p.getType()))return false;if(f.getStatuses().isEmpty())return true;MapVisualState v=visual(s,p.getId());for(FilterStatus status:f.getStatuses()){if(status==FilterStatus.SELECTED&&s.getVisitor().getSelectedIds().contains(p.getId()))return true;if(status!=FilterStatus.SELECTED&&v.name().equals(status.name()))return true;}return false;}
 public DiscoveryResult discover(EventUiState s,boolean draft){
  FilterCriteria f=draft&&s.getDiscovery().getDraftFilters()!=null?s.getDiscovery().getDraftFilters():s.getDiscovery().getAppliedFilters();String q=s.getDiscovery().getAppliedQuery();Cache c=draft?draftCache:appliedCache;
  if(c.data==s.getEventData()&&Objects.equals(c.selected,s.getVisitor().getSelectedIds())&&Objects.equals(c.registrations,s.getVisitor().getRegistrationStatusById())&&Objects.equals(c.query,q)&&Objects.equals(c.filters,f)&&c.result!=null)return c.result;
  List<String> ranked=s.getEventData()==null?Collections.emptyList():engine.find(s.getEventData(),q,p->matches(s,p,f));c.data=s.getEventData();c.selected=s.getVisitor().getSelectedIds();c.registrations=s.getVisitor().getRegistrationStatusById();c.query=q;c.filters=f;c.result=new DiscoveryResult(new LinkedHashSet<>(ranked),ranked);return c.result;
 }
 public List<Place> selected(EventUiState s){return places(s,s.getVisitor().getSelectedIds(),selectedCache);}
 public List<Place> favorites(EventUiState s){return places(s,s.getVisitor().getFavoriteIds(),favoriteCache);}
 public Set<String> registeredIds(EventUiState s){
  Map<String,RegistrationStatus> statuses=s.getVisitor().getRegistrationStatusById();
  if(lastRegisteredIds!=null&&Objects.equals(lastRegistrations,statuses))return lastRegisteredIds;
  Set<String> ids=new LinkedHashSet<>();for(Map.Entry<String,RegistrationStatus> e:statuses.entrySet())if(e.getValue()==RegistrationStatus.REGISTERED)ids.add(e.getKey());lastRegistrations=statuses;lastRegisteredIds=Collections.unmodifiableSet(ids);return lastRegisteredIds;
 }
 public List<Place> registered(EventUiState s){return places(s,registeredIds(s),registeredCache);}
 private List<Place> places(EventUiState s,Collection<String> ids,ListCache cache){
  if(cache.result!=null&&cache.data==s.getEventData()&&orderedEquals(cache.ids,ids))return cache.result;
  List<Place> result=new ArrayList<>();if(s.getEventData()!=null)for(String id:ids)result.add(s.getEventData().getFloorPlan().getPlacesById().get(id));cache.data=s.getEventData();cache.ids=ids;cache.result=Collections.unmodifiableList(result);return cache.result;
 }
 private static boolean orderedEquals(Collection<String> left,Collection<String> right){if(left==right)return true;if(left==null||left.size()!=right.size())return false;Iterator<String> a=left.iterator(),b=right.iterator();while(a.hasNext())if(!a.next().equals(b.next()))return false;return true;}
 public Integer remainingSlots(EventUiState s,String id){return availability.remainingSlots(s.getEventData().getFloorPlan().getPlacesById().get(id),s.getVisitor().status(id));}
 public AvailabilityStatus availability(EventUiState s,String id){return availability.resolve(s.getEventData().getFloorPlan().getPlacesById().get(id),s.getVisitor().status(id));}
}
