package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class PendingConfirmation {
    private final long token;
    private final Kind kind;
    private final String placeId;
    public PendingConfirmation(long token, Kind kind, String placeId) {
        this.token = token;
        this.kind = kind;
        this.placeId = placeId;
        ModelChecks.require(token>0,"Token required");ModelChecks.present(kind,"kind");if(kind!=Kind.END_ROUTE)ModelChecks.id(placeId,"plc");
    }
    public long getToken() { return token; }
    public Kind getKind() { return kind; }
    public String getPlaceId() { return placeId; }
public enum Kind { REGISTER, CANCEL, END_ROUTE }
}
