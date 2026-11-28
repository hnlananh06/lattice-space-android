package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class UiFeedback {
    private final long id;
    private final FeedbackCode code;
    private final String placeId;
    private final Long undoToken;
    public UiFeedback(long id, FeedbackCode code, String placeId, Long undoToken) {
        this.id = id;
        this.code = code;
        this.placeId = placeId;
        this.undoToken = undoToken;
        ModelChecks.require(id>0,"Feedback ID");ModelChecks.present(code,"feedback code");
    }
    public long getId() { return id; }
    public FeedbackCode getCode() { return code; }
    public String getPlaceId() { return placeId; }
    public Long getUndoToken() { return undoToken; }

}
