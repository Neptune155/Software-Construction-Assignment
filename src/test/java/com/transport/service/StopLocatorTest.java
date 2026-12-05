package com.transport.service;

import com.transport.api.GeoLocation;
import com.transport.model.Stop;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StopLocatorTest {

    private final Stop klSentral =
        new Stop("S01", "KL Sentral", 3.1340, 101.6860, true);

    private final Stop pasarSeni =
        new Stop("S02", "Pasar Seni", 3.1428, 101.6953, true);

    @Test
    void findNearestStop_multipleCandidates_returnsClosestStop() {
        GeoLocation location = new GeoLocation(
            3.1350,
            101.6865,
            "Near KL Sentral",
            false
        );

        StopLocator.StopMatch result = StopLocator.findNearest(
            location,
            List.of(pasarSeni, klSentral)
        ).orElseThrow();

        assertEquals(klSentral, result.stop());
        assertTrue(result.distanceKm() >= 0);
        assertTrue(result.distanceKm() < 1.0);
    }

    @Test
    void findNearestStop_emptyNetwork_returnsEmptyResult() {
        GeoLocation location = new GeoLocation(
            3.1350, 101.6865, "Kuala Lumpur", false
        );

        assertEquals(
            Optional.empty(),
            StopLocator.findNearest(location, List.of())
        );
    }

    @Test
    void findNearestStop_nullStopEntries_ignoresNullEntries() {
        GeoLocation location = new GeoLocation(
            3.1350, 101.6865, "Near KL Sentral", false
        );

        StopLocator.StopMatch result = StopLocator.findNearest(
            location,
            java.util.Arrays.asList(null, klSentral)
        ).orElseThrow();

        assertEquals(klSentral, result.stop());
    }

    @Test
    void findNearestStop_nullInputs_throwsNullPointerException() {
        assertThrows(
            NullPointerException.class,
            () -> StopLocator.findNearest(null, List.of(klSentral))
        );

        assertThrows(
            NullPointerException.class,
            () -> StopLocator.findNearest(
                new GeoLocation(3.135, 101.686, "Test", false),
                null
            )
        );
    }
}
