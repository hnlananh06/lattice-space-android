package com.latticespace.app.data.mapper;

import java.util.*;
import java.time.*;
import com.latticespace.app.data.dto.DatasetDto.*;
import com.latticespace.app.data.validator.ValidatedDataset;
import com.latticespace.app.domain.model.event.*;
import com.latticespace.app.domain.model.exhibitor.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.*;

/** Explicit mapping of a validated snapshot; domain constructors provide a second boundary. */
public final class EventDataMapper {
    public EventData map(ValidatedDataset validated) throws DataLoadException {
        EventDto e=validated.dto("event.json",EventDto.class);FloorPlanDto f=validated.dto("floor-plan.json",FloorPlanDto.class);PlaceDetailsDto b=validated.dto("place-details.json",PlaceDetailsDto.class);NavigationGraphDto g=validated.dto("navigation-graph.json",NavigationGraphDto.class);DatasetManifestDto m=validated.dto("dataset-manifest.json",DatasetManifestDto.class);
        try {
            Map<String,DetailsDto> business=new LinkedHashMap<>();for(DetailsDto d:b.details)business.put(d.placeId,d);
            Map<String,Zone> zones=new LinkedHashMap<>();for(ZoneDto z:f.zones)zones.put(z.id,new Zone(z.id,z.code,z.displayName,z.overviewColor));
            Map<String,Place> places=new LinkedHashMap<>();for(PlaceDto p:f.places){
                DetailsDto d=business.get(p.id);OpeningHours hours=d.openingHours==null?null:new OpeningHours(LocalTime.parse(d.openingHours.opensAt),LocalTime.parse(d.openingHours.closesAt));
                PlaceDetails details=new PlaceDetails(d.description,d.exhibitorId,d.imageAssetPath,d.tags,hours);RegistrationDto c=d.registrationConfig;RegistrationConfig config=c==null?null:new RegistrationConfig(c.registrationOpen,c.totalCapacity,c.initialAvailableSlots,c.unavailableReason);
                CapabilitiesDto cap=p.capabilities;PlaceCapabilities capabilities=new PlaceCapabilities(cap.searchable,cap.selectable,cap.favoritable,cap.registrable,cap.navigable);
                Place place=new Place(p.id,p.code,PlaceType.valueOf(p.type),PlaceSubtype.valueOf(p.subtype),p.zoneId,p.displayName,p.shortName,(PlaceGeometry)GeometryMapper.geometry(p.geometry),GeometryMapper.point(p.labelAnchor),GeometryMapper.point(p.focusAnchor),capabilities,details,config,p.accessPointIds,p.boothClass==null?null:BoothClass.valueOf(p.boothClass));places.put(place.getId(),place);
            }
            List<ZoneRegion> regions=new ArrayList<>();for(RegionDto r:f.zoneRegions)regions.add(new ZoneRegion(r.id,r.zoneId,(Polygon)GeometryMapper.geometry(r.geometry)));
            List<Walkway> walkways=new ArrayList<>();for(WalkwayDto w:f.walkways)walkways.add(new Walkway(w.id,WalkwayType.valueOf(w.type),w.width,(AreaGeometry)GeometryMapper.geometry(w.geometry)));
            List<Obstacle> obstacles=new ArrayList<>();for(ObstacleDto o:f.obstacles)obstacles.add(new Obstacle(o.id,ObstacleType.valueOf(o.type),(AreaGeometry)GeometryMapper.geometry(o.geometry)));
            List<Wall> walls=new ArrayList<>();for(WallDto w:f.walls)walls.add(new Wall(w.id,(Polyline)GeometryMapper.geometry(w.centerline),w.thickness));
            CoordinateSystemDto cs=f.coordinateSystem;CoordinateSystem coordinate=new CoordinateSystem(cs.type,cs.origin,cs.xDirection,cs.yDirection,cs.unit,cs.scaleMode,cs.precision,cs.width,cs.height);
            FloorPlan floor=new FloorPlan(f.id,coordinate,(Polygon)GeometryMapper.geometry(f.boundary),zones,regions,places,walkways,obstacles,walls,(Polygon)GeometryMapper.geometry(f.walkableArea));
            Map<String,GraphNode> nodes=new LinkedHashMap<>();for(NodeDto n:g.nodes){Set<NodeRole> roles=EnumSet.noneOf(NodeRole.class);for(String role:n.roles)roles.add(NodeRole.valueOf(role));nodes.put(n.id,new GraphNode(n.id,GeometryMapper.point(n.point),roles));}
            Map<String,GraphEdge> edges=new LinkedHashMap<>();for(EdgeDto d:g.edges)edges.put(d.id,new GraphEdge(d.id,d.fromNodeId,d.toNodeId,WalkwayType.valueOf(d.type),(Polyline)GeometryMapper.geometry(d.geometry),d.weight,d.bidirectional));
            Map<String,AccessPoint> access=new LinkedHashMap<>();for(AccessDto d:g.accessPoints)access.put(d.id,new AccessPoint(d.id,d.placeId,GeometryMapper.point(d.point),d.accessNodeId,d.connectorId,(Polyline)GeometryMapper.geometry(d.connector),d.length));
            NavigationGraph graph=new NavigationGraph(g.floorId,nodes,edges,access);
            Map<String,ExhibitorProfile> exhibitors=new LinkedHashMap<>();for(ExhibitorDto d:b.exhibitors)exhibitors.put(d.id,new ExhibitorProfile(d.id,d.name,d.industry,d.description,d.logoAssetPath,d.websiteUrl));
            Event event=new Event(e.id,e.name,e.description,e.organizerName,e.venueName,e.venueAddress,LocalDate.parse(e.startDate),LocalDate.parse(e.endDate),e.timeZoneId,e.bannerAssetPath,e.websiteUrl,e.mock);
            DatasetMetadata metadata=new DatasetMetadata(m.schemaVersion,m.datasetId,m.revision,m.baselineSha256,m.sourcePdfSha256,m.fileSha256,m.counts);
            return new EventData(metadata,event,floor,exhibitors,graph);
        }catch(IllegalArgumentException|DateTimeException error){throw new DataLoadException(DataErrorCode.INVALID_DATA,"dataset-manifest.json","$",null,error.getMessage());}
    }
}
