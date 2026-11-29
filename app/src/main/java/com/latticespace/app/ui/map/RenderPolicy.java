package com.latticespace.app.ui.map;

import com.latticespace.app.application.state.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.spatial.Place;

/** Presentation rules only; business precedence/eligibility stays in T11 projection. */
public final class RenderPolicy {
    public static final int CODE=0, ZONE=1, HALL=2, NAME=3, FACILITY=4, WALKWAY=5;
    private static final double[] UP={1.65,2.75,4.4}, DOWN={1.35,2.25,3.6};
    private RenderPolicy() {}
    public static final class Style {
        public final int fill,border;
        public final float alpha;
        public final MapVisualState visual;
        public final boolean selectedOverlay,favorite,focus;
        private Style(int fill,int border,float alpha,MapVisualState visual,boolean selected,boolean favorite,boolean focus){this.fill=fill;this.border=border;this.alpha=alpha;this.visual=visual;this.selectedOverlay=selected;this.favorite=false;this.focus=focus;}
    }
    public static Style style(EventUiState state,String id,StateProjection projection){
        Place p=state.getEventData().getFloorPlan().getPlacesById().get(id);
        MapVisualState v=projection.visual(state,id);
        int fill=semanticFill(v),border=semanticBorder(v);
        float alpha=projection.discover(state,false).getMatchedIds().contains(id)?1f:FILTER_ALPHA;
        return new Style(fill,border,alpha,v,state.getVisitor().getSelectedIds().contains(id),false,id.equals(state.getSheet().getFocusedPlaceId()));
    }
    public static final int FOCUS_COLOR=0xffdc2626,ROUTE_COLOR=0xff2563eb,ROUTE_START=0xff14213d,ROUTE_STOP=0xffc9a227;
    public static final float FILTER_ALPHA=.28f,FOCUS_STROKE_DP=2,FOCUS_DASH_DP=4,FOCUS_GAP_DP=3;
    public static int semanticFill(MapVisualState state){switch(state){case REGISTERED:return 0xfff8edcb;case SELECTED:return 0xffdfe8f5;case UNAVAILABLE:return 0xffe5e7eb;case AVAILABLE:return 0xffe3f1e9;default:return 0xffe8e2d6;}}
    public static int semanticBorder(MapVisualState state){switch(state){case REGISTERED:return 0xff795b10;case SELECTED:return 0xff14213d;case UNAVAILABLE:return 0xff475569;case AVAILABLE:return 0xff246044;default:return 0xff334155;}}
    // Owner UI decision, 29/11/2026: legacy mode/LOD arguments remain compatible;
    // none may select a different color presentation or weaken semantic borders.
    public static final int ZONE_BACKGROUND_ALPHA=200;
    public static boolean overviewOrdinary(MapVisualState state,com.latticespace.app.domain.model.place.PlaceType type,int lod,boolean focus,boolean favorite,boolean onRoute){return false;}
    public static float placeStrokeDp(MapVisualState state,boolean selected,boolean ordinary){return selected||state==MapVisualState.REGISTERED?2:1;}
    public static float placeBorderAlpha(float alpha,boolean ordinary){return alpha;}
    public static int visibleFill(MapVisualState state,MapDisplayMode mode,int lod,com.latticespace.app.domain.model.place.PlaceType type,int zoneColor,boolean focus,boolean favorite,boolean onRoute){return semanticFill(state);}
    /** Compact presentation across Place types; persistent source codes/IDs stay unchanged. */
    public static String compactCode(String code){
        if(code.length()<4)return code;
        int start=1;while(start<code.length()-2&&code.charAt(start)=='0')start++;
        return code.substring(0,1)+code.substring(start);
    }
    /** Owner-approved categorical display palette, shared by Canvas and Legend. */
    public static int zoneColor(com.latticespace.app.domain.model.spatial.Zone zone){
        switch(zone.getCode()){
            case "A":return 0xffc6ddf7;
            case "B":return 0xffd9e8b4;
            case "C":return 0xffd5c0ef;
            case "D":return 0xfff3cda6;
            case "H":return 0xffefb8cd;
            case "M":return 0xffb6e1dc;
            case "L":return 0xfff4e39a;
            case "S":return 0xffe7b5ae;
            default:return hex(zone.getOverviewColor());
        }
    }
    public static int hex(String value){ModelChecks.require(value!=null&&value.matches("#[0-9A-Fa-f]{6}"),"Invalid zone color");return (int)(0xff000000L|Long.parseLong(value.substring(1),16));}
    public static int initialLod(double zoom){validate(zoom);return zoom<1.5?0:zoom<2.5?1:zoom<4?2:3;}
    public static int nextLod(int previous,double zoom){validate(zoom);ModelChecks.require(previous>=0&&previous<=3,"Invalid LOD");int lod=previous;while(lod<3&&zoom>=UP[lod])lod++;while(lod>0&&zoom<DOWN[lod-1])lod--;return lod;}
    private static void validate(double z){ModelChecks.finite(z);ModelChecks.require(z>=0.8&&z<=8,"Zoom outside range");}
    public static int priority(boolean focus,boolean route,boolean selected,MapVisualState visual,boolean facilityOrHall){return focus||route?0:selected?1:visual==MapVisualState.REGISTERED?2:facilityOrHall?3:5;}
    public static String[] labelOptions(int lod,String full,String shortName,String code){return lod>=3?new String[]{full,shortName,code}:lod==2?new String[]{shortName,code}:new String[]{code};}
}
