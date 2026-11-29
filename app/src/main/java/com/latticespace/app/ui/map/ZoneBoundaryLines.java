package com.latticespace.app.ui.map;
import java.util.*;
import com.latticespace.app.domain.model.geometry.WorldPoint;
/** Dataset-preparation helper: split shared edges at junctions and give each segment one owner. */
public final class ZoneBoundaryLines {
 private static final double EPS=0.0001;
 private ZoneBoundaryLines(){}
 public static final class Edge {
  public final String owner;public final WorldPoint a,b;
  public Edge(String owner,WorldPoint a,WorldPoint b){this.owner=owner;this.a=a;this.b=b;}
 }
 private static String key(WorldPoint p){return Math.round(p.getX()/EPS)+","+Math.round(p.getY()/EPS);}
 private static String key(Edge e){String a=key(e.a),b=key(e.b);return a.compareTo(b)<=0?a+":"+b:b+":"+a;}
 private static void splitAt(Edge edge,WorldPoint point,TreeSet<Double> cuts){
  double dx=edge.b.getX()-edge.a.getX(),dy=edge.b.getY()-edge.a.getY(),len2=dx*dx+dy*dy;
  double px=point.getX()-edge.a.getX(),py=point.getY()-edge.a.getY();
  if(Math.abs(px*dy-py*dx)>EPS*Math.sqrt(len2))return;
  double t=(px*dx+py*dy)/len2;if(t>0&&t<1)cuts.add(t);
 }
 private static WorldPoint at(Edge e,double t){return new WorldPoint(e.a.getX()+(e.b.getX()-e.a.getX())*t,e.a.getY()+(e.b.getY()-e.a.getY())*t);}
 public static List<Edge> unique(List<Edge> input){
  List<Edge> sorted=new ArrayList<>(input);sorted.sort(Comparator.comparing((Edge e)->e.owner).thenComparing(ZoneBoundaryLines::key));
  Map<String,Edge> result=new TreeMap<>();
  for(Edge e:sorted){
   if(Math.hypot(e.b.getX()-e.a.getX(),e.b.getY()-e.a.getY())<EPS)continue;
   TreeSet<Double> cuts=new TreeSet<>(Arrays.asList(0.0,1.0));
   for(Edge other:sorted){splitAt(e,other.a,cuts);splitAt(e,other.b,cuts);}
   Double previous=null;for(double t:cuts){if(previous!=null){Edge part=new Edge(e.owner,at(e,previous),at(e,t));if(Math.hypot(part.b.getX()-part.a.getX(),part.b.getY()-part.a.getY())>=EPS)result.putIfAbsent(key(part),part);}previous=t;}
  }
  return new ArrayList<>(result.values());
 }
 /** Join adjacent segments to retain continuous dashes; never bridge separate components. */
 public static List<List<WorldPoint>> chains(List<Edge> edges){
  Map<String,List<Integer>> incident=new TreeMap<>();
  for(int i=0;i<edges.size();i++){Edge e=edges.get(i);incident.computeIfAbsent(key(e.a),k->new ArrayList<>()).add(i);incident.computeIfAbsent(key(e.b),k->new ArrayList<>()).add(i);}
  boolean[] used=new boolean[edges.size()];List<List<WorldPoint>> result=new ArrayList<>();
  List<String> starts=new ArrayList<>();for(String k:incident.keySet())if(incident.get(k).size()!=2)starts.add(k);starts.addAll(incident.keySet());
  for(String start:starts)for(int first:incident.get(start)){
   if(used[first])continue;List<WorldPoint> line=new ArrayList<>();String current=start;int index=first;
   while(index>=0){Edge e=edges.get(index);used[index]=true;WorldPoint a=key(e.a).equals(current)?e.a:e.b,b=key(e.a).equals(current)?e.b:e.a;if(line.isEmpty())line.add(a);line.add(b);current=key(b);index=-1;
    if(current.equals(start)||incident.get(current).size()!=2)break;
    for(int next:incident.get(current))if(!used[next]){index=next;break;}
   }
   result.add(line);
  }
  return result;
 }
}
