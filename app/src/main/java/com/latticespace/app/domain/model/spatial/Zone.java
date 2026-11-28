package com.latticespace.app.domain.model.spatial;
import java.util.*;
import java.time.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.exhibitor.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;

public final class Zone  {
    private final String id;
    private final String code;
    private final String displayName;
    private final String overviewColor;
    public Zone(String id, String code, String displayName, String overviewColor) {
        this.id = ModelChecks.id(id,"zone");
        this.code = ModelChecks.text(code);
        this.displayName = ModelChecks.text(displayName);
        this.overviewColor = ModelChecks.text(overviewColor);
ModelChecks.require(code.matches("[ABCDHMLS]")&&overviewColor.matches("#[0-9a-fA-F]{6}"),"Invalid zone");
    }
    public String getId() { return id; }
    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
    public String getOverviewColor() { return overviewColor; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Zone value=(Zone)other;return (( Zone) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
