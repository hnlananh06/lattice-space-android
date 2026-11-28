package com.latticespace.app.data.mapper;
import java.util.*;
import com.latticespace.app.data.dto.DatasetDto.*;
import com.latticespace.app.domain.model.geometry.*;
/** Explicit shape conversion; constructors validate and normalize Y-down winding. */
public final class GeometryMapper {
 private GeometryMapper() {}
 public static WorldPoint point(PointDto p){return new WorldPoint(p.x,p.y);}
 private static List<WorldPoint> points(List<PointDto> values){List<WorldPoint> out=new ArrayList<>();for(PointDto p:values)out.add(point(p));return out;}
 public static Geometry geometry(GeometryDto g){switch(g.type){
  case "RECTANGLE":return new Rectangle(g.x,g.y,g.width,g.height);
  case "POINT":return new Point(point(g.point));
  case "POLYLINE":return new Polyline(points(g.points));
  case "POLYGON":List<List<WorldPoint>> holes=new ArrayList<>();for(List<PointDto> h:g.holes)holes.add(points(h));return new Polygon(points(g.outerRing),holes);
  default:throw new IllegalArgumentException("Unsupported geometry type");}}
}
