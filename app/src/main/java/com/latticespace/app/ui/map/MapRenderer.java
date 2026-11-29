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
import com.latticespace.app.domain.service.HitTestEngine;

/** Cached render preparation plus ordered Canvas layers. No business transition or allocation
 * of geometry/labels/collections in draw(). All state and viewport changes prepare first.
 */
public final class MapRenderer {
    private final RouteMarkerPainter routePainter;
    private final float[] routeX=new float[4],routeY=new float[4],badgeX=new float[4],badgeY=new float[4];
    private final String[] routeNumbers={"", "1", "2", "3"};
    private int markerCount;
    private final boolean[] routeVisible=new boolean[4];
    private final GeometryCache geometry=new GeometryCache();
    private final VisiblePlaceBatch placeBatch=new VisiblePlaceBatch();
    private PlaceCommand[] placeCommands=new PlaceCommand[0];
    /** Camera-independent drawing instructions, refreshed only for changed semantics/LOD. */
    private static final class PlaceCommand {
        final RenderPolicy.Style source;final int fill,fillAlpha,border,borderAlpha;final float strokeDp;final boolean neutralSelected;
        PlaceCommand(RenderPolicy.Style style,GeometryCache.PlaceEntry entry,int lod,MapDisplayMode mode,boolean onRoute){
            source=style;boolean ordinary=RenderPolicy.overviewOrdinary(style.visual,entry.place.getType(),lod,style.focus,false,onRoute);
            fill=RenderPolicy.visibleFill(style.visual,mode,lod,entry.place.getType(),entry.zoneColor,style.focus,false,onRoute);
            fillAlpha=Math.round(255*style.alpha);border=style.border;borderAlpha=Math.round(255*RenderPolicy.placeBorderAlpha(style.alpha,ordinary));
            strokeDp=RenderPolicy.placeStrokeDp(style.visual,style.selectedOverlay,ordinary);neutralSelected=style.selectedOverlay&&style.visual==MapVisualState.NOT_APPLICABLE;
        }
    }
    private final StateProjection projection=new StateProjection();
    private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),stroke=new Paint(Paint.ANTI_ALIAS_FLAG),icon=new Paint(Paint.ANTI_ALIAS_FLAG),focus=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint[] text=new Paint[6];
    private final Paint.FontMetrics[] metrics=new Paint.FontMetrics[6];
    private final float[] lineHeights=new float[6];
    private final Map<String,LabelLayout.Size> textSizes=new HashMap<>();
    private final Map<String,Rect> zoneGlyphs=new HashMap<>();
    private final Map<String,List<LabelLayout.Candidate>> zoneCandidateCache=new LinkedHashMap<>();
    private final Path check=new Path(),ticket=MapGlyphs.ticketCheck(),routePath=new Path(),boundaryExclusions=new Path();
    private final Map<PlaceSubtype,Path> functionIcons=new EnumMap<>(PlaceSubtype.class);
    private final Rect clip=new Rect(),contentViewport=new Rect();
    private boolean[] indicatorVisible=new boolean[0];
    private double[] iconX=new double[0],iconY=new double[0],labelX=new double[0],labelY=new double[0];
    private final RectF marker=new RectF();
    private final float density,padding,gap;
    private final DashPathEffect markerDash,boundaryDash;
    private DashPathEffect worldDash;
    private EventUiState lastState;
    private DiscoveryResult lastDiscovery;
    private MapTransform transform;
    private RenderPolicy.Style[] styles=new RenderPolicy.Style[0];
    private Set<String> visibleFunctionIcons=Collections.emptySet();
    private LabelLayout.Placed[] labels=new LabelLayout.Placed[0];
    private final Map<String,Float> labelAlphas=new HashMap<>();
    private Set<String> routeIds=Collections.emptySet();
    private RouteResult route;
    private GeometryCache.PlaceEntry focused;
    private int width,height,lod,lastDrawnPlaces;
    private long lastResetCommand;
    private double left,top,right,bottom,worldMargin;
    private double lastRelativeZoom=Double.NaN;
    private HitTestEngine hitEngine;
    private long preparedRevision,drawnRevision=-1;
    private MapTransform drawnTransform;

    public MapRenderer(Context context){
        routePainter=new RouteMarkerPainter(context);density=context.getResources().getDisplayMetrics().density;padding=context.getResources().getDimension(R.dimen.spacing_xxs);gap=padding;
        int[] fonts={R.font.plus_jakarta_sans_semibold,R.font.plus_jakarta_sans_semibold,R.font.plus_jakarta_sans_bold,R.font.plus_jakarta_sans_medium,R.font.plus_jakarta_sans_medium,R.font.plus_jakarta_sans_regular};
        float[] sizes={12,14,16,12,11,10};
        for(int i=0;i<text.length;i++){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);p.setTypeface(ResourcesCompat.getFont(context,fonts[i]));p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,sizes[i],context.getResources().getDisplayMetrics()));p.setColor(0xff14213d);p.setTextAlign(Paint.Align.CENTER);text[i]=p;metrics[i]=p.getFontMetrics();lineHeights[i]=metrics[i].descent-metrics[i].ascent;}
        stroke.setStyle(Paint.Style.STROKE);stroke.setStrokeJoin(Paint.Join.ROUND);icon.setStyle(Paint.Style.STROKE);icon.setStrokeCap(Paint.Cap.ROUND);icon.setStrokeJoin(Paint.Join.ROUND);focus.setStyle(Paint.Style.STROKE);focus.setColor(RenderPolicy.FOCUS_COLOR);
        check.set(MapGlyphs.check());
        createFunctionIcons();
        boundaryDash=new DashPathEffect(new float[]{4*density,3*density},0);
        markerDash=new DashPathEffect(new float[]{RenderPolicy.FOCUS_DASH_DP*density,RenderPolicy.FOCUS_GAP_DP*density},0);
    }

    /** Returns false for feedback, draft-only or other updates that do not change the visible map. */
    public boolean prepare(EventUiState state,MapTransform next,int width,int height){return prepare(state,next,width,height,new Rect(0,0,width,height));}
    public boolean prepare(EventUiState state,MapTransform next,int width,int height,Rect safeViewport){return prepare(state,next,width,height,safeViewport,state.getViewport().getRelativeZoom());}
    public boolean prepare(EventUiState state,MapTransform next,int width,int height,Rect safeViewport,double relativeZoom){
        android.os.Trace.beginSection("Lattice.prepare");try{return prepareFrame(state,next,width,height,safeViewport,relativeZoom);}finally{android.os.Trace.endSection();}
    }
    private boolean prepareFrame(EventUiState state,MapTransform next,int width,int height,Rect safeViewport,double relativeZoom){
        DiscoveryResult discovery=projection.discover(state,false);
        MapTransform previousTransform=transform;int previousLod=lod;
        boolean dataChanged=geometry.ensure(state.getEventData());
        if(dataChanged){zoneCandidateCache.clear();com.latticespace.app.domain.model.geometry.BoundingBox[] bounds=new com.latticespace.app.domain.model.geometry.BoundingBox[geometry.places.length];for(int i=0;i<bounds.length;i++)bounds[i]=geometry.places[i].shape.bounds;placeBatch.reset(bounds);}
        if(dataChanged)hitEngine=new HitTestEngine(state.getEventData().getFloorPlan());
        boolean sameVisitor=lastState!=null&&lastState.getVisitor().getSelectedIds().equals(state.getVisitor().getSelectedIds())&&lastState.getVisitor().getRegistrationStatusById().equals(state.getVisitor().getRegistrationStatusById());
        long command=state.getViewportCommand()==null?0:state.getViewportCommand().getId();
        boolean reset=state.getViewportCommand()!=null&&(state.getViewportCommand().getKind()==ViewportCommand.Kind.RESET||state.getViewportCommand().getKind()==ViewportCommand.Kind.FIT_INITIAL)&&command!=lastResetCommand;
        boolean same=lastState!=null&&!dataChanged&&sameVisitor&&lastDiscovery==discovery&&transform==next&&this.width==width&&this.height==height&&contentViewport.equals(safeViewport)&&lastState.getPresentation().getDisplayMode()==state.getPresentation().getDisplayMode()&&Objects.equals(lastState.getSheet().getFocusedPlaceId(),state.getSheet().getFocusedPlaceId())&&lastState.getRoute().getActiveRoute()==state.getRoute().getActiveRoute()&&!reset;
        if(same&&Double.compare(lastRelativeZoom,relativeZoom)==0){lastState=state;return false;}
        boolean viewportChanged=transform!=next||this.width!=width||this.height!=height||!contentViewport.equals(safeViewport);
        transform=next;this.width=width;this.height=height;contentViewport.set(safeViewport);clip.set(safeViewport);
        double scale=next.getScale();com.latticespace.app.domain.model.geometry.BoundingBox visible=next.visibleWorldBounds(new com.latticespace.app.domain.model.geometry.BoundingBox(clip.left,clip.top,clip.right,clip.bottom));left=visible.getMinX();top=visible.getMinY();right=visible.getMaxX();bottom=visible.getMaxY();worldMargin=24*density/scale;
        placeBatch.prepare(left,top,right,bottom,worldMargin);
        if(viewportChanged||dataChanged){android.os.Trace.beginSection("Lattice.screenProjection");try{geometry.prepareScreen(next,clip);}finally{android.os.Trace.endSection();}}
        if(previousTransform==null||dataChanged||previousTransform.getScale()!=next.getScale())worldDash=new DashPathEffect(new float[]{(float)(RenderPolicy.FOCUS_DASH_DP*density/scale),(float)(RenderPolicy.FOCUS_GAP_DP*density/scale)},0);
        lod=lastState==null||dataChanged||reset?RenderPolicy.initialLod(relativeZoom):RenderPolicy.nextLod(lod,relativeZoom);
        if(reset)lastResetCommand=command;
        RouteResult active=state.getRoute().getActiveRoute();
        if(route!=active){route=active;routePath.rewind();Set<String> ids=new HashSet<>();if(active!=null){List<WorldPoint> points=active.getPolyline().getPoints();routePath.moveTo((float)points.get(0).getX(),(float)points.get(0).getY());for(int i=1;i<points.size();i++)routePath.lineTo((float)points.get(i).getX(),(float)points.get(i).getY());ids.add(active.getRequest().getOriginId());ids.addAll(active.getRequest().getOrderedStopIds());}routeIds=ids;}
        // Viewport-only frames reuse immutable semantic styles and alpha entries.
        boolean semanticChanged=lastState==null||dataChanged||lastState.getEventData()!=state.getEventData()||!sameVisitor||lastDiscovery!=discovery||!Objects.equals(lastState.getSheet().getFocusedPlaceId(),state.getSheet().getFocusedPlaceId());
        if(semanticChanged){
            boolean all=lastState==null||dataChanged||lastState.getEventData()!=state.getEventData()||!lastDiscovery.getMatchedIds().equals(discovery.getMatchedIds());
            Set<String> dirty=new HashSet<>();
            if(all){styles=new RenderPolicy.Style[geometry.places.length];labelAlphas.clear();}
            else {
                Set<String> before=lastState.getVisitor().getSelectedIds(),after=state.getVisitor().getSelectedIds();
                for(String id:before)if(!after.contains(id))dirty.add(id);for(String id:after)if(!before.contains(id))dirty.add(id);
                Map<String,com.latticespace.app.domain.model.registration.RegistrationStatus> a=lastState.getVisitor().getRegistrationStatusById(),b=state.getVisitor().getRegistrationStatusById();
                for(String id:a.keySet())if(a.get(id)!=b.get(id))dirty.add(id);for(String id:b.keySet())if(a.get(id)!=b.get(id))dirty.add(id);
                String oldFocus=lastState.getSheet().getFocusedPlaceId(),newFocus=state.getSheet().getFocusedPlaceId();
                if(!Objects.equals(oldFocus,newFocus)){dirty.add(oldFocus);dirty.add(newFocus);}
            }
            // Keep prior style-array snapshots stable while sharing unchanged immutable entries.
            if(!all&&!dirty.isEmpty())styles=styles.clone();
            focused=null;
            for(int i=0;i<geometry.places.length;i++){GeometryCache.PlaceEntry e=geometry.places[i];String id=e.place.getId();if(all||dirty.contains(id)){styles[i]=RenderPolicy.style(state,id,projection);labelAlphas.put(id,styles[i].alpha);}if(styles[i].focus)focused=e;}
        }
        boolean rebuildCommands=lastState==null||dataChanged||previousLod!=lod||placeCommands.length!=geometry.places.length||lastState.getPresentation().getDisplayMode()!=state.getPresentation().getDisplayMode()||lastState.getRoute().getActiveRoute()!=active;
        if(placeCommands.length!=geometry.places.length)placeCommands=new PlaceCommand[geometry.places.length];
        for(int i=0;i<placeCommands.length;i++)if(rebuildCommands||placeCommands[i].source!=styles[i])placeCommands[i]=new PlaceCommand(styles[i],geometry.places[i],lod,state.getPresentation().getDisplayMode(),routeIds.contains(geometry.places[i].place.getId()));
        boolean translationOnly=previousTransform!=null&&!dataChanged&&sameVisitor&&lastDiscovery==discovery&&previousLod==lod&&previousTransform.getScale()==next.getScale()&&previousTransform.getRotation()==next.getRotation()&&lastState.getPresentation().getDisplayMode()==state.getPresentation().getDisplayMode()&&Objects.equals(lastState.getSheet().getFocusedPlaceId(),state.getSheet().getFocusedPlaceId())&&lastState.getRoute().getActiveRoute()==state.getRoute().getActiveRoute()&&!reset;
        if(translationOnly){double dx=next.getOffsetX()-previousTransform.getOffsetX(),dy=next.getOffsetY()-previousTransform.getOffsetY();labels=LabelLayout.translate(labels,dx,dy);boundaryExclusions.offset((float)dx,(float)dy);for(int i=0;i<iconX.length;i++){iconX[i]+=dx;iconY[i]+=dy;labelX[i]+=dx;labelY[i]+=dy;}}
        else {prepareIconLabelGroups();prepareIndicatorVisibility();prepareFunctionIcons();buildLabels();}
        prepareRouteMarkers(state);lastState=state;lastDiscovery=discovery;lastRelativeZoom=relativeZoom;preparedRevision++;return true;
    }

    /** Only an actually drawn, still-current projection may resolve a tap. */
    public long getHitRevision(MapTransform snapshot){return snapshot==transform&&drawnTransform==snapshot&&drawnRevision==preparedRevision?drawnRevision:-1;}
    public HitTestEngine.Result hitTest(double x,double y,MapTransform snapshot,long revision){
        if(revision<0||getHitRevision(snapshot)!=revision||!Double.isFinite(x)||!Double.isFinite(y)||x<clip.left||x>=clip.right||y<clip.top||y>=clip.bottom)return null;
        List<HitTestEngine.MarkerHit> markers=new ArrayList<>();
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];
            if(!(e.place.getGeometry() instanceof Point)||!visibleFunctionIcons.contains(e.place.getId())||!e.shape.visible(left,top,right,bottom,worldMargin))continue;
            double mx=iconX[i],my=iconY[i],radius=8*density;
            if(mx+radius<=clip.left||mx-radius>=clip.right||my+radius<=clip.top||my-radius>=clip.bottom)continue;
            markers.add(new HitTestEngine.MarkerHit(e.place.getId(),Math.hypot(x-mx,y-my),radius,24*density));
        }
        return hitEngine.hit(snapshot.screenToWorld(new ScreenPoint(x,y)),lastState.getEventData().getFloorPlan().getPlacesById().keySet(),Math.min(4*density/snapshot.getScale(),.5),markers);
    }

    private void prepareFunctionIcons(){android.os.Trace.beginSection("Lattice.prepareFunctionIcons");try{prepareFunctionIconsTraced();}finally{android.os.Trace.endSection();}}
    private void prepareFunctionIconsTraced(){
        List<LabelLayout.Icon> icons=new ArrayList<>();
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];if(!MapGlyphs.hasSymbol(e.place))continue;
            RenderPolicy.Style style=styles[i];double x=transform.screenX(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY()),y=transform.screenY(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY());
            if(e.place.getType()!=PlaceType.FACILITY&&!e.shape.containsScreenRect(x-8*density,y-8*density,x+8*density,y+8*density))continue;
            int priority=RenderPolicy.priority(style.focus,routeIds.contains(e.place.getId()),style.selectedOverlay,style.visual,true);
            boolean decorated=indicatorVisible[i]&&(style.selectedOverlay||style.visual==MapVisualState.REGISTERED||style.visual==MapVisualState.UNAVAILABLE);
            icons.add(new LabelLayout.Icon(e.place.getId(),priority,new LabelLayout.Box(x-8*density,y-(decorated?16:8)*density,x+(decorated?16:8)*density,y+8*density)));
        }
        visibleFunctionIcons=LabelLayout.declutterIcons(icons,2*density);
    }
    private LabelLayout.Size measure(String value,int role){
        String key=role+":"+value;LabelLayout.Size old=textSizes.get(key);if(old!=null)return old;
        String[] lines=value.split("\n",-1);double w=0,h=lines.length*lineHeights[role];for(String line:lines)w=Math.max(w,text[role].measureText(line));
        Rect ink=new Rect();double l=Double.POSITIVE_INFINITY,t=l,r=Double.NEGATIVE_INFINITY,b=r;
        for(int i=0;i<lines.length;i++){String line=lines[i];text[role].getTextBounds(line,0,line.length(),ink);double baseline=-h/2-metrics[role].ascent+i*lineHeights[role],advance=text[role].measureText(line);l=Math.min(l,-advance/2+ink.left);r=Math.max(r,-advance/2+ink.right);t=Math.min(t,baseline+ink.top);b=Math.max(b,baseline+ink.bottom);}
        if(role==RenderPolicy.ZONE){text[role].getTextBounds(value,0,value.length(),ink);zoneGlyphs.put(value,new Rect(ink));h=ink.height();l=-w/2+ink.left;r=-w/2+ink.right;t=-h/2;b=h/2;}
        LabelLayout.Size size=new LabelLayout.Size(w,h,l,t,r,b);textSizes.put(key,size);return size;
    }
    private static String displayCode(Place place){return RenderPolicy.compactCode(place.getCode());}
    private void prepareIconLabelGroups(){android.os.Trace.beginSection("Lattice.prepareIconLabelGroups");try{prepareIconLabelGroupsTraced();}finally{android.os.Trace.endSection();}}
    private void prepareIconLabelGroupsTraced(){
        int n=geometry.places.length;if(iconX.length!=n){iconX=new double[n];iconY=new double[n];labelX=new double[n];labelY=new double[n];}
        for(int i=0;i<n;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];double x=transform.screenX(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY()),y=transform.screenY(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY());iconX[i]=labelX[i]=x;iconY[i]=labelY[i]=y;
            RenderPolicy.Style s=styles[i];if(MapGlyphs.hasSymbol(e.place)||!(s.selectedOverlay||s.visual==MapVisualState.REGISTERED||s.visual==MapVisualState.UNAVAILABLE))continue;
            LabelLayout.Size code=measure(displayCode(e.place),RenderPolicy.CODE);double w=code.inkRight-code.inkLeft,h=code.inkBottom-code.inkTop,radius=(s.visual==MapVisualState.REGISTERED?7.5:s.visual==MapVisualState.UNAVAILABLE?4.75f:5)*density,spacing=gap+1;
            double halfW=Math.max(w/2,radius)+0.5,halfH=(h+spacing+2*radius)/2+0.5;
            if(e.shape.containsScreenRect(x-halfW,y-halfH,x+halfW,y+halfH)){labelX[i]=x-(code.inkLeft+code.inkRight)/2;labelY[i]=y-(2*radius+spacing)/2-(code.inkTop+code.inkBottom)/2;iconY[i]=y+(h+spacing)/2;}
            else {halfW=(w+spacing+2*radius)/2+0.5;halfH=Math.max(h/2,radius)+0.5;if(e.shape.containsScreenRect(x-halfW,y-halfH,x+halfW,y+halfH)){labelX[i]=x-(2*radius+spacing)/2-(code.inkLeft+code.inkRight)/2;labelY[i]=y-(code.inkTop+code.inkBottom)/2;iconX[i]=x+(w+spacing)/2;}}
        }
    }
    private void buildLabels(){android.os.Trace.beginSection("Lattice.buildLabels");try{buildLabelsTraced();}finally{android.os.Trace.endSection();}}
    private void buildLabelsTraced(){
        List<LabelLayout.Candidate> candidates=new ArrayList<>();
        List<LabelLayout.Box> reserved=new ArrayList<>();
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];
            RenderPolicy.Style style=styles[i];double x=transform.screenX(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY()),y=transform.screenY(e.place.getLabelAnchor().getX(),e.place.getLabelAnchor().getY());boolean facility=MapGlyphs.hasSymbol(e.place);
            boolean enough=indicatorVisible[i];
            if(facility&&visibleFunctionIcons.contains(e.place.getId()))reserved.add(new LabelLayout.Box(x-8*density,y-8*density,x+8*density,y+8*density));
            if(enough&&(!facility||visibleFunctionIcons.contains(e.place.getId()))&&(style.selectedOverlay||style.visual==MapVisualState.REGISTERED||style.visual==MapVisualState.UNAVAILABLE)){double ix=facility?x+8*density:iconX[i],iy=facility?y-8*density:iconY[i],radius=(facility?(style.visual==MapVisualState.REGISTERED?7.5:6):style.visual==MapVisualState.REGISTERED?7.5:style.visual==MapVisualState.UNAVAILABLE?4.75f:5)*density;reserved.add(new LabelLayout.Box(ix-radius,iy-radius,ix+radius,iy+radius));}
        }
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];Place p=e.place;RenderPolicy.Style style=styles[i];boolean facility=p.getType()==PlaceType.FACILITY,hall=p.getType()==PlaceType.CONFERENCE;
            if(!facility&&MapGlyphs.hasSymbol(p))continue; // Venue codes are replaced by functional symbols; details retain identity.
            int priority=RenderPolicy.priority(style.focus,routeIds.contains(p.getId()),style.selectedOverlay,style.visual,facility||hall);
            if(lod==0&&!facility&&!hall&&priority>=5)continue;
            double x=labelX[i],y=labelY[i];
            boolean marker=p.getGeometry() instanceof Point;
            int role=facility?RenderPolicy.FACILITY:hall&&lod!=1?RenderPolicy.HALL:lod>=2?RenderPolicy.NAME:RenderPolicy.CODE;
            String[] options=hall&&lod==0?new String[]{p.getShortName(),p.getCode()}:RenderPolicy.labelOptions(lod,p.getDisplayName(),p.getShortName(),p.getCode());
            if(facility){if(!visibleFunctionIcons.contains(p.getId())&&lod==0)continue;options=p.getGeometry() instanceof Point?new String[]{p.getShortName(),p.getShortName().replace(" ","\n"),p.getCode()}:new String[]{p.getShortName(),p.getCode()};}
            boolean iconAtAnchor=facility||(style.selectedOverlay||style.visual==MapVisualState.REGISTERED||style.visual==MapVisualState.UNAVAILABLE)&&indicatorVisible[i];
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
            for(String code:lod==0&&"ABCD".contains(z.zone.getCode())?new String[]{"KHU "+z.zone.getCode(),z.zone.getCode()}:new String[]{z.zone.getCode()}){List<LabelLayout.Candidate> cached=zoneCandidateCache.computeIfAbsent(z.zone.getId()+":"+code,key->new ArrayList<>());int candidateIndex=0;LabelLayout.Size size=measure(code,RenderPolicy.ZONE);Rect ink=zoneGlyphs.get(code);
            double halfW=size.width/2+padding,halfH=size.height/2+padding;
            double inkLeft=-size.width/2+ink.left-density/2,inkRight=-size.width/2+ink.right+density/2;
            double inkTop=-size.height/2-density/2,inkBottom=size.height/2+density/2,reach=lineHeights[RenderPolicy.ZONE]+gap;
            LabelLayout.Fits fits=(l,t,r,bb)->{double x=(l+r)/2,y=(t+bb)/2;return geometry.zoneLabelFits(z,x+inkLeft,y+inkTop,x+inkRight,y+inkBottom,reach);};
            for(List<WorldPoint> ring:z.boundaryRings){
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
                    if(candidateIndex==cached.size())cached.add(new LabelLayout.Candidate(z.zone.getId(),4,x,y,RenderPolicy.ZONE,new String[]{code},fits));
                    LabelLayout.Candidate candidate=cached.get(candidateIndex++);candidate.moveTo(x,y);candidates.add(candidate);
                }
            }
        }
        }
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
    public void draw(Canvas c){android.os.Trace.beginSection("Lattice.draw");try{drawFrame(c);}finally{android.os.Trace.endSection();}}
    private void drawFrame(Canvas c){
        c.drawColor(0xfffaf9f6);if(transform==null||lastState==null)return;
        float scale=(float)transform.getScale();int saved=c.save();world(c);
        fill.setAlpha(255);fill.setColor(0xffffffff);geometry.boundary.draw(c,fill);
        for(GeometryCache.ZoneEntry zone:geometry.regions){if(!zone.boundaryOwner)continue;fill.setColor(zone.color);fill.setAlpha(RenderPolicy.ZONE_BACKGROUND_ALPHA);c.drawPath(zone.fillPath,fill);}
        // Interior walkways inherit zone background; outside zones the base floor stays white.
        fill.setAlpha(255);
        fill.setColor(0xffe5e7eb);stroke.setColor(0xff475569);stroke.setAlpha(255);stroke.setPathEffect(null);stroke.setStrokeWidth(1.5f*density/scale);for(GeometryCache.Shape o:geometry.obstacles)if(o.visible(left,top,right,bottom,0)){o.draw(c,fill);o.draw(c,stroke);}
        stroke.setColor(0xff334155);stroke.setAlpha(255);stroke.setPathEffect(null);for(GeometryCache.WallEntry wall:geometry.walls){stroke.setStrokeWidth(Math.max((float)wall.thickness,1.5f*density/scale));wall.shape.draw(c,stroke);}

        stroke.setPathEffect(null);
        lastDrawnPlaces=0;
        for(int n=0;n<placeBatch.size();n++){
            int i=placeBatch.indexAt(n);GeometryCache.PlaceEntry e=geometry.places[i];if(!e.shape.visible(left,top,right,bottom,worldMargin))continue;lastDrawnPlaces++;if(e.place.getGeometry() instanceof Point)continue;
            PlaceCommand command=placeCommands[i];
            fill.setColor(command.fill);fill.setAlpha(command.fillAlpha);e.shape.draw(c,fill);
            stroke.setColor(command.border);stroke.setAlpha(command.borderAlpha);stroke.setStrokeWidth(command.strokeDp*density/scale);e.shape.draw(c,stroke);
            if(command.neutralSelected){stroke.setColor(0xff14213d);stroke.setStrokeWidth(2*density/scale);e.shape.draw(c,stroke);}
        }
        c.restoreToCount(saved);
        // Screen-space dash lengths/width stay readable through zoom and recreation.
        int zoneSave=c.save();c.clipOutPath(boundaryExclusions);stroke.setPathEffect(boundaryDash);stroke.setStrokeWidth((lod==0?1.4f:1f)*density);stroke.setAlpha(lod==0?255:140);
        for(GeometryCache.ZoneEntry zone:geometry.regions)if(zone.boundaryOwner){stroke.setColor(zone.borderColor);c.drawPath(zone.screenStrokePath,stroke);}
        c.restoreToCount(zoneSave);stroke.setPathEffect(null);
        for(int i=0;i<labels.length;i++){
            LabelLayout.Placed label=labels[i];if(!label.inside(clip.left,clip.top,clip.right,clip.bottom))continue;Paint paint=text[label.role];Float alpha=labelAlphas.get(label.id);paint.setColor(label.role==RenderPolicy.WALKWAY?0xff64748b:0xff14213d);paint.setAlpha(alpha==null?255:Math.round(255*alpha));
            float y=(float)label.top+padding-(label.role==RenderPolicy.ZONE?zoneGlyphs.get(label.text).top:metrics[label.role].ascent);float x=(float)((label.left+label.right)/2);
            for(int j=0;j<label.lines.length;j++){c.drawText(label.lines[j],x,y,paint);y+=lineHeights[label.role];}
        }
        drawIcons(c);
        if(route!=null){saved=c.save();world(c);stroke.setPathEffect(null);stroke.setAlpha(255);stroke.setStrokeWidth(RouteMarkerPainter.HALO_DP*density/scale);stroke.setColor(0xffffffff);c.drawPath(routePath,stroke);stroke.setStrokeWidth(RouteMarkerPainter.LINE_DP*density/scale);stroke.setColor(RenderPolicy.ROUTE_COLOR);c.drawPath(routePath,stroke);c.restoreToCount(saved);drawRouteMarkers(c);}
        if(focused!=null){
            if(focused.place.getGeometry() instanceof Point){float x=(float)transform.screenX(focused.place.getLabelAnchor().getX(),focused.place.getLabelAnchor().getY()),y=(float)transform.screenY(focused.place.getLabelAnchor().getX(),focused.place.getLabelAnchor().getY());marker.set(x-11*density,y-11*density,x+11*density,y+11*density);focus.setStrokeWidth(RenderPolicy.FOCUS_STROKE_DP*density);focus.setPathEffect(markerDash);c.drawRoundRect(marker,3*density,3*density,focus);}
            else {saved=c.save();world(c);focus.setStrokeWidth(RenderPolicy.FOCUS_STROKE_DP*density/scale);focus.setPathEffect(worldDash);focused.shape.draw(c,focus);c.restoreToCount(saved);}
        }
        drawnTransform=transform;drawnRevision=preparedRevision;
    }

    private void prepareIndicatorVisibility(){
        if(indicatorVisible.length!=geometry.places.length)indicatorVisible=new boolean[geometry.places.length];
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry entry=geometry.places[i];RenderPolicy.Style style=styles[i];
            double radius=(style.visual==MapVisualState.REGISTERED?7.5:style.visual==MapVisualState.UNAVAILABLE?4.75:5)*density;
            boolean venue=entry.place.getType()!=PlaceType.FACILITY&&MapGlyphs.hasSymbol(entry.place);
            double x=iconX[i]+(venue?8*density:0),y=iconY[i]-(venue?8*density:0);
            indicatorVisible[i]=entry.place.getType()==PlaceType.FACILITY||entry.shape.containsScreenRect(x-radius,y-radius,x+radius,y+radius);
        }
    }
    private void drawIcons(Canvas c){
        for(int i=0;i<geometry.places.length;i++){
            GeometryCache.PlaceEntry e=geometry.places[i];if(!e.shape.visible(left,top,right,bottom,worldMargin))continue;RenderPolicy.Style s=styles[i];float x=(float)iconX[i],y=(float)iconY[i];boolean facility=MapGlyphs.hasSymbol(e.place);
            if(facility&&visibleFunctionIcons.contains(e.place.getId())){marker.set(x-8*density,y-8*density,x+8*density,y+8*density);fill.setColor(s.fill);fill.setAlpha(Math.round(255*s.alpha));c.drawRoundRect(marker,2*density,2*density,fill);icon.setColor(s.selectedOverlay?0xff14213d:s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(density);c.drawRoundRect(marker,2*density,2*density,icon);icon.setColor(s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(1.5f*density);Path glyph=e.directionalIcon!=null?e.directionalIcon:functionIcons.get(e.place.getSubtype());if(glyph!=null){int arrowSave=c.save();if(e.directionalIcon!=null)c.rotate(transform.getRotation(),x,y);drawUnit(c,glyph,x,y,16*density,icon);c.restoreToCount(arrowSave);}}
            boolean enough=indicatorVisible[i];
            if(enough&&(!facility||visibleFunctionIcons.contains(e.place.getId()))&&(s.selectedOverlay||s.visual==MapVisualState.REGISTERED)){icon.setColor(s.selectedOverlay?0xff14213d:s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(2*density);drawUnit(c,s.visual==MapVisualState.REGISTERED?ticket:check,facility?x+8*density:x,facility?y-8*density:y,(s.visual==MapVisualState.REGISTERED?14:10)*density,icon);}
            if(enough&&(!facility||visibleFunctionIcons.contains(e.place.getId()))&&s.visual==MapVisualState.UNAVAILABLE){icon.setColor(s.border);icon.setAlpha(Math.round(255*s.alpha));icon.setStrokeWidth(1.5f*density);float bx=facility?x+8*density:x,by=facility?y-8*density:y;c.drawCircle(bx,by,4*density,icon);c.drawLine(bx-3*density,by+3*density,bx+3*density,by-3*density,icon);}
        }
    }
    private void createFunctionIcons(){functionIcons.putAll(MapGlyphs.functions());}
    private static void drawUnit(Canvas c,Path path,float x,float y,float size,Paint paint){int save=c.save();c.translate(x,y);c.scale(size,size);float old=paint.getStrokeWidth();if(paint.getStyle()==Paint.Style.STROKE)paint.setStrokeWidth(old/size);c.drawPath(path,paint);paint.setStrokeWidth(old);c.restoreToCount(save);}
    private void prepareRouteMarkers(EventUiState state){
        markerCount=route==null?0:route.getChosenAccessIds().size();
        for(int i=0;i<markerCount;i++){WorldPoint p=state.getEventData().getNavigationGraph().getAccessPointsById().get(route.getChosenAccessIds().get(i)).getPoint();routeX[i]=(float)transform.screenX(p.getX(),p.getY());routeY[i]=(float)transform.screenY(p.getX(),p.getY());badgeX[i]=routeX[i];badgeY[i]=routeY[i];routeVisible[i]=routeX[i]>=clip.left&&routeX[i]<=clip.right&&routeY[i]>=clip.top&&routeY[i]<=clip.bottom;if(i==0||!routeVisible[i])continue;
            float hw=routePainter.halfWidth(routeNumbers[i]),r=RouteMarkerPainter.RADIUS_DP*density;boolean placed=false;
            // Deterministic badge-only placement; actual access-point anchors never move.
            for(int attempt=0;attempt<17&&!placed;attempt++){float dx=attempt==0?0:((attempt-1)%4<2?0:((attempt-1)%4==2?-1:1))*(r*2+4*density)*((attempt-1)/4+1);float dy=attempt==0?0:((attempt-1)%4==0?-1:(attempt-1)%4==1?1:0)*(r*2+4*density)*((attempt-1)/4+1);float x=routeX[i]+dx,y=routeY[i]+dy;
                if(x-hw<clip.left||x+hw>clip.right||y-r<clip.top||y+r>clip.bottom)continue;boolean collision=false;
                for(int j=0;j<i;j++)if(Math.abs(x-badgeX[j])<hw+(j==0?6*density:routePainter.halfWidth(routeNumbers[j]))+3*density&&Math.abs(y-badgeY[j])<r+(j==0?6*density:r)+3*density){collision=true;break;}
                if(!collision)for(LabelLayout.Placed label:labels)if(x-hw<label.right&&x+hw>label.left&&y-r<label.bottom&&y+r>label.top){collision=true;break;}
                if(!collision)for(int j=0;j<iconX.length;j++)if(visibleFunctionIcons.contains(geometry.places[j].place.getId())&&Math.abs(x-iconX[j])<hw+10*density&&Math.abs(y-iconY[j])<r+10*density){collision=true;break;}
                if(!collision){badgeX[i]=x;badgeY[i]=y;placed=true;}
            }
            if(!placed){badgeX[i]=Math.max(clip.left+hw,Math.min(clip.right-hw,routeX[i]));badgeY[i]=Math.max(clip.top+r,Math.min(clip.bottom-r,routeY[i]-(i-1)*(r*2+4*density)));}
        }
    }
    private void drawRouteMarkers(Canvas c){
        for(int i=0;i<markerCount;i++){if(!routeVisible[i])continue;if(i==0)routePainter.origin(c,routeX[i],routeY[i]);else{routePainter.anchor(c,routeX[i],routeY[i]);if(badgeX[i]!=routeX[i]||badgeY[i]!=routeY[i]){stroke.setPathEffect(null);stroke.setColor(RenderPolicy.ROUTE_STOP);stroke.setAlpha(255);stroke.setStrokeWidth(density);c.drawLine(routeX[i],routeY[i],badgeX[i],badgeY[i],stroke);}routePainter.stop(c,badgeX[i],badgeY[i],routeNumbers[i]);}}
    }
    public int getCachedPlaceCount(){return geometry.getPlaceCount();}
    public long getGeometryBuildCount(){return geometry.getBuildCount();}
    public int getLastDrawnPlaceCount(){return lastDrawnPlaces;}
    public int getLod(){return lod;}
}
