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

public final class PlaceDetails  {
    private final String description;
    private final String exhibitorId;
    private final String imageAssetPath;
    private final List<String> tags;
    private final OpeningHours openingHours;
    public PlaceDetails(String description, String exhibitorId, String imageAssetPath, List<String> tags, OpeningHours openingHours) {
        this.description = ModelChecks.text(description);
        this.exhibitorId = exhibitorId==null?null:ModelChecks.id(exhibitorId,"exh");
        this.imageAssetPath = ModelChecks.asset(imageAssetPath);
        this.tags = ModelChecks.list(tags);
        this.openingHours = openingHours;
for(String tag:tags)ModelChecks.text(tag);
    }
    public String getDescription() { return description; }
    public String getExhibitorId() { return exhibitorId; }
    public String getImageAssetPath() { return imageAssetPath; }
    public List<String> getTags() { return tags; }
    public OpeningHours getOpeningHours() { return openingHours; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;PlaceDetails value=(PlaceDetails)other;return Objects.equals(description, value.description) && Objects.equals(exhibitorId, value.exhibitorId) && Objects.equals(imageAssetPath, value.imageAssetPath) && Objects.equals(tags, value.tags) && Objects.equals(openingHours, value.openingHours); }
    @Override public int hashCode() { return Objects.hash(description, exhibitorId, imageAssetPath, tags, openingHours); }

}
