package com.latticespace.app.ui.explore;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.*;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.widget.TextViewCompat;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.google.android.material.tabs.TabLayout;
import com.latticespace.app.R;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.spatial.Place;
import java.util.*;
import java.util.function.Consumer;

/** One non-modal contextual container. Renders snapshots; owns no writable Selection. */
public final class PlaceExplorerSheet extends LinearLayout {
    private final StateProjection projection=new StateProjection();
    private final StateReducer guards=new StateReducer();
    private Consumer<UiAction> action;
    private LinearLayout header,content;
    private View scroll;
    private MaterialButton add,mini,routeMini;
    private View miniRow;
    private TabLayout tabs;
    private LegendPanel legend;
    private ContextPanels panels;
    private boolean searchRequested,behaviorSync;
    private int lastBehaviorTarget=-1;
    private Runnable positionChanged;
    public void setOnPositionChanged(Runnable callback){positionChanged=callback;}
    private Insets overlaySafe=Insets.NONE;
    public void setSearchRequested(boolean value){searchRequested=value;if(legendState!=null)render(legendState);}
    public boolean isSearchRequested(){return searchRequested;}
    public void setOverlayInsets(Insets value){overlaySafe=value;updateFrame();}
    private boolean legendMode;
    private int legendLod,legendRotation;
    private EventUiState legendState;
    private boolean rendering,miniMode,selectedTab;
    private int maxContentHeight=Integer.MAX_VALUE;
    private Insets safe=Insets.NONE;
    private Object lastData,lastVisitor,lastDiscovery;
    private String lastFocus;
    private SheetTab lastTab;
    private final View.OnLayoutChangeListener parentLayout=(v,l,t,r,b,ol,ot,or,ob)->updateFrame();

    public PlaceExplorerSheet(Context context,AttributeSet attrs){super(context,attrs);}
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    @Override protected void onFinishInflate(){
        super.onFinishInflate();header=findViewById(R.id.selection_header);content=findViewById(R.id.selection_content);scroll=findViewById(R.id.selection_scroll);add=findViewById(R.id.selection_add);mini=findViewById(R.id.selection_mini);miniRow=findViewById(R.id.combined_mini);routeMini=findViewById(R.id.route_mini);routeMini.setOnClickListener(v->emit(new ShowRouteOverview()));tabs=findViewById(R.id.selection_tabs);
        legend=findViewById(R.id.legend_panel);legend.setOnAction(this::emit);
        panels=new ContextPanels(getContext(),this::emit,()->{setSearchRequested(false);View q=getRootView().findViewById(R.id.search_input);if(q!=null)q.clearFocus();((android.view.inputmethod.InputMethodManager)getContext().getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(getWindowToken(),0);});panels.setId(R.id.context_panels);panels.setVisibility(GONE);addView(panels,new LayoutParams(-1,0,1));
        findViewById(R.id.sheet_handle).setOnClickListener(v->{if(legendState!=null)emit(new SetSheetHeight(legendState.getSheet().getHeight()==SheetHeight.EXPANDED?SheetHeight.COLLAPSED:SheetHeight.EXPANDED));});
        MaterialShapeDrawable background=new MaterialShapeDrawable(ShapeAppearanceModel.builder().setTopLeftCornerSize(dp(12)).setTopRightCornerSize(dp(12)).build());background.setFillColor(ColorStateList.valueOf(getContext().getColor(R.color.surface)));setBackground(background);
        tabs.addTab(tabs.newTab().setText(R.string.selection_info));tabs.addTab(tabs.newTab().setText(getContext().getString(R.string.selection_tab,0)));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener(){public void onTabSelected(TabLayout.Tab tab){if(!rendering)emit(new SetSheetTab(tab.getPosition()==0?SheetTab.INFO:SheetTab.SELECTED));}public void onTabUnselected(TabLayout.Tab tab){}public void onTabReselected(TabLayout.Tab tab){}});
        mini.setOnClickListener(v->emit(new ShowSelected()));findViewById(R.id.selection_close).setOnClickListener(v->emit(new ClearFocus()));
    }
    public void setOnAction(@Nullable Consumer<UiAction> listener){action=listener;}
    private void emit(UiAction value){if(action!=null)action.accept(value);}
    public void setLegendPresentation(int lod,int rotation){legendLod=lod;legendRotation=rotation;if(legendState!=null)legend.render(legendState,lod,rotation);}
    public void setSafeInsets(Insets insets){if(!safe.equals(insets)){safe=insets;updateFrame();}}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();((View)getParent()).addOnLayoutChangeListener(parentLayout);updateFrame();BottomSheetBehavior<PlaceExplorerSheet> b=BottomSheetBehavior.from(this);b.addBottomSheetCallback(behaviorCallback);}
    private final BottomSheetBehavior.BottomSheetCallback behaviorCallback=new BottomSheetBehavior.BottomSheetCallback(){public void onSlide(View v,float offset){if(positionChanged!=null)positionChanged.run();}public void onStateChanged(View v,int next){if(legendState==null||(legendMode&&getResources().getConfiguration().orientation!=android.content.res.Configuration.ORIENTATION_LANDSCAPE)||panels.getVisibility()==VISIBLE)return;if(next==BottomSheetBehavior.STATE_EXPANDED||next==BottomSheetBehavior.STATE_COLLAPSED){lastBehaviorTarget=next;SheetHeight height=next==BottomSheetBehavior.STATE_EXPANDED?SheetHeight.EXPANDED:SheetHeight.COLLAPSED;if(legendState.getSheet().getHeight()!=height){behaviorSync=true;emit(new SetSheetHeight(height));behaviorSync=false;}}}};
    @Override protected void onDetachedFromWindow(){BottomSheetBehavior.from(this).removeBottomSheetCallback(behaviorCallback);((View)getParent()).removeOnLayoutChangeListener(parentLayout);super.onDetachedFromWindow();}
    private void updateFrame(){
        setTranslationY(-Math.max(0,overlaySafe.bottom-safe.bottom));
        if(!(getParent() instanceof View))return;View parent=(View)getParent();int pw=parent.getMeasuredWidth(),ph=parent.getMeasuredHeight();int w=pw-safe.left-safe.right,h=ph-safe.top-Math.max(safe.bottom,overlaySafe.bottom);if(w<=0||h<=0)return;
        boolean landscape=pw>ph;
        boolean end=landscape&&Math.min(dp(480),w*.45f)>=dp(280);
        int width=end?Math.min(dp(480),(int)(w*.45f)):w;
        boolean compactLegend=legendMode&&landscape;
        boolean contextMode=panels!=null&&panels.getVisibility()==VISIBLE;
        int cap=miniMode?dp(64):compactLegend?(int)(h*.6f):(int)(h*(legendMode?.4f:searchRequested?.4f:.6f));
        // Preserve readable type and 48dp actions on short screens; content then scrolls.
        if(!miniMode&&!compactLegend)cap=Math.min(end?h:(int)(h*.6f),Math.max(dp(legendMode?240:176),cap));
        if(end&&!legendMode&&!miniMode&&!searchRequested&&legendState!=null&&(legendState.getSheet().getContext()==SheetContext.FILTER||legendState.getSheet().getContext()==SheetContext.ROUTE_PLANNER||legendState.getSheet().getContext()==SheetContext.ROUTE_OVERVIEW||legendState.getSheet().getHeight()==SheetHeight.EXPANDED))cap=(int)(h*.85f);
        if(end&&searchRequested&&overlaySafe.bottom>safe.bottom)cap=(int)(h*.85f);
        if(end&&!miniMode)cap=Math.min(cap,Math.max(dp(176),ph-safe.top-dp(76)-safe.bottom));
        cap+=safe.bottom;
        if(getPaddingBottom()!=safe.bottom)setPadding(0,0,0,safe.bottom);
        if(cap!=maxContentHeight){maxContentHeight=cap;requestLayout();}
        CoordinatorLayout.LayoutParams lp=(CoordinatorLayout.LayoutParams)getLayoutParams();
        if(lp.width!=width||lp.leftMargin!=safe.left||lp.rightMargin!=safe.right||lp.bottomMargin!=0||lp.topMargin!=0){lp.width=width;lp.gravity=Gravity.TOP|Gravity.END;lp.setMargins(safe.left,0,safe.right,0);setLayoutParams(lp);}
        BottomSheetBehavior<PlaceExplorerSheet> behavior=BottomSheetBehavior.from(this);
        boolean info=!legendMode&&!contextMode&&!miniMode;
        behavior.setDraggable(info||compactLegend);behavior.setPeekHeight(compactLegend?(int)(h*.3f)+safe.bottom:info&&!selectedTab?Math.min(cap,Math.max((int)(h*.3f),dp(280))+safe.bottom):cap);
        if(legendState!=null&&!behaviorSync){int target=(info||compactLegend)&&legendState.getSheet().getHeight()==SheetHeight.EXPANDED?BottomSheetBehavior.STATE_EXPANDED:BottomSheetBehavior.STATE_COLLAPSED;if(lastBehaviorTarget!=target){lastBehaviorTarget=target;behavior.setState(target);}}
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        updateFrame();
        int width=MeasureSpec.getSize(widthSpec);
        if(getParent() instanceof View){View p=(View)getParent();int usable=p.getMeasuredWidth()-safe.left-safe.right;
            if(p.getMeasuredWidth()>p.getMeasuredHeight()&&Math.min(dp(480),usable*.45f)>=dp(280))width=Math.min(width,Math.min(dp(480),(int)(usable*.45f)));
        }
        super.onMeasure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.min(MeasureSpec.getSize(heightSpec),maxContentHeight),MeasureSpec.AT_MOST));
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);if(getParent() instanceof CoordinatorLayout)updateFrame();}

    public void render(EventUiState state){
        if(state.getSheet().getContext()==SheetContext.FILTER||state.getSheet().getContext()==SheetContext.LEGEND||state.getSheet().getContext()==SheetContext.ROUTE_PLANNER||state.getSheet().getContext()==SheetContext.ROUTE_OVERVIEW)searchRequested=false;
        legendState=state;legendMode=state.getSheet().getContext()==SheetContext.LEGEND;
        legend.render(state,legendLod,legendRotation);
        boolean hasData=state.getEventData()!=null;
        boolean contextMode=hasData&&(state.getSheet().getContext()==SheetContext.FILTER||state.getSheet().getContext()==SheetContext.ROUTE_PLANNER||state.getSheet().getContext()==SheetContext.ROUTE_OVERVIEW||searchRequested&&!legendMode);
        boolean visible=hasData&&!state.getPresentation().isPureMap()&&(contextMode||state.getSheet().getHeight()!=SheetHeight.HIDDEN&&(state.getSheet().getContext()==SheetContext.PLACE_EXPLORER||legendMode||state.getSheet().getHeight()==SheetHeight.MINI));
        setVisibility(visible?VISIBLE:GONE);if(!visible)return;
        panels.setVisibility(contextMode?VISIBLE:GONE);findViewById(R.id.sheet_handle).setVisibility(contextMode||legendMode||state.getSheet().getHeight()==SheetHeight.MINI?GONE:VISIBLE);
        if(contextMode){miniMode=false;selectedTab=false;legend.setVisibility(GONE);header.setVisibility(GONE);scroll.setVisibility(GONE);miniRow.setVisibility(GONE);panels.render(state,state.getSheet().getContext()==SheetContext.FILTER?"FILTER":state.getSheet().getContext()==SheetContext.ROUTE_PLANNER?"ROUTE_PLANNER":state.getSheet().getContext()==SheetContext.ROUTE_OVERVIEW?"ROUTE_OVERVIEW":"SEARCH");updateFrame();return;}
        if(legendMode){miniMode=false;selectedTab=false;header.setVisibility(GONE);scroll.setVisibility(GONE);miniRow.setVisibility(GONE);updateFrame();return;}
        miniMode=state.getSheet().getHeight()==SheetHeight.MINI;selectedTab=state.getSheet().getTab()==SheetTab.SELECTED;
        header.setVisibility(miniMode?GONE:VISIBLE);scroll.setVisibility(miniMode?GONE:VISIBLE);miniRow.setVisibility(miniMode?VISIBLE:GONE);mini.setVisibility(miniMode&&!state.getVisitor().getSelectedIds().isEmpty()?VISIBLE:GONE);routeMini.setVisibility(miniMode&&state.getRoute().getActiveRoute()!=null?VISIBLE:GONE);if(state.getRoute().getActiveRoute()!=null)routeMini.setText(getContext().getString(R.string.ui_route_mini,state.getRoute().getActiveRoute().getTotalDistance()));
        int count=state.getVisitor().getSelectedIds().size();String countText=getContext().getString(R.string.selection_tab,count);if(!countText.contentEquals(mini.getText()))mini.setText(countText);
        rendering=true;tabs.getTabAt(1).setText(countText);tabs.selectTab(tabs.getTabAt(selectedTab?1:0));rendering=false;
        String focusedId=state.getSheet().getFocusedPlaceId();Place focused=focusedId==null?null:state.getEventData().getFloorPlan().getPlacesById().get(focusedId);
        FeedbackCode error=focused==null?FeedbackCode.INVALID_PLACE:guards.addSelectionError(state,focusedId);
        add.setEnabled(focused!=null&&error==null);add.setContentDescription(focused==null?getContext().getString(R.string.selection_no_focus):getContext().getString(R.string.selection_add,compactCode(focused))+(error==null?"":". "+errorText(error)));
        add.setOnClickListener(focused==null?null:v->emit(new AddSelection(focused.getId())));
        if(lastData!=state.getEventData()||lastVisitor!=state.getVisitor()||lastDiscovery!=state.getDiscovery()||!Objects.equals(lastFocus,focusedId)||lastTab!=state.getSheet().getTab()){
            content.removeAllViews();
            if(selectedTab){List<Place> selected=projection.selected(state);if(!selected.isEmpty()){com.latticespace.app.ui.common.UiKit.action(content,getContext().getString(R.string.ui_clear_all),false,()->emit(new ClearSelection()));com.latticespace.app.ui.common.UiKit.action(content,getContext().getString(R.string.ui_route_planner),false,()->{com.latticespace.app.ui.common.RouteActions.selected(getContext(),legendState,this::emit);});}if(selected.isEmpty())text(content,getContext().getString(R.string.selection_empty),R.style.TextAppearance_LatticeSpace_BodyMedium);else for(int i=0;i<selected.size();i++)row(state,selected.get(i),i+1);}
            else if(focused==null)text(content,getContext().getString(R.string.selection_no_focus),R.style.TextAppearance_LatticeSpace_BodyMedium);
            else {text(content,focused.getDisplayName(),R.style.TextAppearance_LatticeSpace_TitleLarge);TextView meta=text(content,metadata(focused),R.style.TextAppearance_LatticeSpace_BodyMedium);meta.setTextColor(getContext().getColor(R.color.brand_secondary));TextView status=text(content,status(state,focused),R.style.TextAppearance_LatticeSpace_Label);status.setPadding(0,dp(12),0,dp(4));if(error==FeedbackCode.OUTSIDE_FILTER)text(content,errorText(error),R.style.TextAppearance_LatticeSpace_Caption);details(state,focused);}
            lastData=state.getEventData();lastVisitor=state.getVisitor();lastDiscovery=state.getDiscovery();lastFocus=focusedId;lastTab=state.getSheet().getTab();
        }
        updateFrame();
    }
    private void details(EventUiState state,Place place){
        boolean registrable=place.getCapabilities().isRegistrable();
        com.latticespace.app.domain.model.registration.RegistrationStatus registration=state.getVisitor().status(place.getId());
        boolean registered=registration==com.latticespace.app.domain.model.registration.RegistrationStatus.REGISTERED;
        Integer slots=registrable?projection.remainingSlots(state,place.getId()):null;
        if(registrable)text(content,getContext().getString(R.string.ui_remaining,slots,place.getRegistrationConfig().getTotalCapacity()),R.style.TextAppearance_LatticeSpace_Label);
        LinearLayout actions=com.latticespace.app.ui.common.UiKit.row(getContext());
        if(registrable){int label=registered?R.string.ui_cancel_registration:registration==com.latticespace.app.domain.model.registration.RegistrationStatus.CANCELLED?R.string.ui_reregister:R.string.ui_register;
            com.google.android.material.button.MaterialButton button=com.latticespace.app.ui.common.UiKit.button(getContext(),getContext().getString(label),true,()->emit(registered?new RequestCancel(place.getId()):new RequestRegister(place.getId())));button.setEnabled(registered||place.getRegistrationConfig().isRegistrationOpen()&&slots!=null&&slots>0);actions.addView(button,new LayoutParams(0,dp(48),1));}
        com.google.android.material.button.MaterialButton locate=com.latticespace.app.ui.common.UiKit.icon(getContext(),R.drawable.ui_locate,getContext().getString(R.string.ui_locate),()->emit(new Locate(place.getId())));actions.addView(locate,new LayoutParams(registrable?dp(48):0,dp(48),registrable?0:1));
        if(place.getCapabilities().isNavigable()){com.google.android.material.button.MaterialButton route=com.latticespace.app.ui.common.UiKit.icon(getContext(),R.drawable.ui_route,getContext().getString(R.string.ui_directions),()->{com.latticespace.app.ui.common.RouteActions.directions(getContext(),()->legendState,this::emit,place.getId());});actions.addView(route,new LayoutParams(registrable?dp(48):0,dp(48),registrable?0:1));}content.addView(actions,new LayoutParams(-1,-2));
        if(registrable&&!registered&&(!place.getRegistrationConfig().isRegistrationOpen()||slots==0))text(content,getContext().getString(place.getRegistrationConfig().isRegistrationOpen()?R.string.ui_sold_out:R.string.ui_registration_closed),R.style.TextAppearance_LatticeSpace_Caption);
        if(registration==com.latticespace.app.domain.model.registration.RegistrationStatus.CANCELLED)text(content,getContext().getString(R.string.ui_cancelled),R.style.TextAppearance_LatticeSpace_Caption);
        com.latticespace.app.ui.common.UiKit.divider(content);com.latticespace.app.ui.common.UiKit.section(content,getContext().getString(R.string.ui_description));text(content,place.getDetails().getDescription(),R.style.TextAppearance_LatticeSpace_BodyMedium);
        if(place.getDetails().getExhibitorId()!=null){com.latticespace.app.domain.model.exhibitor.ExhibitorProfile e=state.getEventData().getExhibitorsById().get(place.getDetails().getExhibitorId());com.latticespace.app.ui.common.UiKit.section(content,getContext().getString(R.string.ui_organizer));text(content,e.getName()+" · "+e.getIndustry(),R.style.TextAppearance_LatticeSpace_BodyMedium);}
        if(place.getDetails().getOpeningHours()!=null){com.latticespace.app.ui.common.UiKit.section(content,getContext().getString(R.string.ui_hours));text(content,place.getDetails().getOpeningHours().getOpensAt()+" – "+place.getDetails().getOpeningHours().getClosesAt(),R.style.TextAppearance_LatticeSpace_BodyMedium);}
        if(!place.getDetails().getTags().isEmpty())text(content,android.text.TextUtils.join(" · ",place.getDetails().getTags()),R.style.TextAppearance_LatticeSpace_Caption);
    }
    private void row(EventUiState state,Place place,int index){
        LinearLayout row=new LinearLayout(getContext());row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(72));
        TextView number=new TextView(getContext());TextViewCompat.setTextAppearance(number,R.style.TextAppearance_LatticeSpace_Label);number.setText(String.valueOf(index));number.setGravity(Gravity.CENTER);number.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.map_selected)));row.addView(number,new LayoutParams(dp(32),dp(48)));
        LinearLayout labels=new LinearLayout(getContext());labels.setOrientation(VERTICAL);labels.setPadding(dp(12),dp(8),dp(8),dp(8));text(labels,place.getDisplayName(),R.style.TextAppearance_LatticeSpace_TitleMedium);TextView metadata=text(labels,metadata(place),R.style.TextAppearance_LatticeSpace_Caption);metadata.setTextColor(getContext().getColor(R.color.brand_secondary));text(labels,status(state,place),R.style.TextAppearance_LatticeSpace_Caption);if(!projection.discover(state,false).getMatchedIds().contains(place.getId()))text(labels,errorText(FeedbackCode.OUTSIDE_FILTER),R.style.TextAppearance_LatticeSpace_Caption);row.addView(labels,new LayoutParams(0,LayoutParams.WRAP_CONTENT,1));
        MaterialButton remove=new MaterialButton(getContext(),null,androidx.appcompat.R.attr.borderlessButtonStyle);remove.setText(R.string.selection_cross);remove.setTextSize(24);remove.setPadding(0,0,0,0);remove.setMinWidth(dp(48));remove.setMinimumWidth(dp(48));remove.setContentDescription(getContext().getString(R.string.selection_remove,compactCode(place)));remove.setOnClickListener(v->emit(new RemoveSelection(place.getId())));com.google.android.material.button.MaterialButton locate=com.latticespace.app.ui.common.UiKit.icon(getContext(),R.drawable.ui_locate,getContext().getString(R.string.ui_locate),()->emit(new Locate(place.getId())));row.addView(locate,new LayoutParams(dp(48),dp(48)));row.addView(remove,new LayoutParams(dp(48),dp(48)));content.addView(row,new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.WRAP_CONTENT));View divider=new View(getContext());divider.setBackgroundColor(getContext().getColor(R.color.brand_neutral));content.addView(divider,new LayoutParams(LayoutParams.MATCH_PARENT,dp(1)));
    }
    private TextView text(LinearLayout parent,String value,int appearance){TextView view=new TextView(getContext());TextViewCompat.setTextAppearance(view,appearance);view.setText(value);parent.addView(view,new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.WRAP_CONTENT));return view;}
    public static String compactCode(Place p){return com.latticespace.app.ui.map.RenderPolicy.compactCode(p.getCode());}
    private String metadata(Place p){int type;switch(p.getType()){case BOOTH:type=R.string.selection_booth;break;case CONFERENCE:type=R.string.selection_conference;break;case MEETING:type=R.string.selection_meeting;break;case DEMONSTRATION:type=R.string.selection_demo;break;default:type=R.string.selection_facility;}return getContext().getString(R.string.selection_metadata,compactCode(p),getContext().getString(type),p.getZoneId().substring(5).toUpperCase(Locale.ROOT));}
    private String status(EventUiState state,Place p){int resource;switch(projection.visual(state,p.getId())){case AVAILABLE:resource=R.string.selection_available;break;case SELECTED:resource=R.string.selection_selected;break;case REGISTERED:resource=R.string.selection_registered;break;case UNAVAILABLE:resource=R.string.selection_unavailable;break;default:resource=R.string.selection_facility;}String result=getContext().getString(resource);return projection.visual(state,p.getId())==MapVisualState.NOT_APPLICABLE&&state.getVisitor().getSelectedIds().contains(p.getId())?getContext().getString(R.string.selection_status_selected,result):result;}
    public String errorText(FeedbackCode code){int id;switch(code){case NOT_SELECTABLE:id=R.string.selection_not_selectable;break;case OUTSIDE_FILTER:id=R.string.selection_outside;break;case ALREADY_SELECTED:id=R.string.selection_selected;break;case ALREADY_REGISTERED:id=R.string.selection_registered;break;case NO_SLOTS:case REGISTRATION_CLOSED:id=R.string.selection_unavailable;break;case NOT_READY:id=R.string.selection_not_ready;break;default:id=R.string.selection_invalid;}return getContext().getString(id);}
}
