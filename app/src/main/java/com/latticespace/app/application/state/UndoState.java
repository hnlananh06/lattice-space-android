package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class UndoState {
    private final long token;
    private final long expiresAt;
    private final List<String> originalOrder;
    private final Set<String> removedIds;
    private final Set<String> touchedIds;
    public UndoState(long token, long expiresAt, List<String> originalOrder, Set<String> removedIds, Set<String> touchedIds) {
        this.token = token;
        this.expiresAt = expiresAt;
        this.originalOrder = ModelChecks.list(originalOrder);
        this.removedIds = ModelChecks.set(removedIds);
        this.touchedIds = ModelChecks.set(touchedIds);
        ModelChecks.require(token>0,"Undo token");
    }
    public long getToken() { return token; }
    public long getExpiresAt() { return expiresAt; }
    public List<String> getOriginalOrder() { return originalOrder; }
    public Set<String> getRemovedIds() { return removedIds; }
    public Set<String> getTouchedIds() { return touchedIds; }
public UndoState touch(String id){Set<String> next=new LinkedHashSet<>(touchedIds);next.add(id);return new UndoState(token,expiresAt,originalOrder,removedIds,next);}
}
