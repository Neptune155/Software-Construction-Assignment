package com.transport.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RouteTest {
    private final Stop a = new Stop("A", "A", 3, 101, true);
    private final Stop b = new Stop("B", "B", 3.1, 101.1, false);
    private Route route() { return new Route("R", "Sample", TransportMode.LRT, List.of(a, b)); }
    @Test void getRouteId_validRoute_returnsId() { assertEquals("R", route().getRouteId()); }
    @Test void getName_validRoute_returnsName() { assertEquals("Sample", route().getName()); }
    @Test void getMode_lrtRoute_returnsLrt() { assertEquals(TransportMode.LRT, route().getMode()); }
    @Test void containsStop_existingStop_returnsTrue() { assertTrue(route().containsStop(a)); }
    @Test void containsStop_unknownStop_returnsFalse() { assertFalse(route().containsStop(new Stop("Z", "Z", 2, 100, true))); }
    @Test void getStopIndex_secondStop_returnsOne() { assertEquals(1, route().getStopIndex(b)); }
    @Test void getStops_modification_throwsException() { assertThrows(UnsupportedOperationException.class, () -> route().getStops().add(a)); }
    @Test void constructor_duplicateStops_throwsException() { assertThrows(IllegalArgumentException.class, () -> new Route("R", "Dup", TransportMode.BUS, List.of(a,a))); }
    @ParameterizedTest @ValueSource(strings = {"", " ", "\t"})
    void constructor_blankRouteName_throwsException(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Route("R", name, TransportMode.LRT, List.of(a,b)));
    }
    @Test void toString_validRoute_containsTransportMode() { assertTrue(route().toString().contains("LRT")); }
}
