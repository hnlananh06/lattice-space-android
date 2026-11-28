package com.latticespace.app.domain.model.exhibitor;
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

public final class ExhibitorProfile  {
    private final String id;
    private final String name;
    private final String industry;
    private final String description;
    private final String logoAssetPath;
    private final String websiteUrl;
    public ExhibitorProfile(String id, String name, String industry, String description, String logoAssetPath, String websiteUrl) {
        this.id = ModelChecks.id(id,"exh");
        this.name = ModelChecks.text(name);
        this.industry = ModelChecks.text(industry);
        this.description = ModelChecks.text(description);
        this.logoAssetPath = ModelChecks.asset(logoAssetPath);
        this.websiteUrl = ModelChecks.website(websiteUrl);

    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getIndustry() { return industry; }
    public String getDescription() { return description; }
    public String getLogoAssetPath() { return logoAssetPath; }
    public String getWebsiteUrl() { return websiteUrl; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;ExhibitorProfile value=(ExhibitorProfile)other;return (( ExhibitorProfile) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
