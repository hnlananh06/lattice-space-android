package com.latticespace.app.t19;
import org.junit.Test;
import static org.junit.Assert.*;
import com.latticespace.app.t11.TestData;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.place.*;
import java.util.*;
import java.util.stream.Collectors;
public class LayoutRevisionTest {
 @Test public void revisedDForumUsesCompactCodeInSharedUi(){assertEquals("D35",com.latticespace.app.ui.explore.PlaceExplorerSheet.compactCode(place("plc_0172")));}
 private Place place(String id){return TestData.data().getFloorPlan().getPlacesById().get(id);}
 @Test public void onlyThreeHallsInHWithStableIds(){assertEquals("H01",place("plc_0036").getCode());assertEquals("H02",place("plc_0037").getCode());assertEquals("H03",place("plc_0038").getCode());assertEquals(new HashSet<>(Arrays.asList("plc_0036","plc_0037","plc_0038")),TestData.data().getFloorPlan().getPlacesById().values().stream().filter(p->p.getZoneId().equals("zone_h")).map(Place::getId).collect(Collectors.toSet()));}
 @Test public void oldH01IsBoothA52WithMatchingDetails(){Place p=place("plc_0035");assertEquals("A052",p.getCode());assertEquals("zone_a",p.getZoneId());assertEquals(PlaceType.BOOTH,p.getType());assertEquals(PlaceSubtype.EXHIBITION_BOOTH,p.getSubtype());assertNotNull(p.getBoothClass());assertNotNull(p.getDetails().getExhibitorId());assertEquals(10,p.getRegistrationConfig().getTotalCapacity());}
 @Test public void oldH05MovesToDWithoutChangingItsFunction(){Place p=place("plc_0172");assertEquals("D035",p.getCode());assertEquals("zone_d",p.getZoneId());assertEquals(PlaceType.CONFERENCE,p.getType());assertEquals(PlaceSubtype.FORUM,p.getSubtype());assertEquals(226,TestData.data().getFloorPlan().getPlacesById().size());assertEquals(253,TestData.data().getNavigationGraph().getEdgesById().size());}
}
