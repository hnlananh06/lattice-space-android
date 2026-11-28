package com.latticespace.app.domain.model.registration;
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

public final class RegistrationConfig  {
    private final boolean registrationOpen;
    private final int totalCapacity;
    private final int initialAvailableSlots;
    private final String unavailableReason;
    public RegistrationConfig(boolean registrationOpen, int totalCapacity, int initialAvailableSlots, String unavailableReason) {
        this.registrationOpen = registrationOpen;
        this.totalCapacity = totalCapacity;
        this.initialAvailableSlots = initialAvailableSlots;
        this.unavailableReason = unavailableReason;
ModelChecks.require(totalCapacity>=0&&initialAvailableSlots>=0&&initialAvailableSlots<=totalCapacity,"Invalid capacity bounds");if(unavailableReason!=null)ModelChecks.text(unavailableReason);
    }
    public boolean isRegistrationOpen() { return registrationOpen; }
    public int getTotalCapacity() { return totalCapacity; }
    public int getInitialAvailableSlots() { return initialAvailableSlots; }
    public String getUnavailableReason() { return unavailableReason; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;RegistrationConfig value=(RegistrationConfig)other;return registrationOpen == value.registrationOpen && totalCapacity == value.totalCapacity && initialAvailableSlots == value.initialAvailableSlots && Objects.equals(unavailableReason, value.unavailableReason); }
    @Override public int hashCode() { return Objects.hash(registrationOpen, totalCapacity, initialAvailableSlots, unavailableReason); }

}
