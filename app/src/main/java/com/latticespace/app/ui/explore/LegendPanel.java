package com.latticespace.app.ui.explore;

import android.content.Context;
import android.os.*;
import android.util.AttributeSet;
import android.view.*;
import android.widget.*;
import androidx.core.widget.TextViewCompat;
import com.google.android.material.tabs.TabLayout;
import com.latticespace.app.R;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.DismissContext;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.ui.map.*;
import java.util.*;
import java.util.function.Consumer;

/** Unified presentation, approved by owner feedback on 29/11/2026. Only local UI tab state. */
public final class LegendPanel extends LinearLayout {
    private TabLayout tabs;
    private LinearLayout entries;
    private Consumer<UiAction> action;
    private EventUiState state;
    private int tabIndex,lod,rotation,columns=2;
    private boolean syncing,wasOpen,restorePending;
    private Object lastData,lastRoute;
    private int lastRotation=-1,lastTab=-1,lastColumns=-1;
    public LegendPanel(Context context,AttributeSet attrs){super(context,attrs);setOrientation(VERTICAL);}
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    public void setOnAction(Consumer<UiAction> listener){action=listener;}
    @Override protected void onFinishInflate(){
        super.onFinishInflate();tabs=findViewById(R.id.legend_tabs);entries=findViewById(R.id.legend_entries);
        androidx.core.view.ViewCompat.setAccessibilityHeading(findViewById(R.id.legend_title_text),true);
        findViewById(R.id.legend_dismiss).setOnClickListener(v->{if(action!=null)action.accept(new DismissContext());});
        tabs.addTab(tabs.newTab().setText(R.string.legend_status));tabs.addTab(tabs.newTab().setText(R.string.legend_space));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener(){public void onTabSelected(TabLayout.Tab tab){if(!syncing){tabIndex=tab.getPosition();rebuild();}}public void onTabUnselected(TabLayout.Tab t){}public void onTabReselected(TabLayout.Tab t){}});
    }
    public void render(EventUiState value,int actualLod,int actualRotation){
        boolean open=value.getSheet().getContext()==SheetContext.LEGEND&&!value.getPresentation().isPureMap();
        setVisibility(open?VISIBLE:GONE);state=value;lod=actualLod;rotation=actualRotation;
        if(!open){wasOpen=false;return;}
        if(!wasOpen&&!restorePending)tabIndex=0;restorePending=false;wasOpen=true;
        if(tabIndex>1)tabIndex=1;syncing=true;tabs.selectTab(tabs.getTabAt(tabIndex));syncing=false;rebuild();
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);int n=Math.max(1,Math.min(4,(int)((w-dp(24))/(dp(148)*Math.max(1,getResources().getConfiguration().fontScale)))));if(n!=columns){columns=n;post(()->{rebuild();entries.requestLayout();});}}
    private TextView text(String value,int style){TextView t=new TextView(getContext());TextViewCompat.setTextAppearance(t,style);t.setText(value);return t;}
    private void section(String title){TextView t=text(title,R.style.TextAppearance_LatticeSpace_Label);t.setPadding(0,dp(8),0,dp(8));entries.addView(t,new LayoutParams(-1,-2));}
    private LinearLayout gridRow;private int itemCount;
    private void grid(){gridRow=null;itemCount=0;}
    private void item(String label,String kind,MapVisualState visual,Place sample,Zone zone){
        if(itemCount%columns==0){finishGrid();gridRow=new LinearLayout(getContext());gridRow.setOrientation(HORIZONTAL);LayoutParams row=new LayoutParams(-1,-2);row.bottomMargin=dp(8);entries.addView(gridRow,row);}
        LinearLayout cell=new LinearLayout(getContext());cell.setGravity(Gravity.CENTER_VERTICAL);cell.setMinimumHeight(dp(28));cell.setPadding(0,0,dp(8),0);
        int color=zone==null?RenderPolicy.semanticFill(MapVisualState.NOT_APPLICABLE):RenderPolicy.zoneColor(zone);
        LegendSymbolView swatch=new LegendSymbolView(getContext(),state.getEventData(),kind,visual,sample,color,state.getPresentation().getDisplayMode(),lod,rotation,zone==null?null:zone.getCode());cell.addView(swatch,new LayoutParams(dp(kind.startsWith("route")?32:24),dp(28)));
        TextView caption=text(label,R.style.TextAppearance_LatticeSpace_BodyMedium);caption.setPadding(dp(8),0,0,0);cell.addView(caption,new LayoutParams(0,-2,1));gridRow.addView(cell,new LayoutParams(0,-2,1));itemCount++;
    }
    private void finishGrid(){if(gridRow!=null)while(gridRow.getChildCount()<columns)gridRow.addView(new View(getContext()),new LayoutParams(0,1,1));}
    private void symbol(PlaceSubtype subtype,int label){
        Place sample=null;
        for(Place p:state.getEventData().getFloorPlan().getPlacesById().values())if(p.getSubtype()==subtype){
            if(sample==null)sample=p;
            if(p.getRegistrationConfig()==null||(p.getRegistrationConfig().isRegistrationOpen()&&p.getRegistrationConfig().getInitialAvailableSlots()>0)){sample=p;break;}
        }
        if(sample!=null)item(getContext().getString(label),"function",sample.getType()==PlaceType.FACILITY?MapVisualState.NOT_APPLICABLE:MapVisualState.AVAILABLE,sample,zone(sample));
    }
    private Zone zone(Place p){return state.getEventData().getFloorPlan().getZonesById().get(p.getZoneId());}
    private void rebuild(){
        if(state==null||state.getEventData()==null||!wasOpen)return;
        Object data=state.getEventData();if(lastData==data&&lastRotation==rotation&&lastTab==tabIndex&&lastColumns==columns&&lastRoute==state.getRoute().getActiveRoute())return;
        lastRoute=state.getRoute().getActiveRoute();lastData=data;lastRotation=rotation;lastTab=tabIndex;lastColumns=columns;entries.removeAllViews();grid();
        if(tabIndex==0){
            item(getContext().getString(R.string.legend_available),"state",MapVisualState.AVAILABLE,null,null);
            item(getContext().getString(R.string.selection_selected),"state",MapVisualState.SELECTED,null,null);
            item(getContext().getString(R.string.selection_registered),"state",MapVisualState.REGISTERED,null,null);
            item(getContext().getString(R.string.selection_unavailable),"state",MapVisualState.UNAVAILABLE,null,null);
            item(getContext().getString(R.string.legend_focus),"focus",MapVisualState.AVAILABLE,null,null);
            item(getContext().getString(R.string.t28_outside_results),"dimmed",MapVisualState.AVAILABLE,null,null);
            finishGrid();
        }else{
            if(state.getRoute().getActiveRoute()!=null){section(getContext().getString(R.string.t28_route));grid();item(getContext().getString(R.string.t28_route_line),"routeLine",MapVisualState.NOT_APPLICABLE,null,null);item(getContext().getString(R.string.ui_origin),"routeOrigin",MapVisualState.NOT_APPLICABLE,null,null);item(getContext().getString(R.string.t28_ordered_stop),"routeStop",MapVisualState.NOT_APPLICABLE,null,null);finishGrid();grid();}
            if(getResources().getConfiguration().orientation!=android.content.res.Configuration.ORIENTATION_LANDSCAPE)section(getContext().getString(R.string.legend_types));
            symbol(PlaceSubtype.RESTROOM,R.string.legend_restroom);
            symbol(PlaceSubtype.MEETING_ROOM,R.string.legend_meeting_room);
            symbol(PlaceSubtype.CONFERENCE_HALL,R.string.legend_conference_hall);
            symbol(PlaceSubtype.DINING_AREA,R.string.legend_dining);
            symbol(PlaceSubtype.LOUNGE,R.string.legend_lounge);
            symbol(PlaceSubtype.INFORMATION_DESK,R.string.legend_information);
            symbol(PlaceSubtype.REGISTRATION_DESK,R.string.legend_registration_desk);
            symbol(PlaceSubtype.ENTRANCE,R.string.legend_entrance);
            symbol(PlaceSubtype.EXIT,R.string.legend_exit);
            symbol(PlaceSubtype.FORUM,R.string.legend_forum);
            if(!state.getEventData().getFloorPlan().getObstacles().isEmpty())item(getContext().getString(R.string.legend_restricted),"restricted",MapVisualState.UNAVAILABLE,null,null);
            finishGrid();section(getContext().getString(R.string.legend_zones));grid();
            for(Zone z:state.getEventData().getFloorPlan().getZonesById().values())item(z.getCode()+" · "+z.getDisplayName(),"zone",MapVisualState.NOT_APPLICABLE,null,z);
            finishGrid();
        }
    }
    @Override protected Parcelable onSaveInstanceState(){Saved saved=new Saved(super.onSaveInstanceState());saved.index=tabIndex;saved.open=wasOpen;return saved;}
    @Override protected void onRestoreInstanceState(Parcelable value){if(!(value instanceof Saved)){super.onRestoreInstanceState(value);return;}Saved saved=(Saved)value;super.onRestoreInstanceState(saved.getSuperState());tabIndex=saved.index;restorePending=saved.open;lastTab=-1;post(()->{if(state!=null)render(state,lod,rotation);entries.requestLayout();});}
    public static final class Saved extends BaseSavedState{int index;boolean open;Saved(Parcelable state){super(state);}Saved(Parcel in){super(in);index=in.readInt();open=in.readInt()!=0;}@Override public void writeToParcel(Parcel out,int flags){super.writeToParcel(out,flags);out.writeInt(index);out.writeInt(open?1:0);}public static final Parcelable.Creator<Saved> CREATOR=new Parcelable.Creator<Saved>(){public Saved createFromParcel(Parcel in){return new Saved(in);}public Saved[] newArray(int size){return new Saved[size];}};}
}
