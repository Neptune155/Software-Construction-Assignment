package com.transport.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TripTest {
    private final Stop a = new Stop("A", "A", 3, 101, true);
    private final Stop b = new Stop("B", "B", 3.1, 101.1, true);
    private final Route r = new Route("R", "Sample", TransportMode.LRT, List.of(a,b));
    private Trip trip() { return new Trip("T", r, a, b, LocalTime.of(8,0), LocalTime.of(8,20), 2.5, true, TripStatus.ON_TIME, 0); }
    @Test void getDurationMinutes_twentyMinuteTrip_returnsTwenty() { assertEquals(20, trip().getDurationMinutes()); }
    @Test void getEffectiveArrival_fiveMinuteDelay_returnsLaterTime() {
        Trip t = trip(); t.setDelayMinutes(5); assertEquals(LocalTime.of(8,25), t.getEffectiveArrival());
    }
    @Test void setStatus_delayed_updatesStatus() { Trip t=trip(); t.setStatus(TripStatus.DELAYED); assertEquals(TripStatus.DELAYED,t.getStatus()); }
    @Test void setDelayMinutes_negative_throwsException() { assertThrows(IllegalArgumentException.class, () -> trip().setDelayMinutes(-1)); }
    @Test void constructor_reverseStops_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Trip("X",r,b,a,LocalTime.of(8,0),LocalTime.of(9,0),2,true,TripStatus.ON_TIME,0));
    }
    @Test void constructor_negativeFare_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Trip("X",r,a,b,LocalTime.of(8,0),LocalTime.of(9,0),-1,true,TripStatus.ON_TIME,0));
    }
    @ParameterizedTest @ValueSource(ints = {0, 5, 15})
    void setDelayMinutes_nonnegative_updatesDelay(int delay) { Trip t=trip(); t.setDelayMinutes(delay); assertEquals(delay,t.getDelayMinutes()); }
    @Test void getTripFields_validTrip_returnsExpectedFields() {
        Trip t=trip(); assertAll(() -> assertEquals("T", t.getTripId()),
        () -> assertSame(r,t.getRoute()), () -> assertEquals(a,t.getOrigin()),
        () -> assertEquals(b,t.getDestination()), () -> assertEquals(2.5,t.getFare()),
        () -> assertTrue(t.isStepFreeAccessible()));
    }
    @Test void constructor_equalArrivalDeparture_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Trip("X",r,a,b,LocalTime.of(8,0),LocalTime.of(8,0),2,true,TripStatus.ON_TIME,0));
    }
}
