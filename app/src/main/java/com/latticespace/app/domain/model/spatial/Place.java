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

public final class Place  {
    private final String id;
    private final String code;
    private final PlaceType type;
    private final PlaceSubtype subtype;
    private final String zoneId;
    private final String displayName;
    private final String shortName;
    private final PlaceGeometry geometry;
    private final WorldPoint labelAnchor;
    private final WorldPoint focusAnchor;
    private final PlaceCapabilities capabilities;
    private final PlaceDetails details;
    private final RegistrationConfig registrationConfig;
    private final List<String> accessPointIds;
    private final BoothClass boothClass;
    public Place(String id, String code, PlaceType type, PlaceSubtype subtype, String zoneId, String displayName, String shortName, PlaceGeometry geometry, WorldPoint labelAnchor, WorldPoint focusAnchor, PlaceCapabilities capabilities, PlaceDetails details, RegistrationConfig registrationConfig, List<String> accessPointIds, BoothClass boothClass) {
        this.id = ModelChecks.id(id,"plc");
        this.code = ModelChecks.text(code);
        this.type = ModelChecks.present(type,"type");
        this.subtype = ModelChecks.present(subtype,"subtype");
        this.zoneId = ModelChecks.id(zoneId,"zone");
        this.displayName = ModelChecks.text(displayName);
        this.shortName = ModelChecks.text(shortName);
        this.geometry = ModelChecks.present(geometry,"geometry");
        this.labelAnchor = ModelChecks.present(labelAnchor,"labelAnchor");
        this.focusAnchor = ModelChecks.present(focusAnchor,"focusAnchor");
        this.capabilities = ModelChecks.present(capabilities,"capabilities");
        this.details = ModelChecks.present(details,"details");
        this.registrationConfig = registrationConfig;
        this.accessPointIds = ModelChecks.list(accessPointIds);
        this.boothClass = boothClass;
ModelChecks.require(code.matches("([ABCD][0-9]{3}|[HMLS][0-9]{2})"),"Invalid place code");
String allowed= type==PlaceType.BOOTH?"EXHIBITION_BOOTH":type==PlaceType.CONFERENCE?"CONFERENCE_HALL FORUM":type==PlaceType.MEETING?"MEETING_ROOM B2B_MEETING_AREA":type==PlaceType.DEMONSTRATION?"LIVE_LAB DEMO_AREA":"ENTRANCE EXIT INFORMATION_DESK REGISTRATION_DESK RESTROOM LOUNGE DINING_AREA";
ModelChecks.require(Arrays.asList(allowed.split(" ")).contains(subtype.name()),"Type/subtype mismatch");
ModelChecks.require((type==PlaceType.BOOTH)==(boothClass!=null),"BoothClass mismatch");
ModelChecks.require(capabilities.isRegistrable()==(registrationConfig!=null)&&!(type==PlaceType.FACILITY&&capabilities.isRegistrable()),"Registration capability mismatch");
ModelChecks.require(!(geometry instanceof Polygon)||((Polygon)geometry).getHoles().isEmpty(),"Place polygon cannot have holes");
for(String access:accessPointIds)ModelChecks.id(access,"ent");ModelChecks.require(new HashSet<>(accessPointIds).size()==accessPointIds.size()&&(!capabilities.isNavigable()||!accessPointIds.isEmpty()),"Invalid access IDs");
    }
    public String getId() { return id; }
    public String getCode() { return code; }
    public PlaceType getType() { return type; }
    public PlaceSubtype getSubtype() { return subtype; }
    public String getZoneId() { return zoneId; }
    public String getDisplayName() { return displayName; }
    public String getShortName() { return shortName; }
    public PlaceGeometry getGeometry() { return geometry; }
    public WorldPoint getLabelAnchor() { return labelAnchor; }
    public WorldPoint getFocusAnchor() { return focusAnchor; }
    public PlaceCapabilities getCapabilities() { return capabilities; }
    public PlaceDetails getDetails() { return details; }
    public RegistrationConfig getRegistrationConfig() { return registrationConfig; }
    public List<String> getAccessPointIds() { return accessPointIds; }
    public BoothClass getBoothClass() { return boothClass; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Place value=(Place)other;return (( Place) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
