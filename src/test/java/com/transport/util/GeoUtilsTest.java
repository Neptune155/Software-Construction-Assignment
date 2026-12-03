package com.transport.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeoUtilsTest {
    @Test void haversineKm_identicalCoordinates_returnsZero() { assertEquals(0, GeoUtils.haversineKm(3,101,3,101),1e-9); }
    @Test void haversineKm_differentCoordinates_returnsPositive() { assertTrue(GeoUtils.haversineKm(3,101,3.1,101.2)>0); }
    @Test void haversineKm_invalidLongitude_throwsException() { assertThrows(IllegalArgumentException.class, () -> GeoUtils.haversineKm(3,181,3,101)); }
}
