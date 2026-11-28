package com.latticespace.app.domain.model.event;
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

public final class Event  {
    private final String id;
    private final String name;
    private final String description;
    private final String organizerName;
    private final String venueName;
    private final String venueAddress;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String timeZoneId;
    private final String bannerAssetPath;
    private final String websiteUrl;
    private final boolean mock;
    public Event(String id, String name, String description, String organizerName, String venueName, String venueAddress, LocalDate startDate, LocalDate endDate, String timeZoneId, String bannerAssetPath, String websiteUrl, boolean mock) {
        this.id = ModelChecks.id(id,"evt");
        this.name = ModelChecks.text(name);
        this.description = ModelChecks.text(description);
        this.organizerName = ModelChecks.text(organizerName);
        this.venueName = ModelChecks.text(venueName);
        this.venueAddress = ModelChecks.text(venueAddress);
        this.startDate = ModelChecks.present(startDate,"startDate");
        this.endDate = ModelChecks.present(endDate,"endDate");
        this.timeZoneId = ModelChecks.text(timeZoneId);
        this.bannerAssetPath = ModelChecks.asset(bannerAssetPath);
        this.websiteUrl = ModelChecks.website(websiteUrl);
        this.mock = mock;
ModelChecks.require(!endDate.isBefore(startDate),"Invalid event dates");ZoneId.of(timeZoneId);ModelChecks.require(mock,"Runtime event must be mock");
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getOrganizerName() { return organizerName; }
    public String getVenueName() { return venueName; }
    public String getVenueAddress() { return venueAddress; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getTimeZoneId() { return timeZoneId; }
    public String getBannerAssetPath() { return bannerAssetPath; }
    public String getWebsiteUrl() { return websiteUrl; }
    public boolean isMock() { return mock; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Event value=(Event)other;return (( Event) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
