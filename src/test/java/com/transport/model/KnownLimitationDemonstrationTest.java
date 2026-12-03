package com.transport.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.util.List;

/** Intentionally failing test: same-day Trip does not yet support overnight journeys. */
public class KnownLimitationDemonstrationTest {
    @Disabled("Demonstration only: enable explicitly to capture evidence of the overnight-trip limitation")
    @Test
    void constructor_overnightArrival_shouldSupportNextDayButFails() {
        Stop a = new Stop("A", "First", 3, 101, true);
        Stop b = new Stop("B", "Second", 3.1, 101.1, true);
        Route route = new Route("R", "Night service", TransportMode.BUS, List.of(a,b));
        Trip nextDay = new Trip("N", route, a, b, LocalTime.of(23, 50),
            LocalTime.of(0, 20), 2.0, true, TripStatus.ON_TIME, 0);
        assertEquals(30, nextDay.getDurationMinutes());
    }
}
