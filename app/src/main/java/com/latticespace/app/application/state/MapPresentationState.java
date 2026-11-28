package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class MapPresentationState {
    private final MapDisplayMode displayMode;
    private final boolean pureMap;
    public MapPresentationState(MapDisplayMode displayMode, boolean pureMap) {
        this.displayMode = displayMode;
        this.pureMap = pureMap;
        ModelChecks.present(displayMode,"mode");
    }
    public MapDisplayMode getDisplayMode() { return displayMode; }
    public boolean isPureMap() { return pureMap; }

}
