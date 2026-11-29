package com.latticespace.app.t19;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.t11.TestData;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.spatial.Place;
public class FacilityMergeRevisionTest {
 private Place place(String id){return TestData.data().getFloorPlan().getPlacesById().get(id);}
 @Test public void diningAndReceptionMergeIntoM(){assertEquals("zone_m",place("plc_0049").getZoneId());assertEquals("M13",place("plc_0049").getCode());assertEquals("zone_m",place("plc_0050").getZoneId());assertEquals("M14",place("plc_0050").getCode());}
 @Test public void vipLoungeAndRestroomMergeIntoL(){assertEquals("zone_l",place("plc_0118").getZoneId());assertEquals("L05",place("plc_0118").getCode());assertEquals("zone_l",place("plc_0169").getZoneId());assertEquals("L06",place("plc_0169").getCode());}
 @Test public void movingFacilitiesNeverTurnsThemIntoRegistrableMeetingRooms(){for(String id:Arrays.asList("plc_0049","plc_0050","plc_0118","plc_0169")){Place p=place(id);assertEquals(PlaceType.FACILITY,p.getType());assertFalse(p.getCapabilities().isRegistrable());assertNull(p.getRegistrationConfig());}assertEquals(PlaceSubtype.DINING_AREA,place("plc_0049").getSubtype());assertEquals(PlaceSubtype.RESTROOM,place("plc_0169").getSubtype());assertEquals(226,TestData.data().getFloorPlan().getPlacesById().size());}
}
