package com.latticespace.app.ui.map;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.customview.widget.ExploreByTouchHelper;
import com.latticespace.app.application.state.EventUiState;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.geometry.BoundingBox;
import com.latticespace.app.ui.common.UiKit;
import java.util.*;

/** Virtual accessibility children of the existing Canvas; no extra per-place Android Views. */
final class CanvasAccessibilityHelper extends ExploreByTouchHelper {
 private final SpatialMapView host;
 CanvasAccessibilityHelper(SpatialMapView host){super(host);this.host=host;}
 private List<Place> places(){EventUiState s=host.accessibilityState();return s==null||s.getEventData()==null?Collections.emptyList():new ArrayList<>(s.getEventData().getFloorPlan().getPlacesById().values());}
 private Rect bounds(Place p){MapTransform t=host.getTransformSnapshot();if(t==null)return new Rect();BoundingBox b=p.getGeometry().getBounds();double x1=t.screenX(b.getMinX(),b.getMinY()),x2=t.screenX(b.getMaxX(),b.getMaxY()),y1=t.screenY(b.getMinX(),b.getMinY()),y2=t.screenY(b.getMaxX(),b.getMaxY());int cx=(int)Math.round((x1+x2)/2),cy=(int)Math.round((y1+y2)/2),half=Math.round(24*host.getResources().getDisplayMetrics().density);Rect result=new Rect(Math.min((int)Math.floor(Math.min(x1,x2)),cx-half),Math.min((int)Math.floor(Math.min(y1,y2)),cy-half),Math.max((int)Math.ceil(Math.max(x1,x2)),cx+half),Math.max((int)Math.ceil(Math.max(y1,y2)),cy+half));if(!result.intersect(host.accessibilityFrame()))result.setEmpty();return result;}
 @Override protected int getVirtualViewAt(float x,float y){String id=host.accessibilityHit(x,y);if(id==null)return INVALID_ID;List<Place> places=places();for(int i=0;i<places.size();i++)if(places.get(i).getId().equals(id))return i+1;return INVALID_ID;}
 @Override protected void getVisibleVirtualViews(List<Integer> ids){List<Place> places=places();for(int i=0;i<places.size();i++)if(!bounds(places.get(i)).isEmpty())ids.add(i+1);}
 @Override protected void onPopulateNodeForVirtualView(int id,AccessibilityNodeInfoCompat node){List<Place> places=places();if(id<1||id>places.size()){node.setContentDescription("");node.setBoundsInParent(new Rect(0,0,1,1));node.setVisibleToUser(false);return;}Place p=places.get(id-1);EventUiState state=host.accessibilityState();node.setContentDescription(p.getDisplayName()+", "+UiKit.meta(host.getContext(),p)+", "+UiKit.status(host.getContext(),state,p));node.setClassName("android.widget.Button");Rect bounds=bounds(p);node.setBoundsInParent(bounds);node.setVisibleToUser(!bounds.isEmpty());node.setClickable(true);node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK);}
 @Override protected boolean onPerformActionForVirtualView(int id,int action,Bundle arguments){List<Place> places=places();if(action!=AccessibilityNodeInfoCompat.ACTION_CLICK||id<1||id>places.size()||bounds(places.get(id-1)).isEmpty())return false;boolean clicked=host.accessibilityClick(places.get(id-1).getId());if(clicked)sendEventForVirtualView(id,AccessibilityEvent.TYPE_VIEW_CLICKED);return clicked;}
}
