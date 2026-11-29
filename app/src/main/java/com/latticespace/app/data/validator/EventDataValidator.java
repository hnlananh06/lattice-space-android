package com.latticespace.app.data.validator;

import java.util.*;
import java.time.*;
import java.util.function.Function;
import com.google.gson.*;
import com.latticespace.app.data.dto.DatasetDto.*;
import com.latticespace.app.data.source.StrictJson;
import com.latticespace.app.data.mapper.GeometryMapper;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.registration.RegistrationConfig;
import com.latticespace.app.domain.model.place.OpeningHours;
import com.latticespace.app.domain.repository.*;

/** Structural and semantic validation before aggregate publication. Stateless and offline. */
public final class EventDataValidator {
    public static final List<String> FILES = Collections.unmodifiableList(Arrays.asList(
            "event.json", "floor-plan.json", "place-details.json", "navigation-graph.json", "dataset-manifest.json"));
    private static final Gson GSON = new Gson();
    private static void require(boolean ok,String file,String field,String id,String reason) throws DataLoadException {
        if(!ok)throw new DataLoadException(DataErrorCode.INVALID_DATA,file,field,id,reason);
    }
    private static <T> Map<String,T> index(List<T> values,Function<T,String> identity,String file,String path,Set<String> ids) throws DataLoadException {
        Map<String,T> result=new LinkedHashMap<>();
        for(T value:values){String id=identity.apply(value);if(result.put(id,value)!=null||!ids.add(id))throw new DataLoadException(DataErrorCode.INVALID_DATA,file,path,id,"Duplicate global ID");}return result;
    }
    public ValidatedDataset validate(Map<String,byte[]> bytes) throws DataLoadException {
        Map<String,JsonObject> docs=new LinkedHashMap<>();
        for(String file:FILES){
            byte[] raw=bytes.get(file);if(raw==null)throw new DataLoadException(DataErrorCode.IO,file,"$",null,"Missing payload");
            JsonObject value=StrictJson.parse(raw,file);
            JsonElement version=value.get("schemaVersion");
            if(version!=null&&version.isJsonPrimitive()&&version.getAsJsonPrimitive().isString()&&!"1.0.0".equals(version.getAsString()))throw new DataLoadException(DataErrorCode.SCHEMA_VERSION,file,"$.schemaVersion",null,"Unsupported schema version");
            SchemaContract.validate(file,value);docs.put(file,value);
        }
        final EventDto event;final FloorPlanDto floor;final PlaceDetailsDto business;final NavigationGraphDto graph;final DatasetManifestDto manifest;
        try {
            event=GSON.fromJson(docs.get("event.json"),EventDto.class);floor=GSON.fromJson(docs.get("floor-plan.json"),FloorPlanDto.class);business=GSON.fromJson(docs.get("place-details.json"),PlaceDetailsDto.class);graph=GSON.fromJson(docs.get("navigation-graph.json"),NavigationGraphDto.class);manifest=GSON.fromJson(docs.get("dataset-manifest.json"),DatasetManifestDto.class);
        } catch(JsonParseException e){throw new DataLoadException(DataErrorCode.INVALID_DATA,"dataset-manifest.json","$",null,e.getMessage());}
        if(!"RUNTIME_MOCK".equals(manifest.status))throw new DataLoadException(DataErrorCode.INVALID_DATA,"dataset-manifest.json","$.status",null,"Runtime rejects design-only fixtures");
        if(!BaselineContract.BASELINE_SHA256.equals(manifest.baselineSha256)||!BaselineContract.SOURCE_SHA256.equals(manifest.sourcePdfSha256))throw new DataLoadException(DataErrorCode.INTEGRITY_MISMATCH,"dataset-manifest.json","$.baselineSha256",null,"Unapproved baseline/source provenance");
        for(Map.Entry<String,String> row:manifest.fileSha256.entrySet())if(!CanonicalSpatial.sha(bytes.get(row.getKey())).equals(row.getValue()))throw new DataLoadException(DataErrorCode.INTEGRITY_MISMATCH,row.getKey(),"$",null,"Payload SHA-256 differs from manifest");
        for(HeaderDto header:new HeaderDto[]{event,floor,business,graph})if(!manifest.datasetId.equals(header.datasetId)||!manifest.revision.equals(header.revision))throw new DataLoadException(DataErrorCode.INTEGRITY_MISMATCH,"dataset-manifest.json","$.revision",null,"Dataset ID/revision must agree across all files");
        require(event.id.equals(manifest.datasetId)&&floor.id.equals(graph.floorId),"event.json","$.id",event.id,"Dataset/floor identity mismatch");
        Set<String> ids=new HashSet<>();ids.add(event.id);ids.add(floor.id);
        Map<String,PlaceDto> places=index(floor.places,p->p.id,"floor-plan.json","$.places",ids);
        Map<String,ZoneDto> zones=index(floor.zones,p->p.id,"floor-plan.json","$.zones",ids);
        index(floor.zoneRegions,p->p.id,"floor-plan.json","$.zoneRegions",ids);index(floor.walkways,p->p.id,"floor-plan.json","$.walkways",ids);index(floor.obstacles,p->p.id,"floor-plan.json","$.obstacles",ids);index(floor.walls,p->p.id,"floor-plan.json","$.walls",ids);
        Map<String,DetailsDto> details=index(business.details,p->p.placeId,"place-details.json","$.details",new HashSet<>());
        Map<String,ExhibitorDto> exhibitors=index(business.exhibitors,p->p.id,"place-details.json","$.exhibitors",ids);
        Map<String,NodeDto> nodes=index(graph.nodes,p->p.id,"navigation-graph.json","$.nodes",ids);
        index(graph.edges,p->p.id,"navigation-graph.json","$.edges",ids);
        Map<String,AccessDto> access=index(graph.accessPoints,p->p.id,"navigation-graph.json","$.accessPoints",ids);
        require(places.keySet().equals(details.keySet()),"place-details.json","$.details",null,"Exactly one detail record per Place required");
        for(PlaceDto p:floor.places){
            ZoneDto zone=zones.get(p.zoneId);require(zone!=null&&p.code.startsWith(zone.code),"floor-plan.json","$.places.zoneId",p.id,"Unknown/mismatching zone");
            DetailsDto d=details.get(p.id);require(d.exhibitorId==null||exhibitors.containsKey(d.exhibitorId),"place-details.json","$.details.exhibitorId",p.id,"Missing exhibitor");
            require(p.capabilities.registrable==(d.registrationConfig!=null),"place-details.json","$.details.registrationConfig",p.id,"Registration/capability mismatch");
            try {
                ModelChecks.asset(d.imageAssetPath);if(d.openingHours!=null)new OpeningHours(LocalTime.parse(d.openingHours.opensAt),LocalTime.parse(d.openingHours.closesAt));
                if(d.registrationConfig!=null){RegistrationDto c=d.registrationConfig;new RegistrationConfig(c.registrationOpen,c.totalCapacity,c.initialAvailableSlots,c.unavailableReason);}
            }catch(IllegalArgumentException|DateTimeException e){throw new DataLoadException(DataErrorCode.INVALID_DATA,"place-details.json","$.details",p.id,e.getMessage());}
            geometry(p.geometry,"floor-plan.json","$.places.geometry",p.id);
            for(String aid:p.accessPointIds){AccessDto a=access.get(aid);require(a!=null&&a.placeId.equals(p.id),"floor-plan.json","$.places.accessPointIds",p.id,"Missing/mismatching access");}
        }
        geometry(floor.boundary,"floor-plan.json","$.boundary",null);geometry(floor.walkableArea,"floor-plan.json","$.walkableArea",null);
        for(RegionDto r:floor.zoneRegions){require(zones.containsKey(r.zoneId),"floor-plan.json","$.zoneRegions.zoneId",r.id,"Missing region zone");geometry(r.geometry,"floor-plan.json","$.zoneRegions.geometry",r.id);}
        for(WalkwayDto v:floor.walkways)geometry(v.geometry,"floor-plan.json","$.walkways.geometry",v.id);
        for(ObstacleDto v:floor.obstacles)geometry(v.geometry,"floor-plan.json","$.obstacles.geometry",v.id);
        for(WallDto v:floor.walls)geometry(v.centerline,"floor-plan.json","$.walls.centerline",v.id);
        for(EdgeDto e:graph.edges){
            NodeDto a=nodes.get(e.fromNodeId),b=nodes.get(e.toNodeId);require(a!=null&&b!=null&&!e.fromNodeId.equals(e.toNodeId),"navigation-graph.json","$.edges",e.id,"Missing node/self-loop");Polyline line=(Polyline)geometry(e.geometry,"navigation-graph.json","$.edges.geometry",e.id);
            require(Math.abs(line.length()-e.weight)<=1e-6&&GeometryMath.distance(GeometryMapper.point(a.point),line.getPoints().get(0))<=1e-6&&GeometryMath.distance(GeometryMapper.point(b.point),line.getPoints().get(line.getPoints().size()-1))<=1e-6,"navigation-graph.json","$.edges.geometry/weight",e.id,"Edge weight/endpoints differ from geometry");
        }
        for(AccessDto a:graph.accessPoints){
            PlaceDto p=places.get(a.placeId);NodeDto node=nodes.get(a.accessNodeId);require(p!=null&&node!=null&&p.accessPointIds.contains(a.id)&&ids.add(a.connectorId),"navigation-graph.json","$.accessPoints",a.id,"Broken/orphan access or duplicate connector ID");
            Polyline line=(Polyline)geometry(a.connector,"navigation-graph.json","$.accessPoints.connector",a.id);
            require(Math.abs(a.length-line.length())<=1e-6&&GeometryMath.distance(GeometryMapper.point(a.point),line.getPoints().get(0))<=1e-6&&GeometryMath.distance(GeometryMapper.point(node.point),line.getPoints().get(line.getPoints().size()-1))<=1e-6,"navigation-graph.json","$.accessPoints.connector",a.id,"Connector geometry/length mismatch");
        }
        Map<String,Integer> counts=new LinkedHashMap<>();counts.put("places",floor.places.size());counts.put("zones",floor.zones.size());counts.put("zoneRegions",floor.zoneRegions.size());counts.put("walkways",floor.walkways.size());counts.put("nodes",graph.nodes.size());counts.put("edges",graph.edges.size());counts.put("accessPoints",graph.accessPoints.size());require(counts.equals(manifest.counts),"dataset-manifest.json","$.counts",null,"Manifest count mismatch");
        try {require(!LocalDate.parse(event.endDate).isBefore(LocalDate.parse(event.startDate)),"event.json","$.endDate",event.id,"Invalid event date order");ZoneId.of(event.timeZoneId);ModelChecks.asset(event.bannerAssetPath);ModelChecks.website(event.websiteUrl);}
        catch(IllegalArgumentException|DateTimeException e){throw new DataLoadException(DataErrorCode.INVALID_DATA,"event.json","$",event.id,e.getMessage());}
        for(int i=0;i<business.exhibitors.size();i++){
            ExhibitorDto e=business.exhibitors.get(i);
            try{ModelChecks.asset(e.logoAssetPath);}catch(IllegalArgumentException error){throw new DataLoadException(DataErrorCode.INVALID_DATA,"place-details.json","$.exhibitors["+i+"].logoAssetPath",e.id,error.getMessage());}
            try{ModelChecks.website(e.websiteUrl);}catch(IllegalArgumentException error){throw new DataLoadException(DataErrorCode.INVALID_DATA,"place-details.json","$.exhibitors["+i+"].websiteUrl",e.id,error.getMessage());}
        }
        // Complete spatial fingerprint additionally protects IDs, topology, winding, holes,
        // graph connectivity/clearance and accepted names; no Boolean geometry in runtime.
        String expectedSpatial="1.0.1".equals(manifest.revision)?BaselineContract.SPATIAL_SHA256:"1.0.2".equals(manifest.revision)?BaselineContract.LAYOUT_V2_SHA256:"1.0.3".equals(manifest.revision)?BaselineContract.LAYOUT_V3_SHA256:BaselineContract.LAYOUT_REVISION.equals(manifest.revision)?BaselineContract.LAYOUT_SHA256:null;
        if(expectedSpatial==null||!expectedSpatial.equals(CanonicalSpatial.fingerprint(docs.get("floor-plan.json"),docs.get("navigation-graph.json"))))throw new DataLoadException(DataErrorCode.INTEGRITY_MISMATCH,"floor-plan.json/navigation-graph.json","$",null,"Spatial structure differs from the approved revision contract");
        return new ValidatedDataset(docs);
    }
    private static Geometry geometry(GeometryDto dto,String file,String field,String id) throws DataLoadException {
        try{return GeometryMapper.geometry(dto);}catch(IllegalArgumentException e){throw new DataLoadException(DataErrorCode.INVALID_DATA,file,field,id,e.getMessage());}
    }
}
