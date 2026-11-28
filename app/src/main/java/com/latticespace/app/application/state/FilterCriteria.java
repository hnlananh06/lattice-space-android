package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class FilterCriteria {
    private final Set<String> zoneIds;
    private final Set<PlaceType> types;
    private final Set<FilterStatus> statuses;
    public FilterCriteria(Set<String> zoneIds, Set<PlaceType> types, Set<FilterStatus> statuses) {
        this.zoneIds = ModelChecks.set(zoneIds);
        this.types = ModelChecks.set(types);
        this.statuses = ModelChecks.set(statuses);
        for(String id:zoneIds)ModelChecks.id(id,"zone");
    }
    public Set<String> getZoneIds() { return zoneIds; }
    public Set<PlaceType> getTypes() { return types; }
    public Set<FilterStatus> getStatuses() { return statuses; }
public static FilterCriteria empty(){return new FilterCriteria(Collections.emptySet(),Collections.emptySet(),Collections.emptySet());}
 @Override public boolean equals(Object o){if(!(o instanceof FilterCriteria))return false;FilterCriteria f=(FilterCriteria)o;return zoneIds.equals(f.zoneIds)&&types.equals(f.types)&&statuses.equals(f.statuses);}
 @Override public int hashCode(){return Objects.hash(zoneIds,types,statuses);}
}
