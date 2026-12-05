package com.transport.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JourneyOptionTest {

    private final Stop a = new Stop("A", "Stop A", 3.1000, 101.1000, true);
    private final Stop b = new Stop("B", "Stop B", 3.1100, 101.1100, true);
    private final Stop c = new Stop("C", "Stop C", 3.1200, 101.1200, true);

    private final Route routeAB =
        new Route("R1", "Route A-B", TransportMode.LRT, List.of(a, b));

    private final Route routeBC =
        new Route("R2", "Route B-C", TransportMode.MRT, List.of(b, c));

    @Test
    void calculateJourneyTimes_withWaitingAndDelay_returnsRideWaitingAndElapsedTimes() {
        Trip first = new Trip(
            "T1", routeAB, a, b,
            LocalTime.of(8, 0), LocalTime.of(8, 10),
            1.50, true, TripStatus.DELAYED, 5
        );

        Trip second = new Trip(
            "T2", routeBC, b, c,
            LocalTime.of(8, 20), LocalTime.of(8, 30),
            1.20, true, TripStatus.DELAYED, 2
        );

        JourneyOption journey = new JourneyOption(List.of(first, second));

        assertEquals(20, journey.getTotalDurationMinutes());
        assertEquals(5, journey.getTotalWaitingMinutes());
        assertEquals(7, journey.getTotalDelayMinutes());
        assertEquals(32, journey.getTotalElapsedMinutes());
        assertEquals(2.70, journey.getTotalFare(), 0.001);
        assertEquals(1, journey.getTransferCount());
        assertTrue(journey.isStepFreeAccessible());
    }

    @Test
    void calculateWaitingTime_directJourney_returnsZero() {
        Trip trip = new Trip(
            "T3", routeAB, a, b,
            LocalTime.of(9, 0), LocalTime.of(9, 12),
            1.80, true, TripStatus.DELAYED, 3
        );

        JourneyOption journey = new JourneyOption(List.of(trip));

        assertEquals(12, journey.getTotalDurationMinutes());
        assertEquals(0, journey.getTotalWaitingMinutes());
        assertEquals(3, journey.getTotalDelayMinutes());
        assertEquals(15, journey.getTotalElapsedMinutes());
        assertEquals(0, journey.getTransferCount());
    }

    @Test
    void isStepFree_inaccessibleEndpoint_returnsFalse() {
        Stop inaccessible = new Stop(
            "X", "Station X", 3.1300, 101.1300, false
        );
        Route route = new Route(
            "RX", "Route to X", TransportMode.BUS, List.of(a, inaccessible)
        );
        Trip trip = new Trip(
            "TX", route, a, inaccessible,
            LocalTime.of(10, 0), LocalTime.of(10, 10),
            1.00, true, TripStatus.ON_TIME, 0
        );

        JourneyOption journey = new JourneyOption(List.of(trip));

        assertFalse(journey.isStepFreeAccessible());
    }

    @Test
    void constructor_nullOrEmptyTrips_throwsIllegalArgumentException() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new JourneyOption(List.of())
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new JourneyOption(null)
        );
    }
}
