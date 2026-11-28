package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class MapViewportState {
    private final double relativeZoom;
    private final WorldPoint worldCenter;
    public MapViewportState(double relativeZoom, WorldPoint worldCenter) {
        this.relativeZoom = relativeZoom;
        this.worldCenter = worldCenter;
        ModelChecks.finite(relativeZoom);ModelChecks.require(relativeZoom>=0.8&&relativeZoom<=8,"Zoom outside bounds");ModelChecks.present(worldCenter,"world center");
    }
    public double getRelativeZoom() { return relativeZoom; }
    public WorldPoint getWorldCenter() { return worldCenter; }

}
