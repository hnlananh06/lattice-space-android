package com.latticespace.app.completion;
import org.junit.Test;
import static org.junit.Assert.*;
import com.latticespace.app.domain.service.DiscoveryEngine;
import com.latticespace.app.t11.TestData;
public class CompactSearchTest {
 @Test public void visibleCompactCodeFindsSamePlaceAsStoredCode(){DiscoveryEngine d=new DiscoveryEngine();String id=TestData.data().getFloorPlan().getPlacesById().values().stream().filter(p->p.getCode().equals("A001")).findFirst().get().getId();assertEquals(id,d.find(TestData.data(),"A01",p->true).get(0));assertEquals(id,d.find(TestData.data(),"a001",p->true).get(0));}
}
