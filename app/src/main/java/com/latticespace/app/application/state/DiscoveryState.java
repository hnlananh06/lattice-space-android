package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class DiscoveryState {
    private final String queryText;
    private final String appliedQuery;
    private final FilterCriteria appliedFilters;
    private final FilterCriteria draftFilters;
    public DiscoveryState(String queryText, String appliedQuery, FilterCriteria appliedFilters, FilterCriteria draftFilters) {
        this.queryText = queryText;
        this.appliedQuery = appliedQuery;
        this.appliedFilters = appliedFilters;
        this.draftFilters = draftFilters;
        ModelChecks.present(queryText,"query");ModelChecks.present(appliedQuery,"applied query");ModelChecks.present(appliedFilters,"filters");
    }
    public String getQueryText() { return queryText; }
    public String getAppliedQuery() { return appliedQuery; }
    public FilterCriteria getAppliedFilters() { return appliedFilters; }
    public FilterCriteria getDraftFilters() { return draftFilters; }
public static DiscoveryState empty(){return new DiscoveryState("","",FilterCriteria.empty(),null);}
}
