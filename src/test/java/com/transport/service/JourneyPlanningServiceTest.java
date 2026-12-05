
package com.transport.service;

import com.transport.model.*;
import com.transport.repository.TransportRepository;
import com.transport.repository.SampleTransportRepository;
import com.transport.strategy.FastestJourneyStrategy;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JourneyPlanningServiceTest {

    private final Stop a =
        new Stop("A", "Stop A", 3.1000, 101.1000, true);

    private final Stop b =
        new Stop("B", "Stop B", 3.1100, 101.1100, true);

    private final Stop c =
        new Stop("C", "Stop C", 3.1200, 101.1200, true);

    private final Route routeAB = new Route(
        "R1", "Route A-B", TransportMode.LRT, List.of(a, b)
    );

    private final Route routeBC = new Route(
        "R2", "Route B-C", TransportMode.MRT, List.of(b, c)
    );

    private Trip tripAB(TripStatus status, int delay) {
        return new Trip(
            "T1", routeAB, a, b,
            LocalTime.of(8, 0),
            LocalTime.of(8, 10),
            1.50, true, status, delay
        );
    }

    private Trip tripBC(LocalTime departure) {
        return new Trip(
            "T2", routeBC, b, c,
            departure,
            LocalTime.of(8, 30),
            1.20, true, TripStatus.ON_TIME, 0
        );
    }

    private TransportRepository repository(List<Trip> trips) {

        return new TransportRepository() {

            @Override
            public List<Stop> getAllStops() {
                return List.of(a, b, c);
            }

            @Override
            public Optional<Stop> findStopByName(String name) {
                if (name == null) {
                    return Optional.empty();
                }

                return getAllStops().stream()
                    .filter(s -> s.getName()
                        .equalsIgnoreCase(name.trim()))
                    .findFirst();
            }

            @Override
            public List<Route> getAllRoutes() {
                return List.of(routeAB, routeBC);
            }

            @Override
            public List<Trip> getAllTrips() {
                return trips;
            }

            @Override
            public List<Trip> getTripsFrom(Stop stop) {
                return trips.stream()
                    .filter(t -> t.getOrigin().equals(stop))
                    .toList();
            }

            @Override
            public List<Trip> getTripsByRoute(Route route) {
                return trips.stream()
                    .filter(t -> t.getRoute() == route)
                    .toList();
            }
        };
    }

    // ==========================================
    // 1. TEST DIRECT JOURNEY
    // ==========================================

    @Test
    void findJourneys_directConnection_returnsJourney() {

        JourneyPlanningService service =
            new JourneyPlanningService(
                repository(List.of(
                    tripAB(TripStatus.ON_TIME, 0)
                ))
            );

        List<JourneyOption> result = service.planJourney(
            a, b, new FastestJourneyStrategy()
        );

        assertEquals(1, result.size());
        assertEquals(10, result.get(0).getTotalDurationMinutes());
        assertEquals(1.50, result.get(0).getTotalFare(), 0.001);
        assertEquals(0, result.get(0).getTransferCount());
    }

    // ==========================================
    // 2. TEST JOURNEY WITH ONE TRANSFER
    // ==========================================

    @Test
    void findJourneys_oneTransfer_returnsJourney() {

        JourneyPlanningService service =
            new JourneyPlanningService(
                repository(List.of(
                    tripAB(TripStatus.ON_TIME, 0),
                    tripBC(LocalTime.of(8, 15))
                ))
            );

        List<JourneyOption> result = service.planJourney(
            a, c, new FastestJourneyStrategy()
        );

        assertEquals(1, result.size());

        JourneyOption journey = result.get(0);

        assertEquals(2, journey.getTrips().size());
        assertEquals(25, journey.getTotalDurationMinutes());
        assertEquals(2.70, journey.getTotalFare(), 0.001);
        assertEquals(1, journey.getTransferCount());
    }

    // ==========================================
    // 3. TEST CONNECTION TIMING
    // ==========================================

    @Test
    void findJourneys_departureTooEarly_rejectsConnection() {

        JourneyPlanningService service =
            new JourneyPlanningService(
                repository(List.of(
                    tripAB(TripStatus.DELAYED, 5),
                    tripBC(LocalTime.of(8, 14))
                ))
            );

        List<JourneyOption> result = service.planJourney(
            a, c, new FastestJourneyStrategy()
        );

        assertTrue(result.isEmpty());
    }

    // ==========================================
    // 4. TEST CANCELLED TRIPS
    // ==========================================

    @Test
    void findJourneys_cancelledTrip_excludesTrip() {

        JourneyPlanningService service =
            new JourneyPlanningService(
                repository(List.of(
                    tripAB(TripStatus.CANCELLED, 0)
                ))
            );

        List<JourneyOption> result = service.planJourney(
            a, b, new FastestJourneyStrategy()
        );

        assertTrue(result.isEmpty());
    }

    // ==========================================
    // 5. TEST SAME ORIGIN AND DESTINATION
    // ==========================================

    @Test
    void findJourneys_sameOriginAndDestination_returnsNoJourney() {

        JourneyPlanningService service =
            new JourneyPlanningService(repository(List.of()));

        assertThrows(
            IllegalArgumentException.class,
            () -> service.planJourney(
                a, a, new FastestJourneyStrategy()
            )
        );
    }

    // ==========================================
    // 6. INTEGRATION TEST USING SAMPLE REPOSITORY
    // ==========================================

    @Test
    void findJourneys_sampleRepository_returnsTransferJourney() {

        SampleTransportRepository sampleRepository =
            new SampleTransportRepository();

        JourneyPlanningService service =
            new JourneyPlanningService(sampleRepository);

        Stop origin = sampleRepository
            .findStopByName("KL Sentral")
            .orElseThrow();

        Stop destination = sampleRepository
            .findStopByName("Bukit Bintang")
            .orElseThrow();

        List<JourneyOption> result = service.planJourney(
            origin,
            destination,
            new FastestJourneyStrategy()
        );

        assertEquals(4, result.size());

        JourneyOption journey = result.get(0);

        assertEquals(2, journey.getTrips().size());
        assertEquals(18, journey.getTotalDurationMinutes());
        assertEquals(3.00, journey.getTotalFare(), 0.001);
        assertEquals(1, journey.getTransferCount());

        assertEquals(
            "Pasar Seni",
            journey.getTrips().get(0).getDestination().getName()
        );

        assertEquals(
            "Pasar Seni",
            journey.getTrips().get(1).getOrigin().getName()
        );

        assertEquals(
            "Bukit Bintang",
            journey.getTrips().get(1).getDestination().getName()
        );
    }
}
