package com.latticespace.app.domain.model.navigation;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class RouteError {
    private final Code code;
    private final String message;
    public RouteError(Code code, String message) {
        this.code = code;
        this.message = message;
        ModelChecks.present(code,"code");ModelChecks.text(message);
    }
    public Code getCode() { return code; }
    public String getMessage() { return message; }
public enum Code { ORIGIN_REQUIRED, DESTINATION_REQUIRED, TOO_MANY_STOPS, INVALID_PLACE, ORIGIN_IS_DESTINATION, DUPLICATE_STOP, NOT_NAVIGABLE, NO_ACCESS_POINT, NO_PATH, INVALID_GRAPH, STALE_REQUEST }
}
