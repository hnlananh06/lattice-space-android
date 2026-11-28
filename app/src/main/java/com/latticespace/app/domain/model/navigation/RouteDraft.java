package com.latticespace.app.domain.model.navigation;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class RouteDraft {
    private final String originId;
    private final List<String> orderedStopIds;
    public RouteDraft(String originId, List<String> orderedStopIds) {
        this.originId = originId;
        this.orderedStopIds = ModelChecks.list(orderedStopIds);
        if(originId!=null)ModelChecks.id(originId,"plc");for(String id:orderedStopIds)ModelChecks.id(id,"plc");ModelChecks.require(new HashSet<>(orderedStopIds).size()==orderedStopIds.size(),"Duplicate stop");ModelChecks.require(originId==null||!orderedStopIds.contains(originId),"Origin also stop");
    }
    public String getOriginId() { return originId; }
    public List<String> getOrderedStopIds() { return orderedStopIds; }
public static RouteDraft empty(){return new RouteDraft(null,Collections.emptyList());}
}
