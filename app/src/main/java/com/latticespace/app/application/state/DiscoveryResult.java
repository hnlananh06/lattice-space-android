package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class DiscoveryResult {
    private final Set<String> matchedIds;
    private final List<String> rankedIds;
    public DiscoveryResult(Set<String> matchedIds, List<String> rankedIds) {
        this.matchedIds = ModelChecks.set(matchedIds);
        this.rankedIds = ModelChecks.list(rankedIds);
        ModelChecks.require(new LinkedHashSet<>(rankedIds).equals(matchedIds)&&rankedIds.size()==matchedIds.size(),"Discovery IDs mismatch");
    }
    public Set<String> getMatchedIds() { return matchedIds; }
    public List<String> getRankedIds() { return rankedIds; }
public int getCount(){return matchedIds.size();}
}
