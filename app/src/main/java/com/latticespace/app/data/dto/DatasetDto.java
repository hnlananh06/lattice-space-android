package com.latticespace.app.data.dto;
import java.util.*;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
/** Mutable transport objects; validated before mapping, never exposed to UI. */
public final class DatasetDto {
 private DatasetDto() {}
 public static class HeaderDto { @SerializedName("schemaVersion") public String schemaVersion; @SerializedName("datasetId") public String datasetId; @SerializedName("revision") public String revision; }
 public static final class GeometryDto {
  @SerializedName("type") public String type;
  @SerializedName("x") public Double x;
  @SerializedName("y") public Double y;
  @SerializedName("width") public Double width;
  @SerializedName("height") public Double height;
  @SerializedName("outerRing") public List<PointDto> outerRing;
  @SerializedName("holes") public List<List<PointDto>> holes;
  @SerializedName("point") public PointDto point;
  @SerializedName("points") public List<PointDto> points;
 }
 public static final class PointDto {
  @SerializedName("x") public Double x;
  @SerializedName("y") public Double y;
 }
 public static final class CapabilitiesDto {
  @SerializedName("searchable") public Boolean searchable;
  @SerializedName("selectable") public Boolean selectable;
  @SerializedName("favoritable") public Boolean favoritable;
  @SerializedName("registrable") public Boolean registrable;
  @SerializedName("navigable") public Boolean navigable;
 }
 public static final class PlaceDto {
  @SerializedName("id") public String id;
  @SerializedName("code") public String code;
  @SerializedName("type") public String type;
  @SerializedName("subtype") public String subtype;
  @SerializedName("zoneId") public String zoneId;
  @SerializedName("displayName") public String displayName;
  @SerializedName("shortName") public String shortName;
  @SerializedName("geometry") public GeometryDto geometry;
  @SerializedName("labelAnchor") public PointDto labelAnchor;
  @SerializedName("focusAnchor") public PointDto focusAnchor;
  @SerializedName("capabilities") public CapabilitiesDto capabilities;
  @SerializedName("accessPointIds") public List<String> accessPointIds;
  @SerializedName("boothClass") public String boothClass;
 }
 public static final class ZoneDto {
  @SerializedName("id") public String id;
  @SerializedName("code") public String code;
  @SerializedName("displayName") public String displayName;
  @SerializedName("overviewColor") public String overviewColor;
 }
 public static final class RegionDto {
  @SerializedName("id") public String id;
  @SerializedName("zoneId") public String zoneId;
  @SerializedName("geometry") public GeometryDto geometry;
 }
 public static final class WalkwayDto {
  @SerializedName("id") public String id;
  @SerializedName("type") public String type;
  @SerializedName("width") public Double width;
  @SerializedName("geometry") public GeometryDto geometry;
 }
 public static final class ObstacleDto {
  @SerializedName("id") public String id;
  @SerializedName("type") public String type;
  @SerializedName("geometry") public GeometryDto geometry;
 }
 public static final class WallDto {
  @SerializedName("id") public String id;
  @SerializedName("centerline") public GeometryDto centerline;
  @SerializedName("thickness") public Double thickness;
 }
 public static final class RegistrationDto {
  @SerializedName("registrationOpen") public Boolean registrationOpen;
  @SerializedName("totalCapacity") public Integer totalCapacity;
  @SerializedName("initialAvailableSlots") public Integer initialAvailableSlots;
  @SerializedName("unavailableReason") public String unavailableReason;
 }
 public static final class OpeningHoursDto {
  @SerializedName("opensAt") public String opensAt;
  @SerializedName("closesAt") public String closesAt;
 }
 public static final class DetailsDto {
  @SerializedName("placeId") public String placeId;
  @SerializedName("description") public String description;
  @SerializedName("exhibitorId") public String exhibitorId;
  @SerializedName("imageAssetPath") public String imageAssetPath;
  @SerializedName("tags") public List<String> tags;
  @SerializedName("openingHours") public OpeningHoursDto openingHours;
  @SerializedName("registrationConfig") public RegistrationDto registrationConfig;
 }
 public static final class ExhibitorDto {
  @SerializedName("id") public String id;
  @SerializedName("name") public String name;
  @SerializedName("industry") public String industry;
  @SerializedName("description") public String description;
  @SerializedName("logoAssetPath") public String logoAssetPath;
  @SerializedName("websiteUrl") public String websiteUrl;
 }
 public static final class NodeDto {
  @SerializedName("id") public String id;
  @SerializedName("point") public PointDto point;
  @SerializedName("roles") public List<String> roles;
 }
 public static final class EdgeDto {
  @SerializedName("id") public String id;
  @SerializedName("fromNodeId") public String fromNodeId;
  @SerializedName("toNodeId") public String toNodeId;
  @SerializedName("type") public String type;
  @SerializedName("geometry") public GeometryDto geometry;
  @SerializedName("weight") public Double weight;
  @SerializedName("bidirectional") public Boolean bidirectional;
 }
 public static final class AccessDto {
  @SerializedName("id") public String id;
  @SerializedName("placeId") public String placeId;
  @SerializedName("point") public PointDto point;
  @SerializedName("accessNodeId") public String accessNodeId;
  @SerializedName("connectorId") public String connectorId;
  @SerializedName("connector") public GeometryDto connector;
  @SerializedName("length") public Double length;
 }
 public static final class CoordinateSystemDto {
  @SerializedName("type") public String type;
  @SerializedName("origin") public String origin;
  @SerializedName("xDirection") public String xDirection;
  @SerializedName("yDirection") public String yDirection;
  @SerializedName("unit") public String unit;
  @SerializedName("scaleMode") public String scaleMode;
  @SerializedName("precision") public Integer precision;
  @SerializedName("width") public Double width;
  @SerializedName("height") public Double height;
 }
 public static final class EventDto extends HeaderDto {
  @SerializedName("id") public String id;
  @SerializedName("name") public String name;
  @SerializedName("description") public String description;
  @SerializedName("organizerName") public String organizerName;
  @SerializedName("venueName") public String venueName;
  @SerializedName("venueAddress") public String venueAddress;
  @SerializedName("startDate") public String startDate;
  @SerializedName("endDate") public String endDate;
  @SerializedName("timeZoneId") public String timeZoneId;
  @SerializedName("bannerAssetPath") public String bannerAssetPath;
  @SerializedName("websiteUrl") public String websiteUrl;
  @SerializedName("mock") public Boolean mock;
 }
 public static final class FloorPlanDto extends HeaderDto {
  @SerializedName("id") public String id;
  @SerializedName("coordinateSystem") public CoordinateSystemDto coordinateSystem;
  @SerializedName("boundary") public GeometryDto boundary;
  @SerializedName("zones") public List<ZoneDto> zones;
  @SerializedName("zoneRegions") public List<RegionDto> zoneRegions;
  @SerializedName("places") public List<PlaceDto> places;
  @SerializedName("walkways") public List<WalkwayDto> walkways;
  @SerializedName("obstacles") public List<ObstacleDto> obstacles;
  @SerializedName("walls") public List<WallDto> walls;
  @SerializedName("walkableArea") public GeometryDto walkableArea;
 }
 public static final class PlaceDetailsDto extends HeaderDto {
  @SerializedName("details") public List<DetailsDto> details;
  @SerializedName("exhibitors") public List<ExhibitorDto> exhibitors;
 }
 public static final class NavigationGraphDto extends HeaderDto {
  @SerializedName("floorId") public String floorId;
  @SerializedName("nodes") public List<NodeDto> nodes;
  @SerializedName("edges") public List<EdgeDto> edges;
  @SerializedName("accessPoints") public List<AccessDto> accessPoints;
 }
 public static final class DatasetManifestDto extends HeaderDto {
  @SerializedName("status") public String status;
  @SerializedName("baselineSha256") public String baselineSha256;
  @SerializedName("sourcePdfSha256") public String sourcePdfSha256;
  @SerializedName("counts") public Map<String,Integer> counts;
  @SerializedName("fileSha256") public Map<String,String> fileSha256;
 }
}
