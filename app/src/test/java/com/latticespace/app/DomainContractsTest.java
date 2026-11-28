package com.latticespace.app;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.registration.RegistrationConfig;

public class DomainContractsTest {
    @Test public void capacityBoundsAreNotClamped() {
        assertThrows(IllegalArgumentException.class, () -> new RegistrationConfig(true, 5, 6, null));
        assertThrows(IllegalArgumentException.class, () -> new RegistrationConfig(true, -1, 0, null));
        assertEquals(1, new RegistrationConfig(true, 5, 1, null).getInitialAvailableSlots());
    }
    @Test public void finiteCoordinatesAndPositiveRectangles() {
        assertThrows(IllegalArgumentException.class, () -> new WorldPoint(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(0, 0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new BoundingBox(2, 0, 1, 2));
        assertEquals(new WorldPoint(1, 2), new WorldPoint(1, 2));
    }
    @Test public void polygonCopiesNestedCollectionsAndKeepsHole() {
        List<WorldPoint> ring = new ArrayList<>(Arrays.asList(new WorldPoint(0,0), new WorldPoint(10,0), new WorldPoint(10,10), new WorldPoint(0,10)));
        List<WorldPoint> hole = new ArrayList<>(Arrays.asList(new WorldPoint(2,2), new WorldPoint(2,3), new WorldPoint(3,3), new WorldPoint(3,2)));
        Polygon polygon = new Polygon(ring, new ArrayList<>(Arrays.asList(hole)));
        ring.clear(); hole.clear();
        assertEquals(4, polygon.getOuterRing().size()); assertEquals(1, polygon.getHoles().size());
        assertThrows(UnsupportedOperationException.class, () -> polygon.getHoles().get(0).clear());
        assertEquals(99, polygon.area(), 1e-8);
    }
    @Test public void selfCrossingAndOutsideHolesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Polygon(Arrays.asList(new WorldPoint(0,0),new WorldPoint(3,3),new WorldPoint(0,3),new WorldPoint(3,0)), Collections.emptyList()));
        assertThrows(IllegalArgumentException.class, () -> new Polygon(Arrays.asList(new WorldPoint(0,0),new WorldPoint(1,0),new WorldPoint(1,1),new WorldPoint(0,1)), Arrays.asList(Arrays.asList(new WorldPoint(2,2),new WorldPoint(3,2),new WorldPoint(3,3)))));
    }

    @Test public void unicodeBlankTextIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> com.latticespace.app.domain.model.ModelChecks.text("\u00a0\u2007\u202f"));
        assertEquals("Triển lãm", com.latticespace.app.domain.model.ModelChecks.text("Triển lãm"));
    }
}
