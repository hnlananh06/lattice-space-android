package com.latticespace.app.t19;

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
import com.latticespace.app.ui.map.SpatialMapView;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LegendUiInstrumentedTest {
    private EventUiState state(MainActivity a){return a.getEventViewModel().getState().getValue();}
    private void ready(ActivityScenario<MainActivity> s)throws Exception{
        CountDownLatch done=new CountDownLatch(1);
        s.onActivity(a->a.getEventViewModel().getState().observe(a,v->{if(v.getLoadStatus()==LoadStatus.READY||v.getLoadStatus()==LoadStatus.ERROR)done.countDown();}));
        assertTrue("dataset completion",done.await(30,TimeUnit.SECONDS));
        s.onActivity(a->assertEquals(LoadStatus.READY,state(a).getLoadStatus()));settle(s);
    }
    private void settle(ActivityScenario<MainActivity> s)throws Exception{
        CountDownLatch frame=new CountDownLatch(1);s.onActivity(a->a.findViewById(R.id.spatial_map).postOnAnimation(frame::countDown));assertTrue(frame.await(5,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }
    private void click(ActivityScenario<MainActivity> s,int id)throws Exception{
        s.onActivity(a->{View v=a.findViewById(id);assertTrue(v.isShown());assertTrue(v.performClick());});settle(s);
    }
    private String text(View v){StringBuilder b=new StringBuilder();if(v instanceof TextView)b.append(((TextView)v).getText()).append('\n');if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)b.append(text(((ViewGroup)v).getChildAt(i)));return b.toString();}
    private int symbols(View v){int n=v instanceof com.latticespace.app.ui.map.LegendSymbolView?1:0;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)n+=symbols(((ViewGroup)v).getChildAt(i));return n;}
    @Test public void accessibleControlAndDatasetBackedEntries()throws Exception{
        try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);s.onActivity(a->{View v=a.findViewById(R.id.legend_control);float d=a.getResources().getDisplayMetrics().density;assertTrue(v.getWidth()>=48*d-1);assertTrue(v.getHeight()>=48*d-1);assertEquals(a.getString(R.string.legend_open),v.getContentDescription());});click(s,R.id.legend_control);
            s.onActivity(a->{TabLayout tabs=a.findViewById(R.id.legend_tabs);assertEquals(2,tabs.getTabCount());assertEquals(6,symbols(a.findViewById(R.id.legend_entries)));assertTrue(text(a.findViewById(R.id.legend_entries)).contains(a.getString(R.string.t28_outside_results)));assertFalse(text(a.findViewById(R.id.legend_entries)).contains("Yêu thích"));tabs.selectTab(tabs.getTabAt(1));});settle(s);
            s.onActivity(a->{View entries=a.findViewById(R.id.legend_entries);assertEquals(19,symbols(entries));String content=text(entries);for(int id:new int[]{R.string.legend_conference_hall,R.string.legend_meeting_room,R.string.legend_restroom,R.string.legend_restricted,R.string.legend_forum})assertTrue(content.contains(a.getString(id)));for(String removed:new String[]{"Hành lang","Gian hàng","Live Lab","Khu trình diễn"})assertFalse(java.util.Arrays.asList(content.split("\n")).contains(removed));});
        }
    }
    @Test public void dismissRestoresFocusWithoutMutatingBusinessOrViewport()throws Exception{
        try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);AtomicReference<EventUiState> before=new AtomicReference<>();s.onActivity(a->{a.getEventViewModel().dispatch(new TapPlace("plc_0001"));a.getEventViewModel().dispatch(new AddSelection("plc_0001"));before.set(state(a));});settle(s);click(s,R.id.legend_control);s.onActivity(a->{assertEquals(SheetContext.LEGEND,state(a).getSheet().getContext());assertSame(before.get().getVisitor(),state(a).getVisitor());assertSame(before.get().getViewport(),state(a).getViewport());assertSame(before.get().getRoute(),state(a).getRoute());assertSame(before.get().getDiscovery(),state(a).getDiscovery());});click(s,R.id.legend_dismiss);s.onActivity(a->{assertEquals(before.get().getSheet().getFocusedPlaceId(),state(a).getSheet().getFocusedPlaceId());assertEquals(before.get().getSheet().getTab(),state(a).getSheet().getTab());assertEquals(before.get().getSheet().getHeight(),state(a).getSheet().getHeight());assertSame(before.get().getEventData(),state(a).getEventData());});}
    }
    @Test public void spaceTabSurvivesRecreationWithoutRebuildingOrIdleRedraw()throws Exception{
        try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);click(s,R.id.legend_control);s.onActivity(a->((TabLayout)a.findViewById(R.id.legend_tabs)).selectTab(((TabLayout)a.findViewById(R.id.legend_tabs)).getTabAt(1)));settle(s);AtomicReference<EventUiState> before=new AtomicReference<>();s.onActivity(a->before.set(state(a)));s.recreate();ready(s);long[] draws={0};s.onActivity(a->{assertEquals(SheetContext.LEGEND,state(a).getSheet().getContext());assertEquals(1,((TabLayout)a.findViewById(R.id.legend_tabs)).getSelectedTabPosition());assertSame(before.get().getEventData(),state(a).getEventData());assertSame(before.get().getVisitor(),state(a).getVisitor());SpatialMapView map=a.findViewById(R.id.spatial_map);assertEquals(1,map.getGeometryBuildCount());draws[0]=map.getDrawCount();});SystemClock.sleep(250);s.onActivity(a->assertEquals(draws[0],((SpatialMapView)a.findViewById(R.id.spatial_map)).getDrawCount()));}
    }
    @Test public void landscapeContentPeeksThirtyPercentAndRemainsScrollable()throws Exception{
        try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);s.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));long end=SystemClock.uptimeMillis()+10000;boolean[] landscape={false};while(SystemClock.uptimeMillis()<end){s.onActivity(a->landscape[0]=a.getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE);if(landscape[0])break;SystemClock.sleep(100);}assertTrue(landscape[0]);ready(s);click(s,R.id.legend_control);s.onActivity(a->((TabLayout)a.findViewById(R.id.legend_tabs)).selectTab(((TabLayout)a.findViewById(R.id.legend_tabs)).getTabAt(1)));settle(s);
            s.onActivity(a->{View sheet=a.findViewById(R.id.place_explorer);int safeHeight=a.getWindow().getDecorView().getHeight()-a.getMapSafeInsets().top-a.getMapSafeInsets().bottom;assertTrue(sheet.getHeight()-sheet.getPaddingBottom()<=safeHeight*.6+1);assertTrue(com.google.android.material.bottomsheet.BottomSheetBehavior.from(sheet).getPeekHeight()-sheet.getPaddingBottom()<=safeHeight*.3+1);View scroll=a.findViewById(R.id.legend_scroll);assertTrue(scroll.getHeight()>0);assertTrue(a.findViewById(R.id.legend_entries).getHeight()>scroll.getHeight());TextView title=a.findViewById(R.id.legend_title_text);assertEquals(16,title.getTextSize()/a.getResources().getDisplayMetrics().scaledDensity,.1);assertTrue(a.findViewById(R.id.legend_dismiss).getHeight()>=48*a.getResources().getDisplayMetrics().density-1);});
        }
    }
    private void touch(long down,int action,float cx,float cy,float span,int count){
        MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[count];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[count];
        for(int i=0;i<count;i++){props[i]=new MotionEvent.PointerProperties();props[i].id=i;props[i].toolType=MotionEvent.TOOL_TYPE_FINGER;coords[i]=new MotionEvent.PointerCoords();coords[i].x=count==1?cx:cx+(i==0?-span/2:span/2);coords[i].y=cy;coords[i].pressure=1;coords[i].size=1;}
        MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,count,props,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);InstrumentationRegistry.getInstrumentation().sendPointerSync(e);e.recycle();
    }
    @Test public void nativeSheetTouchesAreConsumedWhileMapPinchAndPanRetainLegend()throws Exception{
        try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);click(s,R.id.legend_control);AtomicReference<EventUiState> before=new AtomicReference<>();float[] xy=new float[6];
            s.onActivity(a->{before.set(state(a));View scroll=a.findViewById(R.id.legend_scroll);int[] p=new int[2];scroll.getLocationOnScreen(p);xy[0]=p[0]+scroll.getWidth()/2f;xy[1]=p[1]+scroll.getHeight()/2f;View map=a.findViewById(R.id.spatial_map);map.getLocationOnScreen(p);float freeWidth=a.findViewById(R.id.place_explorer).getLeft()>map.getWidth()*.4f?a.findViewById(R.id.place_explorer).getLeft():map.getWidth();xy[2]=p[0]+freeWidth/2;xy[4]=Math.min(1000,freeWidth*.85f)*.6f;xy[5]=Math.min(1000,freeWidth*.85f);if(android.os.Build.VERSION.SDK_INT>=29)assertTrue("native gesture must exceed platform minimum span",xy[4]>ViewConfiguration.get(a).getScaledMinimumScalingSpan());xy[3]=p[1]+a.getMapSafeInsets().top+80*a.getResources().getDisplayMetrics().density;});
            long down=SystemClock.uptimeMillis();touch(down,MotionEvent.ACTION_DOWN,xy[0],xy[1],0,1);touch(down,MotionEvent.ACTION_UP,xy[0],xy[1],0,1);settle(s);
            s.onActivity(a->{assertSame(before.get().getViewport(),state(a).getViewport());assertSame(before.get().getVisitor(),state(a).getVisitor());assertEquals(SheetContext.LEGEND,state(a).getSheet().getContext());});
            down=SystemClock.uptimeMillis();touch(down,MotionEvent.ACTION_DOWN,xy[2]-xy[4]/2,xy[3],0,1);touch(down,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),xy[2],xy[3],xy[4],2);for(int i=1;i<=15;i++){touch(down,MotionEvent.ACTION_MOVE,xy[2],xy[3],xy[4]+(xy[5]-xy[4])*i/15,2);SystemClock.sleep(35);}touch(down,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),xy[2],xy[3],xy[5],2);touch(down,MotionEvent.ACTION_UP,xy[2]-xy[5]/2,xy[3],0,1);settle(s);
            s.onActivity(a->assertTrue("native pinch span "+xy[4]+" -> "+xy[5]+", zoom "+before.get().getViewport().getRelativeZoom()+" -> "+state(a).getViewport().getRelativeZoom(),state(a).getViewport().getRelativeZoom()>before.get().getViewport().getRelativeZoom()));
            down=SystemClock.uptimeMillis();touch(down,MotionEvent.ACTION_DOWN,xy[2],xy[3],0,1);touch(down,MotionEvent.ACTION_MOVE,xy[2]+80,xy[3]+30,0,1);touch(down,MotionEvent.ACTION_UP,xy[2]+80,xy[3]+30,0,1);settle(s);
            s.onActivity(a->{assertEquals(SheetContext.LEGEND,state(a).getSheet().getContext());assertSame(before.get().getVisitor(),state(a).getVisitor());assertSame(before.get().getRoute(),state(a).getRoute());assertSame(before.get().getDiscovery(),state(a).getDiscovery());assertEquals(1,((SpatialMapView)a.findViewById(R.id.spatial_map)).getGeometryBuildCount());});
        }
    }

}
