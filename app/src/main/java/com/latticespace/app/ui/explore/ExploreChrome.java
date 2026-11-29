package com.latticespace.app.ui.explore;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import androidx.core.graphics.Insets;
import com.google.android.material.button.MaterialButton;
import com.latticespace.app.R;
import com.latticespace.app.ui.common.UiKit;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.spatial.Zone;
import java.util.function.Consumer;

/** Full-bleed overlays: only children consume touches; snapshots remain in the Activity ViewModel. */
public final class ExploreChrome extends FrameLayout {
 private final LinearLayout searchArea,searchRow;private final FrameLayout controls;private final EditText query;private final MaterialButton clear,filter,personal,full,plus,minus,reset;private final TextView summary;private final LinearLayout summaryRow;private final MaterialButton clearFilters;
 private final Consumer<UiAction> dispatch;private final Runnable showSearch,hideSearch,openPersonal;private final StateProjection projection=new StateProjection();private final PlaceExplorerSheet sheet;private Insets safe=Insets.NONE;private EventUiState state;private boolean syncing,imeVisible;public void setImeVisible(boolean value){imeVisible=value;if(state!=null)render(state);}private View legend;
 public ExploreChrome(Context c,PlaceExplorerSheet sheet,Consumer<UiAction> dispatch,Runnable showSearch,Runnable hideSearch,Runnable openPersonal){super(c);this.sheet=sheet;this.dispatch=dispatch;this.showSearch=showSearch;this.hideSearch=hideSearch;this.openPersonal=openPersonal;setId(R.id.explore_chrome);setClipChildren(false);
  searchArea=UiKit.column(c);searchRow=UiKit.row(c);searchRow.setPadding(UiKit.dp(c,8),0,0,0);searchRow.setBackground(UiKit.surface(c,R.color.surface,4));searchRow.setElevation(UiKit.dp(c,3));ImageView search=new ImageView(c);search.setImageResource(R.drawable.ui_search);searchRow.addView(search,new LinearLayout.LayoutParams(UiKit.dp(c,24),UiKit.dp(c,24)));
  query=UiKit.input(c,c.getString(R.string.ui_search_hint));query.setId(R.id.search_input);query.setSaveEnabled(false);query.setBackground(null);query.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_FLAG_NO_FULLSCREEN);searchRow.addView(query,new LinearLayout.LayoutParams(0,UiKit.dp(c,56),1));
  clear=UiKit.icon(c,R.drawable.ui_close,c.getString(R.string.ui_clear_query),()->dispatch.accept(new ClearQuery()));searchRow.addView(clear,new LinearLayout.LayoutParams(UiKit.dp(c,48),UiKit.dp(c,48)));filter=UiKit.icon(c,R.drawable.ui_filter,c.getString(R.string.ui_filter),()->{hideKeyboard();hideSearch.run();dispatch.accept(new OpenFilter());});filter.setId(R.id.filter_button);searchRow.addView(filter,new LinearLayout.LayoutParams(UiKit.dp(c,48),UiKit.dp(c,48)));searchArea.addView(searchRow,new LinearLayout.LayoutParams(-1,UiKit.dp(c,56)));
  summary=UiKit.text(c,"",R.style.TextAppearance_LatticeSpace_Caption);summary.setId(R.id.filter_summary);summary.setBackground(UiKit.surface(c,R.color.surface,4));summary.setOnClickListener(v->{hideSearch.run();dispatch.accept(new OpenFilter());});summary.setMaxLines(2);summary.setEllipsize(android.text.TextUtils.TruncateAt.END);summary.setMinHeight(UiKit.dp(c,48));summary.setGravity(Gravity.CENTER_VERTICAL);summary.setPadding(UiKit.dp(c,8),0,0,0);
  summaryRow=UiKit.row(c);summaryRow.addView(summary,new LinearLayout.LayoutParams(0,-2,1));clearFilters=UiKit.icon(c,R.drawable.ui_close,c.getString(R.string.ui_clear_filters),()->{hideKeyboard();dispatch.accept(new ClearAppliedFilters());});summaryRow.addView(clearFilters,new LinearLayout.LayoutParams(UiKit.dp(c,48),UiKit.dp(c,48)));searchArea.addView(summaryRow,new LinearLayout.LayoutParams(-1,-2));addView(searchArea,new FrameLayout.LayoutParams(-1,-2));
  personal=UiKit.icon(c,R.drawable.ui_person,c.getString(R.string.ui_personal),()->{hideKeyboard();openPersonal.run();});personal.setId(R.id.personal_button);personal.setBackgroundTintList(android.content.res.ColorStateList.valueOf(c.getColor(R.color.brand_primary)));personal.setIconTint(android.content.res.ColorStateList.valueOf(Color.WHITE));addView(personal,new FrameLayout.LayoutParams(UiKit.dp(c,48),UiKit.dp(c,48),Gravity.TOP|Gravity.END));
  controls=new FrameLayout(c);controls.setClipChildren(false);controls.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);controls.setId(R.id.map_controls);full=control(R.id.control_fullscreen,R.drawable.ui_fullscreen,R.string.ui_fullscreen,()->{hideKeyboard();dispatch.accept(new TogglePureMap());});plus=control(R.id.control_zoom_in,R.drawable.ui_plus,R.string.ui_zoom_in,()->{});minus=control(R.id.control_zoom_out,R.drawable.ui_minus,R.string.ui_zoom_out,()->{});reset=control(R.id.control_reset,R.drawable.ui_reset,R.string.ui_reset,()->dispatch.accept(new ResetViewport()));
  plus.setOnClickListener(v->dispatch.accept(new ZoomViewport(1.25)));minus.setOnClickListener(v->dispatch.accept(new ZoomViewport(1/1.25)));
  addView(controls,new FrameLayout.LayoutParams(UiKit.dp(c,240),UiKit.dp(c,240)));UiKit.watch(query,text->{if(!syncing&&state!=null&&!text.equals(state.getDiscovery().getQueryText())){showSearch.run();dispatch.accept(new UpdateQuery(text));}});query.setOnClickListener(v->showSearch.run());
  reopenResultsOnInitialTouch();
  query.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_SEARCH){hideKeyboard();return true;}return false;});
 }
 // The platform EditText retains its own touch/IME handling (return false).
 // The fallback invokes the existing accessibility click action, never a separate action.
 @android.annotation.SuppressLint("ClickableViewAccessibility")
 private void reopenResultsOnInitialTouch(){
  query.setOnTouchListener((v,event)->{if(event.getActionMasked()==MotionEvent.ACTION_UP&&!sheet.isSearchRequested())v.performClick();return false;});
 }
 private MaterialButton control(int id,int icon,int label,Runnable click){MaterialButton b=UiKit.icon(getContext(),icon,getContext().getString(label),click);b.setId(id);b.setBackground(new android.graphics.drawable.InsetDrawable(UiKit.surface(getContext(),R.color.surface,4),UiKit.dp(getContext(),12)));b.setBackgroundTintList(null);b.setIconSize(UiKit.dp(getContext(),16));b.setPadding(UiKit.dp(getContext(),16),0,UiKit.dp(getContext(),16),0);b.setElevation(UiKit.dp(getContext(),1));controls.addView(b,new FrameLayout.LayoutParams(UiKit.dp(getContext(),48),UiKit.dp(getContext(),48)));return b;}
 public void attachLegend(View v){legend=v;((ViewGroup)v.getParent()).removeView(v);v.setTranslationX(0);v.setTranslationY(0);controls.addView(v,3,new FrameLayout.LayoutParams(UiKit.dp(getContext(),48),UiKit.dp(getContext(),48)));}
 public void setSafeInsets(Insets value){safe=value;position();}
 public int getContentTop(){return searchArea.getVisibility()==VISIBLE?Math.round(searchArea.getY())+searchArea.getMeasuredHeight()+UiKit.dp(getContext(),8):safe.top;}
 public void hideKeyboard(){query.clearFocus();((InputMethodManager)getContext().getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(query.getWindowToken(),0);}
 public void render(EventUiState value){state=value;plus.setEnabled(value.getViewport().getRelativeZoom()<8);minus.setEnabled(value.getViewport().getRelativeZoom()>.8);plus.setAlpha(plus.isEnabled()?1:.38f);minus.setAlpha(minus.isEnabled()?1:.38f);boolean pure=value.getPresentation().isPureMap(),ready=value.getLoadStatus()==LoadStatus.READY;searchArea.setVisibility(ready&&!pure?VISIBLE:GONE);personal.setVisibility(ready&&!pure&&!imeVisible?VISIBLE:GONE);controls.setVisibility(ready&&!imeVisible?VISIBLE:GONE);plus.setVisibility(pure?GONE:VISIBLE);minus.setVisibility(pure?GONE:VISIBLE);reset.setVisibility(pure?GONE:VISIBLE);if(legend!=null)legend.setVisibility(pure?GONE:VISIBLE);full.setContentDescription(getContext().getString(pure?R.string.ui_exit_fullscreen:R.string.ui_fullscreen));
  if(!query.getText().toString().equals(value.getDiscovery().getQueryText())){syncing=true;int end=value.getDiscovery().getQueryText().length();query.setText(value.getDiscovery().getQueryText());query.setSelection(end);syncing=false;}clear.setVisibility(query.length()>0?VISIBLE:GONE);
  FilterCriteria f=value.getDiscovery().getAppliedFilters();int n=f.getZoneIds().size()+f.getTypes().size()+f.getStatuses().size();summaryRow.setVisibility(n>0?VISIBLE:GONE);String applied=appliedSummary(value);summary.setText(applied);summary.setContentDescription(applied+". "+getContext().getString(R.string.t28_review_filters));filter.setIconTint(android.content.res.ColorStateList.valueOf(getContext().getColor(n>0?R.color.brand_accent:R.color.brand_primary)));
  position();
 }
 private String appliedSummary(EventUiState s){
  FilterCriteria f=s.getDiscovery().getAppliedFilters();java.util.List<String> parts=new java.util.ArrayList<>(),zones=new java.util.ArrayList<>();
  if(s.getEventData()!=null)for(Zone z:s.getEventData().getFloorPlan().getZonesById().values())if(f.getZoneIds().contains(z.getId()))zones.add(z.getCode());
  if(!zones.isEmpty())parts.add(getContext().getString(R.string.t28_zone_summary,android.text.TextUtils.join(", ",zones)));
  for(com.latticespace.app.domain.model.place.PlaceType type:com.latticespace.app.domain.model.place.PlaceType.values())if(f.getTypes().contains(type)){
   int label=type==com.latticespace.app.domain.model.place.PlaceType.BOOTH?R.string.selection_booth:type==com.latticespace.app.domain.model.place.PlaceType.CONFERENCE?R.string.selection_conference:type==com.latticespace.app.domain.model.place.PlaceType.MEETING?R.string.selection_meeting:type==com.latticespace.app.domain.model.place.PlaceType.DEMONSTRATION?R.string.selection_demo:R.string.selection_facility;parts.add(getContext().getString(label));
  }
  for(FilterStatus status:FilterStatus.values())if(f.getStatuses().contains(status))parts.add(getContext().getString(status==FilterStatus.AVAILABLE?R.string.legend_available:status==FilterStatus.SELECTED?R.string.selection_selected:status==FilterStatus.REGISTERED?R.string.selection_registered:R.string.selection_unavailable));
  parts.add(getContext().getString(R.string.ui_result_count,projection.discover(s,false).getCount()));return android.text.TextUtils.join(" · ",parts);
 }
 @Override protected void onMeasure(int widthSpec,int heightSpec){int w=MeasureSpec.getSize(widthSpec),h=MeasureSpec.getSize(heightSpec);boolean landscape=w>h;int target=UiKit.dp(getContext(),48),margin=UiKit.dp(getContext(),16);int usable=w-safe.left-safe.right;FrameLayout.LayoutParams searchParams=(FrameLayout.LayoutParams)searchArea.getLayoutParams();searchParams.width=Math.max(target*3,landscape?Math.min(UiKit.dp(getContext(),320),usable-target-3*margin):usable-target-UiKit.dp(getContext(),8)-2*margin);searchParams.height=LayoutParams.WRAP_CONTENT;int height=UiKit.dp(getContext(),landscape?48:56);searchRow.getLayoutParams().height=height;query.getLayoutParams().height=height;super.onMeasure(widthSpec,heightSpec);}
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);if(getContext() instanceof com.latticespace.app.ui.MainActivity)((com.latticespace.app.ui.MainActivity)getContext()).refreshMapContentFrame();}
 @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);position();}
 public void position(){if(getWidth()==0)return;int margin=UiKit.dp(getContext(),16),target=UiKit.dp(getContext(),48),gap=UiKit.dp(getContext(),8);int usable=getWidth()-safe.left-safe.right;boolean landscape=getWidth()>getHeight();int width=landscape?Math.min(UiKit.dp(getContext(),320),usable-target-3*margin):usable-target-gap-2*margin;
  searchArea.setTranslationX(safe.left+margin);searchArea.setTranslationY(safe.top+margin);personal.setTranslationX(-safe.right-margin);personal.setTranslationY(safe.top+margin);
  boolean pure=state!=null&&state.getPresentation().isPureMap();int bottom=getHeight()-safe.bottom-margin,edge=getWidth()-safe.right-margin;int minimumTop=safe.top+margin+(searchArea.getVisibility()==VISIBLE?Math.max(searchArea.getHeight(),UiKit.dp(getContext(),landscape?48:56)):0)+gap;
  if(sheet.isShown()&&sheet.getHeight()>0){
   int clearance=UiKit.dp(getContext(),12),above=Math.min(bottom,Math.round(sheet.getY())-clearance);
   // Prefer the device's right edge once the lowered sheet leaves room for a row.
   // Tall end sheets still use the free space to their left; slide callbacks re-evaluate it.
   if(landscape&&above-minimumTop>=target)bottom=above;
   else if(sheet.getX()>safe.left+target+clearance)edge=Math.round(sheet.getX())-clearance;
   else bottom=above;
  }
  int count=pure?1:5;boolean horizontal=bottom-minimumTop<target*count;int cw=target*(horizontal?count:1),ch=target*(horizontal?1:count);
  // Keep container dimensions stable while arranging the same five 48dp targets.
  // Only actual child targets consume touch; transparent space passes to the Canvas/sheet.
  for(int i=0;i<controls.getChildCount();i++){View child=controls.getChildAt(i);child.setTranslationX(horizontal?i*target:0);child.setTranslationY(horizontal?0:i*target);}
  float x=Math.max(safe.left+margin,edge-cw),y=Math.max(minimumTop,bottom-ch);if(controls.getTranslationX()!=x)controls.setTranslationX(x);if(controls.getTranslationY()!=y)controls.setTranslationY(y);

 }
}
