package com.latticespace.app.ui.common;

import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.latticespace.app.R;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.viewmodel.EventViewModel;
import com.latticespace.app.domain.model.spatial.Place;

/** Existing token-confirmed actions only. Transient dialog is not a second business owner. */
public final class ConfirmationUi {
 private final Context context;private final EventViewModel model;private AlertDialog dialog;private long shown;
 public ConfirmationUi(Context c,EventViewModel model){context=c;this.model=model;}
 public void render(EventUiState state){PendingConfirmation p=state.getPendingConfirmation();if(p==null){if(dialog!=null)dialog.dismiss();dialog=null;shown=0;return;}if(shown==p.getToken()&&dialog!=null)return;close();shown=p.getToken();boolean cancel=p.getKind()==PendingConfirmation.Kind.CANCEL,end=p.getKind()==PendingConfirmation.Kind.END_ROUTE;Place place=end?null:state.getEventData().getFloorPlan().getPlacesById().get(p.getPlaceId());String title=end?context.getString(R.string.ui_route_end):context.getString(cancel?R.string.ui_confirm_cancel:R.string.ui_confirm_register,place.getDisplayName());
  dialog=new MaterialAlertDialogBuilder(context).setTitle(title).setMessage(end?context.getString(R.string.ui_route_end_notice):context.getString(R.string.ui_registration_notice)).setPositiveButton(R.string.ui_confirm,(d,w)->{EventUiState before=model.getState().getValue();model.dispatch(end?new EndRoute(p.getToken()):cancel?new ConfirmCancel(p.getPlaceId(),p.getToken()):new ConfirmRegister(p.getPlaceId(),p.getToken()));EventUiState after=model.getState().getValue();if(!end&&before.getVisitor().status(p.getPlaceId())!=after.getVisitor().status(p.getPlaceId()))notify(context.getString(cancel?R.string.ui_cancelled_success:R.string.ui_registered_success));else if(after.getFeedback()!=null&&after.getFeedback()!=before.getFeedback()){notify(context.getString(R.string.selection_unavailable));model.dispatch(new ConsumeFeedback(after.getFeedback().getId()));}}).setNegativeButton(R.string.ui_not_now,(d,w)->model.dispatch(new DismissConfirmation(p.getToken()))).setOnCancelListener(d->model.dispatch(new DismissConfirmation(p.getToken()))).create();dialog.show();
 }
 private void notify(String message){if(!(context instanceof android.app.Activity))return;android.app.Activity a=(android.app.Activity)context;android.view.View root=a.findViewById(android.R.id.content);com.google.android.material.snackbar.Snackbar bar=com.google.android.material.snackbar.Snackbar.make(root,message,com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setBackgroundTint(0xccffffff).setTextColor(context.getColor(R.color.brand_primary));android.view.View sheet=a.findViewById(R.id.place_explorer);if(sheet!=null&&sheet.isShown())bar.setAnchorView(sheet);android.view.View view=bar.getView();android.view.ViewGroup.LayoutParams lp=view.getLayoutParams();lp.width=Math.min(UiKit.dp(context,320),root.getWidth()-UiKit.dp(context,32));if(lp instanceof android.widget.FrameLayout.LayoutParams){android.widget.FrameLayout.LayoutParams f=(android.widget.FrameLayout.LayoutParams)lp;f.gravity=android.view.Gravity.BOTTOM|android.view.Gravity.END;f.setMargins(UiKit.dp(context,16),0,UiKit.dp(context,16),((com.latticespace.app.ui.MainActivity)a).getMapSafeInsets().bottom+UiKit.dp(context,16));}view.setLayoutParams(lp);bar.show();}
 public void close(){if(dialog!=null)dialog.dismiss();dialog=null;shown=0;}
}
