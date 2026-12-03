package com.transport.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class StopTest {
    private Stop stop() { return new Stop("S1", "Central", 3.1, 101.7, true); }
    @Test void getStopId_validId_returnsId() { assertEquals("S1", stop().getStopId()); }
    @Test void getName_validStop_returnsName() { assertEquals("Central", stop().getName()); }
    @Test void isStepFree_accessibleStop_returnsTrue() { assertTrue(stop().isStepFree()); }
    @Test void equals_sameId_returnsTrue() { assertEquals(stop(), new Stop("S1", "Other", 2, 100, false)); }
    @Test void hashCode_sameId_matches() { assertEquals(stop().hashCode(), new Stop("S1", "Other", 2, 100, false).hashCode()); }
    @Test void toString_validStop_containsName() { assertTrue(stop().toString().contains("Central")); }
    @ParameterizedTest @ValueSource(doubles = {-91, 91, 999})
    void constructor_invalidLatitude_throwsException(double latitude) {
        assertThrows(IllegalArgumentException.class, () -> new Stop("S", "X", latitude, 100, false));
    }
    @Test void constructor_blankName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Stop("S", " ", 3, 100, false));
    }
    @Test void getCoordinates_validStop_returnsBoth() {
        assertAll(() -> assertEquals(3.1, stop().getLatitude()),
                  () -> assertEquals(101.7, stop().getLongitude()));
    }
}
