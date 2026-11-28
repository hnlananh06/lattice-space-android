package com.latticespace.app.ui.map;

import android.content.Context;
import android.graphics.*;
import android.util.TypedValue;
import androidx.core.content.res.ResourcesCompat;
import java.util.*;
import com.latticespace.app.R;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import com.latticespace.app.domain.model.geometry.Point;
import com.latticespace.app.domain.model.navigation.RouteResult;
import com.latticespace.app.domain.model.place.PlaceType;
import com.latticespace.app.domain.model.place.PlaceSubtype;
import com.latticespace.app.domain.model.spatial.Place;

/** Cached render preparation plus ordered Canvas layers. No business transition or allocation
 * of geometry/labels/collections in draw(). All state and viewport changes prepare first.
 */
public final class MapRenderer {
    private final GeometryCache geometry=new GeometryCache();
    private final StateProjection projection=new StateProjection();
    private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),stroke=new Paint(Paint.ANTI_ALIAS_FLAG),icon=new Paint(Paint.ANTI_ALIAS_FLAG),focus=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint[] text=new Paint[6];
    private final Paint.FontMetrics[] metrics=new Paint.FontMetrics[6];
    private final float[] lineHeights=new float[6];
    private final Map<String,LabelLayout.Size> textSizes=new HashMap<>();
    private final Map<String,Rect> zoneGlyphs=new HashMap<>();
    private final Path check=new Path(),heart=new Path(),routePath=new Path(),boundaryExclusions=new Path();
    private final Map<PlaceSubtype,Path> facilityIcons=new EnumMap<>(PlaceSubtype.class);
    private final Rect clip=new Rect(),contentViewport=new Rect();
    private double[] iconX=new double[0],iconY=new double[0],labelX=new double[0],labelY=new double[0];
    private final RectF marker=new RectF();
    private final float density,padding,gap;
    private final DashPathEffect markerDash,boundaryDash;
    private DashPathEffect worldDash;
    private EventUiState lastState;
    private DiscoveryResult lastDiscovery;
    private MapTransform transform;
    private RenderPolicy.Style[] styles=new RenderPolicy.Style[0];
    private Set<String> visibleFacilityIcons=Collections.emptySet();
    private LabelLayout.Placed[] labels=new LabelLayout.Placed[0];
    private final Map<String,Float> labelAlphas=new HashMap<>();
    private Set<String> routeIds=Collections.emptySet();
    private RouteResult route;
    private GeometryCache.PlaceEntry focused;
    private int width,height,lod,lastDrawnPlaces;
    private long lastResetCommand;
    private double left,top,right,bottom,worldMargin;
    private double lastRelativeZoom=Double.NaN;

    public MapRenderer(Context context){
        density=context.getResources().getDisplayMetrics().density;padding=context.getResources().getDimension(R.dimen.spacing_xxs);gap=padding;
        int[] fonts={R.font.plus_jakarta_sans_semibold,R.font.plus_jakarta_sans_semibold,R.font.plus_jakarta_sans_bold,R.font.plus_jakarta_sans_medium,R.font.plus_jakarta_sans_medium,R.font.plus_jakarta_sans_regular};
        float[] sizes={12,14,16,12,11,10};
        for(int i=0;i<text.length;i++){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);p.setTypeface(ResourcesCompat.getFont(context,fonts[i]));p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,sizes[i],context.getResources().getDisplayMetrics()));p.setColor(0xff14213d);p.setTextAlign(Paint.Align.CENTER);text[i]=p;metrics[i]=p.getFontMetrics();lineHeights[i]=metrics[i].descent-metrics[i].ascent;}
        stroke.setStyle(Paint.Style.STROKE);stroke.setStrokeJoin(Paint.Join.ROUND);icon.setStyle(Paint.Style.STROKE);icon.setStrokeCap(Paint.Cap.ROUND);icon.setStrokeJoin(Paint.Join.ROUND);focus.setStyle(Paint.Style.STROKE);focus.setColor(0xff14213d);
        check.moveTo(-0.35f,0);check.lineTo(-0.08f,0.28f);check.lineTo(0.38f,-0.3f);
        heart.moveTo(0,0.42f);heart.cubicTo(-0.8f,-0.05f,-0.45f,-0.7f,0,-0.26f);heart.cubicTo(0.45f,-0.7f,0.8f,-0.05f,0,0.42f);heart.close();
        createFacilityIcons();
        boundaryDash=new DashPathEffect(new float[]{4*density,3*density},0);
        markerDash=new DashPathEffect(new float[]{4*density,3*density},0);
    }

    /** Returns false for feedback, draft-only or other updates that do not change the visible map. */
    public boolean prepare(EventUiState state,MapTransform next,int width,int height){return prepare(state,next,width,height,new Rect(0,0,width,height));}
    public boolean prepare(EventUiState state,MapTransform next,int width,int height,Rect safeViewport){return prepare(state,next,width,height,safeViewport,state.getViewport().getRelativeZoom());}
    public boolean prepare(EventUiState state,MapTransform next,int width,int height,Rect safeViewport,double relativeZoom){
        DiscoveryResult discovery=projection.discover(state,false);
        MapTransform previousTransform=transform;int previousLod=lod;
        boolean dataChanged=geometry.ensure(state.getEventData());
        boolean sameVisitor=lastState!=null&&lastState.getVisitor().getSelectedIds().equals(state.getVisitor().getSelectedIds())&&lastState.getVisitor().getFavoriteIds().equals(state.getVisitor().getFavoriteIds())&&lastState.getVisitor().getRegistrationStatusById().equals(state.getVisitor().getRegistrationStatusById());
        long command=state.getViewportCommand()==null?0:state.getViewportCommand().getId();
        boolean reset=state.getViewportCommand()!=null&&(state.getViewportCommand().getKind()==ViewportCommand.Kind.RESET||state.getViewportCommand().getKind()==ViewportCommand.Kind.FIT_INITIAL)&&command!=lastResetCommand;
        boolean same=lastState!=null&&!dataChanged&&sameVisitor&&lastDiscovery==discovery&&transform==next&&this.width==width&&this.height==height&&contentViewport.equals(safeViewport)&&lastState.getPresentation().getDisplayMode()==state.getPresentation().getDisplayMode()&&Objects.equals(lastState.getSheet().getFocusedPlaceId(),state.getSheet().getFocusedPlaceId())&&lastState.getRoute().getActiveRoute()==state.getRoute().getActiveRoute()&&!reset;
        if(same&&Double.compare(lastRelativeZoom,relativeZoom)==0){lastState=state;return false;}
        boolean viewportChanged=transform!=next||this.width!=width||this.height!=height||!contentViewport.equals(safeViewport);
        transform=next;this.width=width;this.height=height;contentViewport.set(safeViewport);clip.set(safeViewport);
        double scale=next.getScale();com.latticespace.app.domain.model.geometry.BoundingBox visible=next.visibleWorldBounds(new com.latticespace.app.domain.model.geometry.BoundingBox(clip.left,clip.top,clip.right,clip.bottom));left=visible.getMinX();top=visible.getMinY();right=visible.getMaxX();bottom=visible.getMaxY();worldMargin=24*density/scale;
        if(viewportChanged||dataChanged){geometry.prepareScreen(next,clip);worldDash=new DashPathEffect(new float[]{(float)(4*density/scale),(float)(3*density/scale)},0);}
        lod=lastState==null||dataChanged||reset?RenderPolicy.initialLod(relativeZoom):RenderPolicy.nextLod(lod,relativeZoom);
        if(reset)lastResetCommand=command;
        RouteResult active=state.getRoute().getActiveRoute();
        if(route!=active){route=active;routePath.rewind();Set<String> ids=new HashSet<>();if(active!=null){List<WorldPoint> points=active.getPolyline().getPoints();routePath.moveTo((float)points.get(0).getX(),(float)points.get(0).getY());for(int i=1;i<points.size();i++)routePath.lineTo((float)points.get(i).getX(),(float)points.get(i).getY());ids.add(active.getRequest().getOriginId());ids.addAll(active.getRequest().getOrderedStopIds());}routeIds=ids;}
        styles=new RenderPolicy.Style[geometry.places.length];focused=null;labelAlphas.clear();
        for(int i=0;i<geometry.places.length;i++){GeometryCache.PlaceEntry e=geometry.places[i];styles[i]=RenderPolicy.style(state,e.place.getId(),projection);labelAlphas.put(e.place.getId(),styles[i].alpha);if(styles[i].focus)focused=e;}
        boolean translationOnly=previousTransform!=null&&!dataChanged&&sameVisitor&&lastDiscovery==discovery&&previousLod==lod&&previousTransform.getScale()==next.getScale()&&previousTransform.getRotation()==next.getRotation()&&lastState.getPresentation().getDisplayMode()==state.getPresentation().getDisplayMode()&&Objects.equals(lastState.getSheet().getFocusedPlaceId(),state.getSheet().getFocusedPlaceId())&&lastState.getRoute().getActiveRoute()==state.getRoute().getActiveRoute()&&!reset;
        if(translationOnly){double dx=next.getOffsetX()-previousTransform.getOffsetX(),dy=next.getOffsetY()-previousTransform.getOffsetY();labels=LabelLayout.translate(labels,dx,dy);boundaryExclusions.offset((float)dx,(float)dy);for(int i=0;i<iconX.length;i++){iconX[i]+=dx;iconY[i]+=dy;labelX[i]+=dx;labelY[i]+=dy;}}
        else {prepareIconLabelGroups();prepareFacilityIcons();buildLabels();}
        lastState=state;lastDiscovery=discovery;lastRelativeZoom=relativeZoom;return true;
    }

    private void prepareFacilityIcons(){
        List<LabelLayout.Icon> icons=new ArrayList<>();
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];if(e.place.getType()!=PlaceType.FACILITY)continue;
            RenderPolicy.Style style=styles[i];double x=transform.screenX(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY()),y=transform.screenY(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY());
            int priority=RenderPolicy.priority(style.focus,routeIds.contains(e.place.getId()),style.selectedOverlay,style.visual,true);
            icons.add(new LabelLayout.Icon(e.place.getId(),priority,new LabelLayout.Box(x-8*density,y-(style.selectedOverlay?13:8)*density,x+(style.selectedOverlay?13:8)*density,y+8*density)));
        }
        visibleFacilityIcons=LabelLayout.declutterIcons(icons,2*density);
    }
    private LabelLayout.Size measure(String value,int role){
        String key=role+":"+value;LabelLayout.Size old=textSizes.get(key);if(old!=null)return old;
        String[] lines=value.split("\n",-1);double w=0,h=lines.length*lineHeights[role];for(String line:lines)w=Math.max(w,text[role].measureText(line));
        Rect ink=new Rect();double l=Double.POSITIVE_INFINITY,t=l,r=Double.NEGATIVE_INFINITY,b=r;
        for(int i=0;i<lines.length;i++){String line=lines[i];text[role].getTextBounds(line,0,line.length(),ink);double baseline=-h/2-metrics[role].ascent+i*lineHeights[role],advance=text[role].measureText(line);l=Math.min(l,-advance/2+ink.left);r=Math.max(r,-advance/2+ink.right);t=Math.min(t,baseline+ink.top);b=Math.max(b,baseline+ink.bottom);}
        if(role==RenderPolicy.ZONE){text[role].getTextBounds(value,0,value.length(),ink);zoneGlyphs.put(value,new Rect(ink));h=ink.height();l=-w/2+ink.left;r=-w/2+ink.right;t=-h/2;b=h/2;}
        LabelLayout.Size size=new LabelLayout.Size(w,h,l,t,r,b);textSizes.put(key,size);return size;
    }
    /** Compact booth labels only; source codes and stable IDs remain unchanged. */
    private static String displayCode(Place place){
        String code=place.getCode();
        if(place.getType()!=PlaceType.BOOTH||code.length()<4)return code;
        for(int i=1;i<code.length();i++)if(code.charAt(i)<'0'||code.charAt(i)>'9')return code;
        int start=1;while(start<code.length()-2&&code.charAt(start)=='0')start++;
        return code.substring(0,1)+code.substring(start);
    }
    private void prepareIconLabelGroups(){
        int n=geometry.places.length;if(iconX.length!=n){iconX=new double[n];iconY=new double[n];labelX=new double[n];labelY=new double[n];}
        for(int i=0;i<n;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];double x=transform.screenX(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY()),y=transform.screenY(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY());iconX[i]=labelX[i]=x;iconY[i]=labelY[i]=y;
            RenderPolicy.Style s=styles[i];if(e.place.getType()==PlaceType.FACILITY||!(s.selectedOverlay||s.visual==MapVisualState.REGISTERED||s.visual==MapVisualState.UNAVAILABLE))continue;
            LabelLayout.Size code=measure(displayCode(e.place),RenderPolicy.CODE);double w=code.inkRight-code.inkLeft,h=code.inkBottom-code.inkTop,radius=(s.visual==MapVisualState.UNAVAILABLE?4.75f:5)*density,spacing=gap+1;
            double halfW=Math.max(w/2,radius)+0.5,halfH=(h+spacing+2*radius)/2+0.5;
            if(e.shape.containsScreenRect(x-halfW,y-halfH,x+halfW,y+halfH)){labelX[i]=x-(code.inkLeft+code.inkRight)/2;labelY[i]=y-(2*radius+spacing)/2-(code.inkTop+code.inkBottom)/2;iconY[i]=y+(h+spacing)/2;}
            else {halfW=(w+spacing+2*radius)/2+0.5;halfH=Math.max(h/2,radius)+0.5;if(e.shape.containsScreenRect(x-halfW,y-halfH,x+halfW,y+halfH)){labelX[i]=x-(2*radius+spacing)/2-(code.inkLeft+code.inkRight)/2;labelY[i]=y-(code.inkTop+code.inkBottom)/2;iconX[i]=x+(w+spacing)/2;}}
        }
    }
    private void buildLabels(){
        List<LabelLayout.Candidate> candidates=new ArrayList<>();
        List<LabelLayout.Box> reserved=new ArrayList<>();
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];
            RenderPolicy.Style style=styles[i];double x=transform.screenX(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY()),y=transform.screenY(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY());boolean facility=e.place.getType()==PlaceType.FACILITY;
            boolean enough=facility||e.shape.screenBounds.width()>=12*density&&e.shape.screenBounds.height()>=12*density;
            if(facility&&visibleFacilityIcons.contains(e.place.getId()))reserved.add(new LabelLayout.Box(x-8*density,y-8*density,x+8*density,y+8*density));
            if(enough&&(!facility||visibleFacilityIcons.contains(e.place.getId()))&&(style.selectedOverlay||style.visual==MapVisualState.REGISTERED||style.visual==MapVisualState.UNAVAILABLE)){double ix=facility?x+8*density:iconX[i],iy=facility?y-8*density:iconY[i],radius=(facility?6:style.visual==MapVisualState.UNAVAILABLE?4.75f:5)*density;reserved.add(new LabelLayout.Box(ix-radius,iy-radius,ix+radius,iy+radius));}
            if(style.favorite)reserved.add(new LabelLayout.Box(e.shape.screenBounds.right-2*density,e.shape.screenBounds.top-8*density,e.shape.screenBounds.right+8*density,e.shape.screenBounds.top+2*density));
        }
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];Place p=e.place;RenderPolicy.Style style=styles[i];boolean facility=p.getType()==PlaceType.FACILITY,hall=p.getType()==PlaceType.CONFERENCE;
            int priority=RenderPolicy.priority(style.focus,routeIds.contains(p.getId()),style.selectedOverlay,style.visual,facility||hall);
            if(lod==0&&!facility&&!hall&&priority>=5)continue;
            double x=labelX[i],y=labelY[i];
            boolean marker=p.getGeometry() instanceof Point;
            int role=facility?RenderPolicy.FACILITY:hall&&lod!=1?RenderPolicy.HALL:lod>=2?RenderPolicy.NAME:RenderPolicy.CODE;
            String[] options=hall&&lod==0?new String[]{p.getShortName(),p.getCode()}:RenderPolicy.labelOptions(lod,p.getDisplayName(),p.getShortName(),p.getCode());
            if(facility){if(!visibleFacilityIcons.contains(p.getId())&&lod==0)continue;options=p.getGeometry() instanceof Point?new String[]{p.getShortName(),p.getShortName().replace(" ","\n"),p.getCode()}:new String[]{p.getShortName(),p.getCode()};}
            boolean iconAtAnchor=facility||(style.selectedOverlay||style.visual==MapVisualState.REGISTERED||style.visual==MapVisualState.UNAVAILABLE)&&e.shape.screenBounds.width()>=12*density&&e.shape.screenBounds.height()>=12*density;
            if(facility&&!(p.getGeometry() instanceof Point))y-=16*density+lineHeights[role]/2;
            LabelLayout.Fits fits=marker?geometry::freeScreenRect:e.shape::containsScreenRect;
            int[] roles=new int[options.length];for(int option=0;option<options.length;option++){boolean code=options[option].equals(p.getCode());roles[option]=code?RenderPolicy.CODE:role;if(code)options[option]=displayCode(p);}
            if(marker){
                // Try outside the marker in all directions, rejecting nearby Place geometry.
                LabelLayout.Size size=measure(options[0],role);double ax=transform.screenX(p.getLabelAnchor().getX(),p.getLabelAnchor().getY()),ay=transform.screenY(p.getLabelAnchor().getX(),p.getLabelAnchor().getY());
                double dx=8*density+gap+padding+size.width/2,dy=8*density+gap+padding+size.height/2;
                double[][] anchors={{ax,ay-dy},{ax,ay+dy},{ax-dx,ay},{ax+dx,ay}};
                double cx=transform.screenX((geometry.boundary.bounds.getMinX()+geometry.boundary.bounds.getMaxX())/2,(geometry.boundary.bounds.getMinY()+geometry.boundary.bounds.getMaxY())/2),cy=transform.screenY((geometry.boundary.bounds.getMinX()+geometry.boundary.bounds.getMaxX())/2,(geometry.boundary.bounds.getMinY()+geometry.boundary.bounds.getMaxY())/2);
                Arrays.sort(anchors,Comparator.comparingDouble(a->Math.hypot(a[0]-cx,a[1]-cy)));
                for(double[] a:anchors)candidates.add(new LabelLayout.Candidate(p.getId(),priority,a[0],a[1],role,options,roles,fits).useVisibleInk());
            }else candidates.add(new LabelLayout.Candidate(p.getId(),priority,x,y,role,options,roles,fits).useVisibleInk());
        }
        for(GeometryCache.ZoneEntry z:geometry.labelZones){
            for(String code:lod==0&&"ABCD".contains(z.zone.getCode())?new String[]{"KHU "+z.zone.getCode(),z.zone.getCode()}:new String[]{z.zone.getCode()}){LabelLayout.Size size=measure(code,RenderPolicy.ZONE);Rect ink=zoneGlyphs.get(code);
            double halfW=size.width/2+padding,halfH=size.height/2+padding;
            double inkLeft=-size.width/2+ink.left-density/2,inkRight=-size.width/2+ink.right+density/2;
            double inkTop=-size.height/2-density/2,inkBottom=size.height/2+density/2,reach=lineHeights[RenderPolicy.ZONE]+gap;
            LabelLayout.Fits fits=(l,t,r,bb)->{double x=(l+r)/2,y=(t+bb)/2;return geometry.zoneLabelFits(z,x+inkLeft,y+inkTop,x+inkRight,y+inkBottom,reach)&&z.shape.containsScreenRect(x+inkLeft,y+inkTop,x+inkRight,y+inkBottom);};
            List<WorldPoint> ring=((com.latticespace.app.domain.model.geometry.Polygon)z.shape.geometry).getOuterRing();
            List<double[]> edges=new ArrayList<>();double signedArea=0;
            for(int i=0;i<ring.size();i++){
                WorldPoint from=ring.get(i),to=ring.get((i+1)%ring.size());signedArea+=from.getX()*to.getY()-to.getX()*from.getY();
                double x=transform.screenX(from.getX(),from.getY()),y=transform.screenY(from.getX(),from.getY()),dx=transform.screenX(to.getX(),to.getY())-x,dy=transform.screenY(to.getX(),to.getY())-y,length=Math.hypot(dx,dy);
                if(length>density)edges.add(new double[]{x,y,dx,dy,length});
            }
            edges.sort(Comparator.<double[]>comparingDouble(e->e[4]).reversed());
            double winding=signedArea>=0?1:-1;
            // Labels stay on the interior side of actual polygon edges.
            // Try the full zone title before a compact code without changing font size.
            for(double[] edge:edges){
                double nx=edge[3]/edge[4]*winding,ny=-edge[2]/edge[4]*winding;
                double offset=Math.abs(nx)*Math.max(-inkLeft,inkRight)+Math.abs(ny)*Math.max(-inkTop,inkBottom)+density/2;
                for(double t:new double[]{0.5,0.33,0.67,0.2,0.8,0.1,0.9,0.25,0.75})for(int side:new int[]{-1})for(double separation:new double[]{1,1.5,2,3,4}){
                    if(side==0&&separation!=1)continue;
                    double x=edge[0]+edge[2]*t+nx*offset*side*separation,y=edge[1]+edge[3]*t+ny*offset*side*separation;
                    candidates.add(new LabelLayout.Candidate(z.zone.getId(),4,x,y,RenderPolicy.ZONE,new String[]{code},fits));
                }
            }
        }
        }
        for(int i=0;i<geometry.walkways.length;i++){
            GeometryCache.Shape w=geometry.walkways[i];
            double wx=(w.bounds.getMinX()+w.bounds.getMaxX())/2,wy=(w.bounds.getMinY()+w.bounds.getMaxY())/2;double x=transform.screenX(wx,wy),y=transform.screenY(wx,wy);
            // Walkway labels use the actual existing ID, never introduce a navigable Place.
            if(lod>=2){w.prepareScreen(transform,clip);candidates.add(new LabelLayout.Candidate("walkway_"+i,6,x,y,RenderPolicy.WALKWAY,new String[]{"Lối đi"},w::containsScreenRect));}
        }
        labels=LabelLayout.layout(candidates,this::measure,-Double.MAX_VALUE,-Double.MAX_VALUE,Double.MAX_VALUE,Double.MAX_VALUE,padding,gap,reserved).toArray(new LabelLayout.Placed[0]);
        boundaryExclusions.rewind();
        for(LabelLayout.Box box:reserved)boundaryExclusions.addRect((float)box.left-density,(float)box.top-density,(float)box.right+density,(float)box.bottom+density,Path.Direction.CW);
        for(LabelLayout.Placed label:labels){
            if(label.role!=RenderPolicy.ZONE){LabelLayout.Box box=label.collisionBounds;boundaryExclusions.addRect((float)box.left-density,(float)box.top-density,(float)box.right+density,(float)box.bottom+density,Path.Direction.CW);}
            else {Rect ink=zoneGlyphs.get(label.text);LabelLayout.Size size=measure(label.text,RenderPolicy.ZONE);float x=(float)((label.left+label.right)/2),y=(float)((label.top+label.bottom)/2);boundaryExclusions.addRect(x-(float)size.width/2+ink.left-2*density,y-ink.height()/2f-2*density,x-(float)size.width/2+ink.right+2*density,y+ink.height()/2f+2*density,Path.Direction.CW);}
        }
    }

    private void world(Canvas c){c.translate((float)transform.getOffsetX(),(float)transform.getOffsetY());c.scale((float)transform.getScale(),(float)transform.getScale());c.rotate(transform.getRotation());}
    public void draw(Canvas c){
        c.drawColor(0xfffaf9f6);if(transform==null||lastState==null)return;
        float scale=(float)transform.getScale();int saved=c.save();world(c);
        fill.setAlpha(255);fill.setColor(0xffffffff);geometry.boundary.draw(c,fill);geometry.walkable.draw(c,fill);for(GeometryCache.Shape w:geometry.walkways)if(w.visible(left,top,right,bottom,0))w.draw(c,fill);
        fill.setColor(0xffe5e7eb);stroke.setColor(0xff475569);stroke.setAlpha(255);stroke.setPathEffect(null);stroke.setStrokeWidth(1.5f*density/scale);for(GeometryCache.Shape o:geometry.obstacles)if(o.visible(left,top,right,bottom,0)){o.draw(c,fill);o.draw(c,stroke);}
        stroke.setColor(0xff334155);stroke.setAlpha(255);stroke.setPathEffect(null);for(GeometryCache.WallEntry wall:geometry.walls){stroke.setStrokeWidth(Math.max((float)wall.thickness,1.5f*density/scale));wall.shape.draw(c,stroke);}

        boolean neutral=lastState.getPresentation().getDisplayMode()==MapDisplayMode.STATUS&&lod>0;
        for(GeometryCache.ZoneEntry zone:geometry.regions){if(!zone.shape.visible(left,top,right,bottom,0))continue;fill.setColor(neutral?0xffe8e2d6:zone.color);fill.setAlpha(neutral?89:255);c.drawPath(zone.fillPath,fill);}
        stroke.setPathEffect(null);
        lastDrawnPlaces=0;
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];if(!e.shape.visible(left,top,right,bottom,worldMargin))continue;lastDrawnPlaces++;if(e.place.getGeometry() instanceof Point)continue;
            RenderPolicy.Style style=styles[i];boolean ordinary=lod==0&&e.place.getType()==PlaceType.BOOTH&&style.visual==MapVisualState.AVAILABLE&&!style.focus&&!style.favorite&&!routeIds.contains(e.place.getId());
            fill.setColor(ordinary?e.zoneColor:style.fill);fill.setAlpha(Math.round(255*style.alpha));e.shape.draw(c,fill);
            stroke.setColor(style.border);stroke.setAlpha(Math.round(255*style.alpha*(ordinary?0.5f:1)));stroke.setStrokeWidth((style.selectedOverlay||style.visual==MapVisualState.REGISTERED?2:ordinary?0.7f:1)*density/scale);e.shape.draw(c,stroke);
            if(style.selectedOverlay&&style.visual==MapVisualState.NOT_APPLICABLE){stroke.setColor(0xff14213d);stroke.setStrokeWidth(2*density/scale);e.shape.draw(c,stroke);}
        }
        c.restoreToCount(saved);
        // Screen-space dash lengths/width stay readable through zoom and recreation.
        int zoneSave=c.save();c.clipOutPath(boundaryExclusions);stroke.setPathEffect(boundaryDash);stroke.setStrokeWidth((lod==0?2.8f:1.5f)*density);stroke.setAlpha(lod==0?255:140);
        for(GeometryCache.ZoneEntry zone:geometry.regions)if(zone.shape.visible(left,top,right,bottom,worldMargin)){int regionSave=c.save();c.clipPath(zone.shape.screenPath);stroke.setColor(zone.borderColor);c.drawPath(zone.shape.screenPath,stroke);c.restoreToCount(regionSave);}
        c.restoreToCount(zoneSave);stroke.setPathEffect(null);
        for(int i=0;i<labels.length;i++){
            LabelLayout.Placed label=labels[i];if(!label.inside(clip.left,clip.top,clip.right,clip.bottom))continue;Paint paint=text[label.role];Float alpha=labelAlphas.get(label.id);paint.setColor(label.role==RenderPolicy.WALKWAY?0xff64748b:0xff14213d);paint.setAlpha(alpha==null?255:Math.round(255*alpha));
            float y=(float)label.top+padding-(label.role==RenderPolicy.ZONE?zoneGlyphs.get(label.text).top:metrics[label.role].ascent);float x=(float)((label.left+label.right)/2);
            for(int j=0;j<label.lines.length;j++){c.drawText(label.lines[j],x,y,paint);y+=lineHeights[label.role];}
        }
        drawIcons(c);
        if(route!=null){saved=c.save();world(c);stroke.setPathEffect(null);stroke.setAlpha(255);stroke.setStrokeWidth(5*density/scale);stroke.setColor(0xffffffff);c.drawPath(routePath,stroke);stroke.setStrokeWidth(3*density/scale);stroke.setColor(0xff2563eb);c.drawPath(routePath,stroke);c.restoreToCount(saved);drawRouteMarkers(c);}
        if(focused!=null){
            if(focused.place.getGeometry() instanceof Point){float x=(float)transform.screenX(focused.place.getLabelAnchor().getX(),focused.place.getLabelAnchor().getY()),y=(float)transform.screenY(focused.place.getLabelAnchor().getX(),focused.place.getLabelAnchor().getY());marker.set(x-11*density,y-11*density,x+11*density,y+11*density);focus.setStrokeWidth(2*density);focus.setPathEffect(markerDash);c.drawRoundRect(marker,3*density,3*density,focus);}
            else {saved=c.save();world(c);focus.setStrokeWidth(2*density/scale);focus.setPathEffect(worldDash);focused.shape.draw(c,focus);c.restoreToCount(saved);}
        }
    }

    private void drawIcons(Canvas c){
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];if(!e.shape.visible(left,top,right,bottom,worldMargin))continue;RenderPolicy.Style s=styles[i];float x=(float)iconX[i],y=(float)iconY[i];boolean facility=e.place.getType()==PlaceType.FACILITY;
            if(facility&&visibleFacilityIcons.contains(e.place.getId())){marker.set(x-8*density,y-8*density,x+8*density,y+8*density);fill.setColor(s.fill);fill.setAlpha(Math.round(255*s.alpha));c.drawRoundRect(marker,2*density,2*density,fill);icon.setColor(s.selectedOverlay?0xff14213d:s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(density);c.drawRoundRect(marker,2*density,2*density,icon);icon.setColor(s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(1.5f*density);Path glyph=e.directionalIcon!=null?e.directionalIcon:facilityIcons.get(e.place.getSubtype());if(glyph!=null){int arrowSave=c.save();if(e.directionalIcon!=null)c.rotate(transform.getRotation(),x,y);drawUnit(c,glyph,x,y,16*density,icon);c.restoreToCount(arrowSave);}}
            boolean enough=facility||e.shape.screenBounds.width()>=12*density&&e.shape.screenBounds.height()>=12*density;
            if(enough&&(!facility||visibleFacilityIcons.contains(e.place.getId()))&&(s.selectedOverlay||s.visual==MapVisualState.REGISTERED)){icon.setColor(s.selectedOverlay?0xff14213d:s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(2*density);drawUnit(c,check,facility?x+8*density:x,facility?y-8*density:y,10*density,icon);}
            if(enough&&s.visual==MapVisualState.UNAVAILABLE){icon.setColor(s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(1.5f*density);c.drawCircle(x,y,4*density,icon);c.drawLine(x-3*density,y+3*density,x+3*density,y-3*density,icon);}
            if(s.favorite){fill.setColor(0xff9d174d);fill.setAlpha(Math.round(255*s.alpha));drawUnit(c,heart,e.shape.screenBounds.right+3*density,e.shape.screenBounds.top-3*density,10*density,fill);}
        }
    }
    private void createFacilityIcons(){
        Path info=new Path();info.addCircle(0,0,0.4f,Path.Direction.CW);info.moveTo(0,-0.02f);info.lineTo(0,0.25f);info.addCircle(0,-0.22f,0.025f,Path.Direction.CW);facilityIcons.put(PlaceSubtype.INFORMATION_DESK,info);
        Path people=new Path();for(float x:new float[]{-0.2f,0.2f}){people.addCircle(x,-0.28f,0.075f,Path.Direction.CW);people.moveTo(x,-0.12f);people.lineTo(x,0.18f);people.moveTo(x-0.1f,0.05f);people.lineTo(x,0.18f);people.lineTo(x+0.1f,0.05f);people.moveTo(x,0.18f);people.lineTo(x-0.07f,0.4f);people.moveTo(x,0.18f);people.lineTo(x+0.07f,0.4f);}facilityIcons.put(PlaceSubtype.RESTROOM,people);
        Path cup=new Path();cup.moveTo(-0.3f,-0.15f);cup.lineTo(-0.3f,0.25f);cup.quadTo(0,0.5f,0.25f,0.25f);cup.lineTo(0.25f,-0.15f);cup.close();cup.moveTo(0.25f,-0.1f);cup.cubicTo(0.55f,-0.1f,0.55f,0.2f,0.25f,0.2f);cup.moveTo(-0.1f,-0.3f);cup.lineTo(-0.1f,-0.45f);facilityIcons.put(PlaceSubtype.DINING_AREA,cup);
        Path chair=new Path();chair.moveTo(-0.3f,-0.35f);chair.lineTo(-0.3f,0.15f);chair.lineTo(0.3f,0.15f);chair.lineTo(0.3f,-0.1f);chair.moveTo(-0.2f,0.15f);chair.lineTo(-0.2f,0.4f);chair.moveTo(0.2f,0.15f);chair.lineTo(0.2f,0.4f);facilityIcons.put(PlaceSubtype.LOUNGE,chair);
        Path registration=new Path();registration.addRect(-0.3f,-0.35f,0.3f,0.4f,Path.Direction.CW);registration.moveTo(-0.15f,-0.1f);registration.lineTo(-0.02f,0.08f);registration.lineTo(0.19f,-0.17f);registration.moveTo(-0.15f,0.25f);registration.lineTo(0.15f,0.25f);facilityIcons.put(PlaceSubtype.REGISTRATION_DESK,registration);
    }
    private static void drawUnit(Canvas c,Path path,float x,float y,float size,Paint paint){int save=c.save();c.translate(x,y);c.scale(size,size);float old=paint.getStrokeWidth();if(paint.getStyle()==Paint.Style.STROKE)paint.setStrokeWidth(old/size);c.drawPath(path,paint);paint.setStrokeWidth(old);c.restoreToCount(save);}
    private void drawRouteMarkers(Canvas c){List<String> ids=route.getChosenAccessIds();for(int i=0;i<ids.size();i++){WorldPoint p=lastState.getEventData().getNavigationGraph().getAccessPointsById().get(ids.get(i)).getPoint();fill.setColor(i==0?0xff14213d:0xffc9a227);fill.setAlpha(255);c.drawCircle((float)transform.screenX(p.getX(),p.getY()),(float)transform.screenY(p.getX(),p.getY()),5*density,fill);}}
    public int getCachedPlaceCount(){return geometry.getPlaceCount();}
    public long getGeometryBuildCount(){return geometry.getBuildCount();}
    public int getLastDrawnPlaceCount(){return lastDrawnPlaces;}
    public int getLod(){return lod;}
}
