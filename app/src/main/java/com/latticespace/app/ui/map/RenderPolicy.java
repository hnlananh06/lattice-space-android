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
        private Style(int fill,int border,float alpha,MapVisualState visual,boolean selected,boolean favorite,boolean focus){this.fill=fill;this.border=border;this.alpha=alpha;this.visual=visual;this.selectedOverlay=selected;this.favorite=favorite;this.focus=focus;}
    }
    public static Style style(EventUiState state,String id,StateProjection projection){
        Place p=state.getEventData().getFloorPlan().getPlacesById().get(id);
        MapVisualState v=projection.visual(state,id);
        int fill,border;
        switch(v){
            case REGISTERED:fill=0xfff8edcb;border=0xff795b10;break;
            case SELECTED:fill=0xffdfe8f5;border=0xff14213d;break;
            case UNAVAILABLE:fill=0xffe5e7eb;border=0xff475569;break;
            case AVAILABLE:fill=0xffe3f1e9;border=0xff246044;break;
            default:fill=0xffe8e2d6;border=0xff334155;
        }
        if(state.getPresentation().getDisplayMode()==MapDisplayMode.ZONE)fill=hex(state.getEventData().getFloorPlan().getZonesById().get(p.getZoneId()).getOverviewColor());
        float alpha=projection.discover(state,false).getMatchedIds().contains(id)?1f:0.28f;
        return new Style(fill,border,alpha,v,state.getVisitor().getSelectedIds().contains(id),state.getVisitor().getFavoriteIds().contains(id),id.equals(state.getSheet().getFocusedPlaceId()));
    }
    public static int hex(String value){ModelChecks.require(value!=null&&value.matches("#[0-9A-Fa-f]{6}"),"Invalid zone color");return (int)(0xff000000L|Long.parseLong(value.substring(1),16));}
    public static int initialLod(double zoom){validate(zoom);return zoom<1.5?0:zoom<2.5?1:zoom<4?2:3;}
    public static int nextLod(int previous,double zoom){validate(zoom);ModelChecks.require(previous>=0&&previous<=3,"Invalid LOD");int lod=previous;while(lod<3&&zoom>=UP[lod])lod++;while(lod>0&&zoom<DOWN[lod-1])lod--;return lod;}
    private static void validate(double z){ModelChecks.finite(z);ModelChecks.require(z>=0.8&&z<=8,"Zoom outside range");}
    public static int priority(boolean focus,boolean route,boolean selected,MapVisualState visual,boolean facilityOrHall){return focus||route?0:selected?1:visual==MapVisualState.REGISTERED?2:facilityOrHall?3:5;}
    public static String[] labelOptions(int lod,String full,String shortName,String code){return lod>=3?new String[]{full,shortName,code}:lod==2?new String[]{shortName,code}:new String[]{code};}
}
