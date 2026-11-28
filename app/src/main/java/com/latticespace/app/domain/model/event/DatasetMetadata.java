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

public final class DatasetMetadata  {
    private final String schemaVersion;
    private final String datasetId;
    private final String revision;
    private final String baselineSha256;
    private final String sourcePdfSha256;
    private final Map<String,String> fileSha256;
    private final Map<String,Integer> counts;
    public DatasetMetadata(String schemaVersion, String datasetId, String revision, String baselineSha256, String sourcePdfSha256, Map<String,String> fileSha256, Map<String,Integer> counts) {
        this.schemaVersion = ModelChecks.text(schemaVersion);
        this.datasetId = ModelChecks.text(datasetId);
        this.revision = ModelChecks.text(revision);
        this.baselineSha256 = ModelChecks.text(baselineSha256);
        this.sourcePdfSha256 = ModelChecks.text(sourcePdfSha256);
        this.fileSha256 = ModelChecks.map(fileSha256);
        this.counts = ModelChecks.map(counts);
ModelChecks.require("1.0.0".equals(schemaVersion)&&revision.matches("[0-9]+\\.[0-9]+\\.[0-9]+"),"Unsupported version");ModelChecks.id(datasetId,"evt");for(String h:new String[]{baselineSha256,sourcePdfSha256})ModelChecks.require(h.matches("[0-9a-f]{64}"),"Invalid SHA256");for(String h:fileSha256.values())ModelChecks.require(h.matches("[0-9a-f]{64}"),"Invalid payload hash");for(Integer c:counts.values())ModelChecks.require(c>=0,"Negative count");
    }
    public String getSchemaVersion() { return schemaVersion; }
    public String getDatasetId() { return datasetId; }
    public String getRevision() { return revision; }
    public String getBaselineSha256() { return baselineSha256; }
    public String getSourcePdfSha256() { return sourcePdfSha256; }
    public Map<String,String> getFileSha256() { return fileSha256; }
    public Map<String,Integer> getCounts() { return counts; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;DatasetMetadata value=(DatasetMetadata)other;return Objects.equals(schemaVersion, value.schemaVersion) && Objects.equals(datasetId, value.datasetId) && Objects.equals(revision, value.revision) && Objects.equals(baselineSha256, value.baselineSha256) && Objects.equals(sourcePdfSha256, value.sourcePdfSha256) && Objects.equals(fileSha256, value.fileSha256) && Objects.equals(counts, value.counts); }
    @Override public int hashCode() { return Objects.hash(schemaVersion, datasetId, revision, baselineSha256, sourcePdfSha256, fileSha256, counts); }

}
