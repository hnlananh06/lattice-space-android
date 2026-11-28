package com.latticespace.app.domain.model.place;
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

public final class OpeningHours  {
    private final LocalTime opensAt;
    private final LocalTime closesAt;
    public OpeningHours(LocalTime opensAt, LocalTime closesAt) {
        this.opensAt = ModelChecks.present(opensAt,"opensAt");
        this.closesAt = ModelChecks.present(closesAt,"closesAt");
ModelChecks.require(closesAt.isAfter(opensAt),"Closing time must follow opening time");
    }
    public LocalTime getOpensAt() { return opensAt; }
    public LocalTime getClosesAt() { return closesAt; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;OpeningHours value=(OpeningHours)other;return Objects.equals(opensAt, value.opensAt) && Objects.equals(closesAt, value.closesAt); }
    @Override public int hashCode() { return Objects.hash(opensAt, closesAt); }

}
