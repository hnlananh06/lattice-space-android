package com.latticespace.app.t18;

import static org.junit.Assert.*;
import android.content.pm.ActivityInfo;
import android.os.SystemClock;
import android.view.*;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.google.android.material.tabs.TabLayout;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.map.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.spatial.Place;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SelectionUiInstrumentedTest {
    private void ready(ActivityScenario<MainActivity> scenario)throws Exception{
        CountDownLatch done=new CountDownLatch(1);AtomicReference<EventUiState> latest=new AtomicReference<>();scenario.onActivity(a->a.getEventViewModel().getState().observe(a,s->{latest.set(s);if(s.getLoadStatus()==LoadStatus.READY||s.getLoadStatus()==LoadStatus.ERROR)done.countDown();}));assertTrue("load completion: "+(latest.get()==null?"none":latest.get().getLoadStatus()),done.await(30,TimeUnit.SECONDS));scenario.onActivity(a->assertEquals(LoadStatus.READY,a.getEventViewModel().getState().getValue().getLoadStatus()));frame(scenario);
    }
    private void frame(ActivityScenario<MainActivity> scenario)throws Exception{CountDownLatch done=new CountDownLatch(1);scenario.onActivity(a->a.findViewById(R.id.spatial_map).postOnAnimation(()->a.findViewById(R.id.spatial_map).post(done::countDown)));assertTrue(done.await(5,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();}
    private EventUiState state(MainActivity a){return a.getEventViewModel().getState().getValue();}
    private Place place(MainActivity a,String code){return state(a).getEventData().getFloorPlan().getPlacesById().values().stream().filter(p->p.getCode().equals(code)).findFirst().get();}
    private void pointer(long down,int action,float x,float y){MotionEvent.PointerProperties property=new MotionEvent.PointerProperties();property.id=0;property.toolType=MotionEvent.TOOL_TYPE_FINGER;MotionEvent.PointerCoords coord=new MotionEvent.PointerCoords();coord.x=x;coord.y=y;coord.pressure=1;coord.size=1;MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,1,new MotionEvent.PointerProperties[]{property},new MotionEvent.PointerCoords[]{coord},0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);InstrumentationRegistry.getInstrumentation().sendPointerSync(e);e.recycle();}
    private void tap(float x,float y){long down=SystemClock.uptimeMillis();pointer(down,MotionEvent.ACTION_DOWN,x,y);pointer(down,MotionEvent.ACTION_UP,x,y);InstrumentationRegistry.getInstrumentation().waitForIdleSync();}
    private void click(ActivityScenario<MainActivity> scenario,int id)throws Exception{float[] xy=new float[2];scenario.onActivity(a->{View v=a.findViewById(id);assertTrue(v.isShown());int[] p=new int[2];v.getLocationOnScreen(p);xy[0]=p[0]+v.getWidth()/2f;xy[1]=p[1]+v.getHeight()/2f;});tap(xy[0],xy[1]);frame(scenario);}
    private void tab(ActivityScenario<MainActivity> scenario,int index)throws Exception{float[] xy=new float[2];scenario.onActivity(a->{TabLayout tabs=a.findViewById(R.id.selection_tabs);View v=((ViewGroup)tabs.getChildAt(0)).getChildAt(index);int[] p=new int[2];v.getLocationOnScreen(p);xy[0]=p[0]+v.getWidth()/2f;xy[1]=p[1]+v.getHeight()/2f;});tap(xy[0],xy[1]);frame(scenario);}
    private void tapPlace(ActivityScenario<MainActivity> scenario,String code)throws Exception{float[] xy=new float[2];scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);ScreenPoint p=map.getTransformSnapshot().worldToScreen(place(a,code).getLabelAnchor());int[] origin=new int[2];map.getLocationOnScreen(origin);xy[0]=origin[0]+(float)p.getX();xy[1]=origin[1]+(float)p.getY();assertTrue(xy[1]<a.findViewById(R.id.place_explorer).getTop()||!a.findViewById(R.id.place_explorer).isShown());});tap(xy[0],xy[1]);frame(scenario);}
    private View findRemove(View root,String code){if(root.getContentDescription()!=null&&root.getContentDescription().toString().equals("Bỏ chọn "+code))return root;if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){View found=findRemove(((ViewGroup)root).getChildAt(i),code);if(found!=null)return found;}return null;}
    private String text(View root){StringBuilder b=new StringBuilder();if(root instanceof TextView)b.append(((TextView)root).getText()).append('\n');if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++)b.append(text(((ViewGroup)root).getChildAt(i)));return b.toString();}
    private void remove(ActivityScenario<MainActivity> scenario,String code)throws Exception{float[] xy=new float[2];scenario.onActivity(a->{View v=findRemove(a.findViewById(R.id.selection_content),code);assertNotNull(v);int[] p=new int[2];v.getLocationOnScreen(p);xy[0]=p[0]+v.getWidth()/2f;xy[1]=p[1]+v.getHeight()/2f;});tap(xy[0],xy[1]);frame(scenario);}
    private void count(MainActivity a,int n){assertEquals(n,state(a).getVisitor().getSelectedIds().size());assertEquals("Đã chọn ("+n+")",((TabLayout)a.findViewById(R.id.selection_tabs)).getTabAt(1).getText().toString());}
    @Test public void explicitAddMultiSelectionRemoveAndRestoreStayCoherent()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B015");scenario.onActivity(a->{count(a,0);assertTrue(a.findViewById(R.id.selection_add).isEnabled());});click(scenario,R.id.selection_add);tapPlace(scenario,"A033");scenario.onActivity(a->{count(a,1);assertEquals(place(a,"A033").getId(),state(a).getSheet().getFocusedPlaceId());});click(scenario,R.id.selection_add);scenario.onActivity(a->{count(a,2);assertFalse(a.findViewById(R.id.selection_add).isEnabled());assertEquals(Arrays.asList(place(a,"B015").getId(),place(a,"A033").getId()),new ArrayList<>(state(a).getVisitor().getSelectedIds()));});click(scenario,R.id.selection_add);scenario.onActivity(a->count(a,2));tab(scenario,1);remove(scenario,"B15");scenario.onActivity(a->{count(a,1);assertEquals(place(a,"A033").getId(),state(a).getSheet().getFocusedPlaceId());assertEquals(MapVisualState.AVAILABLE,new StateProjection().visual(state(a),place(a,"B015").getId()));assertFalse(text(a.findViewById(R.id.selection_content)).contains("Nova Research 15"));});
        }
    }
    @Test public void unavailableAndOutsideFilterDisableAddAndCannotSelectThroughSheet()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B017");scenario.onActivity(a->{assertFalse(a.findViewById(R.id.selection_add).isEnabled());assertTrue(text(a.findViewById(R.id.selection_content)).contains("Không khả dụng"));});click(scenario,R.id.selection_add);scenario.onActivity(a->{count(a,0);a.getEventViewModel().dispatch(new SetQuickZoneFilter("zone_d"));});frame(scenario);tapPlace(scenario,"B015");scenario.onActivity(a->{assertFalse(a.findViewById(R.id.selection_add).isEnabled());assertTrue(text(a.findViewById(R.id.selection_content)).contains("Ngoài kết quả lọc"));});click(scenario,R.id.selection_add);scenario.onActivity(a->count(a,0));}
    }
    @Test public void selectedFacilityStaysNeutralAndRemoveKeepsFocus()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"S01");click(scenario,R.id.selection_add);scenario.onActivity(a->{Place p=place(a,"S01");count(a,1);RenderPolicy.Style style=RenderPolicy.style(state(a),p.getId(),new StateProjection());assertTrue(style.focus&&style.selectedOverlay);assertEquals(MapVisualState.NOT_APPLICABLE,style.visual);assertNull(new StateProjection().remainingSlots(state(a),p.getId()));assertTrue(text(a.findViewById(R.id.selection_content)).contains("Tiện ích · Đã chọn"));});tab(scenario,1);remove(scenario,"S01");scenario.onActivity(a->{count(a,0);assertEquals(place(a,"S01").getId(),state(a).getSheet().getFocusedPlaceId());assertEquals(MapVisualState.NOT_APPLICABLE,new StateProjection().visual(state(a),place(a,"S01").getId()));});}
    }
    @Test public void retainedFilteredSelectionCanBeRemovedAndMiniReopensSameContainer()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B015");click(scenario,R.id.selection_add);click(scenario,R.id.selection_close);scenario.onActivity(a->{count(a,1);assertTrue(a.findViewById(R.id.selection_mini).isShown());assertNull(state(a).getSheet().getFocusedPlaceId());});click(scenario,R.id.selection_mini);scenario.onActivity(a->a.getEventViewModel().dispatch(new SetQuickZoneFilter("zone_d")));frame(scenario);scenario.onActivity(a->assertTrue(text(a.findViewById(R.id.selection_content)).contains("Ngoài kết quả lọc")));remove(scenario,"B15");scenario.onActivity(a->{count(a,0);assertEquals(Collections.singleton("zone_d"),state(a).getDiscovery().getAppliedFilters().getZoneIds());});}
    }
    @Test public void sheetContentConsumesTapAndDragWithoutViewportOrBusinessChanges()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B015");AtomicReference<EventUiState> before=new AtomicReference<>();float[] xy=new float[2];scenario.onActivity(a->{before.set(state(a));View v=a.findViewById(R.id.selection_content);android.graphics.Rect visible=new android.graphics.Rect();assertTrue(v.getGlobalVisibleRect(visible));xy[0]=visible.centerX();xy[1]=visible.top+Math.min(16*a.getResources().getDisplayMetrics().density,visible.height()/2f);});tap(xy[0],xy[1]);long down=SystemClock.uptimeMillis();pointer(down,MotionEvent.ACTION_DOWN,xy[0],xy[1]);pointer(down,MotionEvent.ACTION_MOVE,xy[0]-100,xy[1]);pointer(down,MotionEvent.ACTION_UP,xy[0]-100,xy[1]);frame(scenario);scenario.onActivity(a->{assertSame(before.get().getViewport(),state(a).getViewport());assertSame(before.get().getVisitor(),state(a).getVisitor());assertEquals(before.get().getSheet().getFocusedPlaceId(),state(a).getSheet().getFocusedPlaceId());});}
    }
    /** Snackbar hide/show is a real animation; idle begins after its completion callback. */
    private void feedbackShown(ActivityScenario<MainActivity> scenario)throws Exception{
        CountDownLatch shown=new CountDownLatch(1);
        scenario.onActivity(a->{try{
            androidx.navigation.fragment.NavHostFragment nav=(androidx.navigation.fragment.NavHostFragment)a.getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
            androidx.fragment.app.Fragment fragment=nav.getChildFragmentManager().getPrimaryNavigationFragment();
            java.lang.reflect.Field field=fragment.getClass().getDeclaredField("selectionFeedback");field.setAccessible(true);
            com.google.android.material.snackbar.Snackbar bar=(com.google.android.material.snackbar.Snackbar)field.get(fragment);assertNotNull(bar);
            bar.addCallback(new com.google.android.material.snackbar.Snackbar.Callback(){@Override public void onShown(com.google.android.material.snackbar.Snackbar value){shown.countDown();}});
            View v=bar.getView();if(bar.isShown()&&v.isLaidOut()&&v.getAlpha()==1f&&v.getTranslationY()==0f)shown.countDown();
        }catch(Exception e){throw new AssertionError(e);}});
        assertTrue("selection feedback animation completed",shown.await(5,TimeUnit.SECONDS));frame(scenario);
    }
    @Test public void addRemovePreservesOtherStateGeometryCacheAndStopsIdleRedraw()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B015");AtomicReference<EventUiState> before=new AtomicReference<>();scenario.onActivity(a->before.set(state(a)));click(scenario,R.id.selection_add);tab(scenario,1);remove(scenario,"B15");feedbackShown(scenario);long[] draws=new long[1];scenario.onActivity(a->{EventUiState s=state(a),old=before.get();assertSame(old.getEventData(),s.getEventData());assertEquals(old.getLoadGeneration(),s.getLoadGeneration());assertSame(old.getViewport(),s.getViewport());assertSame(old.getDiscovery(),s.getDiscovery());assertSame(old.getRoute(),s.getRoute());assertEquals(old.getVisitor().getFavoriteIds(),s.getVisitor().getFavoriteIds());assertEquals(old.getVisitor().getRegistrationStatusById(),s.getVisitor().getRegistrationStatusById());SpatialMapView map=a.findViewById(R.id.spatial_map);assertEquals(1,map.getGeometryBuildCount());draws[0]=map.getDrawCount();});SystemClock.sleep(250);scenario.onActivity(a->assertEquals(draws[0],((SpatialMapView)a.findViewById(R.id.spatial_map)).getDrawCount()));}
    }
    @Test public void recreationRetainsSelectionOrderTabFocusAndDatasetSession()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B015");click(scenario,R.id.selection_add);tapPlace(scenario,"A033");click(scenario,R.id.selection_add);tab(scenario,1);AtomicReference<EventUiState> before=new AtomicReference<>();scenario.onActivity(a->before.set(state(a)));scenario.recreate();ready(scenario);scenario.onActivity(a->{count(a,2);assertSame(before.get().getEventData(),state(a).getEventData());assertEquals(before.get().getLoadGeneration(),state(a).getLoadGeneration());assertEquals(new ArrayList<>(before.get().getVisitor().getSelectedIds()),new ArrayList<>(state(a).getVisitor().getSelectedIds()));assertEquals(SheetTab.SELECTED,state(a).getSheet().getTab());assertEquals(before.get().getSheet().getFocusedPlaceId(),state(a).getSheet().getFocusedPlaceId());assertNotNull(findRemove(a.findViewById(R.id.selection_content),"B15"));});}
    }
    @Test public void retiredFavoriteDoesNotCreateFeedbackAndRemainsInertAfterRecreation()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);AtomicReference<EventUiState> before=new AtomicReference<>();scenario.onActivity(a->{before.set(state(a));a.getEventViewModel().dispatch(new ToggleFavorite(place(a,"B015").getId()));assertSame(before.get(),state(a));assertNull(state(a).getFeedback());});frame(scenario);scenario.recreate();ready(scenario);scenario.onActivity(a->{assertSame(before.get(),state(a));assertNull(state(a).getFeedback());assertTrue(state(a).getVisitor().getFavoriteIds().isEmpty());assertTrue(state(a).getVisitor().getSelectedIds().isEmpty());});}
    }
    private void two(long down,int action,float span){
        MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[2];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[2];for(int i=0;i<2;i++){props[i]=new MotionEvent.PointerProperties();props[i].id=i;props[i].toolType=MotionEvent.TOOL_TYPE_FINGER;coords[i]=new MotionEvent.PointerCoords();coords[i].x=540+(i==0?-span/2:span/2);coords[i].y=550;coords[i].pressure=1;coords[i].size=1;}MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,2,props,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);InstrumentationRegistry.getInstrumentation().sendPointerSync(e);e.recycle();
    }
    @Test public void panAndPinchWithSelectionSheetCannotAccidentallySelectOrClearFocus()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);tapPlace(scenario,"B015");click(scenario,R.id.selection_add);AtomicReference<EventUiState> before=new AtomicReference<>();StringBuilder delivered=new StringBuilder();scenario.onActivity(a->{before.set(state(a));a.findViewById(R.id.spatial_map).setOnTouchListener((v,e)->{delivered.append(e.getActionMasked()).append('/').append(e.getPointerCount()).append('@').append(e.getX()).append(',').append(e.getY()).append(';');return false;});});
            long down=SystemClock.uptimeMillis();pointer(down,MotionEvent.ACTION_DOWN,450,450);pointer(down,MotionEvent.ACTION_MOVE,550,500);pointer(down,MotionEvent.ACTION_UP,550,500);frame(scenario);
            down=SystemClock.uptimeMillis();pointer(down,MotionEvent.ACTION_DOWN,240,550);two(down,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),600);for(int i=1;i<=20;i++){two(down,MotionEvent.ACTION_MOVE,600+i*20);SystemClock.sleep(35);}two(down,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),1000);pointer(down,MotionEvent.ACTION_UP,40,550);frame(scenario);
            scenario.onActivity(a->{assertEquals(before.get().getVisitor().getSelectedIds(),state(a).getVisitor().getSelectedIds());assertEquals(before.get().getSheet().getFocusedPlaceId(),state(a).getSheet().getFocusedPlaceId());assertTrue("native pinch zoom "+before.get().getViewport().getRelativeZoom()+" -> "+state(a).getViewport().getRelativeZoom()+" events "+delivered,state(a).getViewport().getRelativeZoom()>before.get().getViewport().getRelativeZoom());assertEquals(1,((SpatialMapView)a.findViewById(R.id.spatial_map)).getGeometryBuildCount());count(a,1);});
        }
    }
    @Test public void landscapeFeedbackIsCompactAndBothControlsAndSheetStayInsideSafeFrame()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
            long end=SystemClock.uptimeMillis()+10000;boolean[] landscape={false};while(SystemClock.uptimeMillis()<end){scenario.onActivity(a->landscape[0]=a.getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE);if(landscape[0])break;SystemClock.sleep(100);}assertTrue(landscape[0]);ready(scenario);
            // The map remains usable to the left; focus via the already accepted stable-ID action.
            scenario.onActivity(a->a.getEventViewModel().dispatch(new TapPlace(place(a,"B015").getId())));frame(scenario);click(scenario,R.id.selection_add);
            scenario.onActivity(a->{View sheet=a.findViewById(R.id.place_explorer),label=a.findViewById(com.google.android.material.R.id.snackbar_text);assertNotNull(label);View snackbar=(View)label.getParent().getParent();float density=a.getResources().getDisplayMetrics().density;assertTrue(snackbar.getWidth()<=321*density);assertTrue(snackbar.getWidth()<sheet.getWidth());int[] p=new int[2];sheet.getLocationOnScreen(p);androidx.core.graphics.Insets safe=a.getMapSafeInsets();assertTrue(p[0]>=safe.left);assertTrue(p[1]>=safe.top);View decor=a.getWindow().getDecorView();assertTrue(p[0]+sheet.getWidth()<=decor.getWidth()-safe.right);View add=a.findViewById(R.id.selection_add);int[] button=new int[2];add.getLocationOnScreen(button);assertTrue(button[1]+add.getHeight()<=decor.getHeight()-safe.bottom);count(a,1);});
        }
    }
}
