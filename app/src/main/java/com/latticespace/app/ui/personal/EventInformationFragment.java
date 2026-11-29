package com.latticespace.app.ui.personal;
import com.latticespace.app.R;
import com.latticespace.app.ui.common.UiKit;
import com.latticespace.app.application.state.EventUiState;
import com.latticespace.app.domain.model.event.Event;
import android.widget.LinearLayout;
import android.content.Intent;
import android.net.Uri;
public final class EventInformationFragment extends PageFragment {
 protected int title(){return R.string.ui_event_info;}
 protected void content(EventUiState s){Event e=s.getEventData().getEvent();LinearLayout card=card(body);UiKit.body(card,t(R.string.ui_mock_notice));UiKit.title(card,e.getName());UiKit.body(card,e.getDescription());UiKit.title(card,t(R.string.ui_event_dates));java.time.format.DateTimeFormatter f=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");UiKit.body(card,e.getStartDate().format(f)+" – "+e.getEndDate().format(f)+" · "+e.getTimeZoneId());UiKit.title(card,t(R.string.ui_event_venue));UiKit.body(card,e.getVenueName());UiKit.body(card,e.getVenueAddress());UiKit.title(card,t(R.string.ui_event_organizer));UiKit.body(card,e.getOrganizerName());UiKit.body(card,getString(R.string.ui_places_summary,s.getEventData().getFloorPlan().getPlacesById().size(),s.getEventData().getFloorPlan().getZonesById().size()));if(e.getWebsiteUrl()!=null)action(card,R.string.ui_event_website,()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(e.getWebsiteUrl()))));}
}
