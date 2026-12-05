package com.transport.disruption;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DisruptionRecordTest {

    @Test
    void constructor_validFields_trimsTextValues() {
        Disruption disruption = new Disruption(
            " D-001 ",
            " R01 ",
            " LRT Kelana Jaya ",
            " Signal fault ",
            15,
            true
        );

        assertAll(
            () -> assertEquals("D-001", disruption.id()),
            () -> assertEquals("R01", disruption.routeId()),
            () -> assertEquals("LRT Kelana Jaya", disruption.routeName()),
            () -> assertEquals("Signal fault", disruption.description())
        );
    }

    @Test
    void constructor_blankId_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption(" ", "R01", "LRT Line", "Signal fault", 10, true)
        );
    }

    @Test
    void constructor_blankRouteId_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption("D-001", " ", "LRT Line", "Signal fault", 10, true)
        );
    }

    @Test
    void constructor_blankRouteName_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption("D-001", "R01", " ", "Signal fault", 10, true)
        );
    }

    @Test
    void constructor_blankDescription_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption("D-001", "R01", "LRT Line", " ", 10, true)
        );
    }

    @Test
    void constructor_nullRequiredField_throwsIllegalArgumentException() {
        assertAll(
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Disruption(null, "R01", "LRT Line", "Signal fault", 10, true)
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Disruption("D-001", null, "LRT Line", "Signal fault", 10, true)
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Disruption("D-001", "R01", null, "Signal fault", 10, true)
            ),
            () -> assertThrows(
                IllegalArgumentException.class,
                () -> new Disruption("D-001", "R01", "LRT Line", null, 10, true)
            )
        );
    }

    @Test
    void constructor_descriptionOver100Characters_throwsIllegalArgumentException() {
        String longDescription = "x".repeat(101);

        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption(
                "D-001", "R01", "LRT Line", longDescription, 10, true
            )
        );
    }

    @Test
    void constructor_negativeDelay_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption(
                "D-001", "R01", "LRT Line", "Signal fault", -1, true
            )
        );
    }

    @Test
    void constructor_delayOver240Minutes_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Disruption(
                "D-001", "R01", "LRT Line", "Signal fault", 241, true
            )
        );
    }

    @Test
    void constructor_boundaryDelayAndDescription_acceptsValues() {
        Disruption disruption = new Disruption(
            "D-001",
            "R01",
            "LRT Line",
            "x".repeat(100),
            240,
            true
        );

        assertEquals(240, disruption.delayMinutes());
        assertEquals(100, disruption.description().length());
    }

    @Test
    void resolved_activeRecord_returnsInactiveCopy() {
        Disruption original = new Disruption(
            "D-001", "R01", "LRT Line", "Signal fault", 15, true
        );

        Disruption resolved = original.resolved();

        assertAll(
            () -> assertNotSame(original, resolved),
            () -> assertFalse(resolved.active()),
            () -> assertTrue(original.active()),
            () -> assertEquals(original.id(), resolved.id()),
            () -> assertEquals(original.routeId(), resolved.routeId()),
            () -> assertEquals(original.routeName(), resolved.routeName()),
            () -> assertEquals(original.description(), resolved.description()),
            () -> assertEquals(original.delayMinutes(), resolved.delayMinutes())
        );
    }

    @Test
    void toString_activeRecord_containsStatusAndDetails() {
        Disruption disruption = new Disruption(
            "D-001", "R01", "LRT Line", "Signal fault", 15, true
        );

        assertEquals(
            "[ACTIVE] D-001 | LRT Line | +15 min | Signal fault",
            disruption.toString()
        );
    }

    @Test
    void toString_resolvedRecord_containsResolvedStatus() {
        Disruption disruption = new Disruption(
            "D-001", "R01", "LRT Line", "Signal fault", 15, false
        );

        assertEquals(
            "[RESOLVED] D-001 | LRT Line | +15 min | Signal fault",
            disruption.toString()
        );
    }
}
