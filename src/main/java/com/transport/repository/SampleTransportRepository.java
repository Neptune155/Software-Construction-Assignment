
package com.transport.repository;

import com.transport.model.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Synthetic demonstration data for the Kuala Lumpur transport network.
 * All schedules and fares are sample data, not live operator information.
 */
public final class SampleTransportRepository
        implements TransportRepository {

    private final List<Stop> stops;
    private final List<Route> routes;
    private final List<Trip> trips;

    public SampleTransportRepository() {

        // ==========================================
        // 1. TRANSPORT STATIONS
        // ==========================================

        Stop sentral = new Stop(
            "S01", "KL Sentral", 3.1340, 101.6860, true
        );

        Stop pasar = new Stop(
            "S02", "Pasar Seni", 3.1428, 101.6953, true
        );

        Stop masjid = new Stop(
            "S03", "Masjid Jamek", 3.1493, 101.6968, true
        );

        Stop klcc = new Stop(
            "S04", "KLCC", 3.1587, 101.7133, true
        );

        Stop ampang = new Stop(
            "S05", "Ampang Park", 3.1596, 101.7186, true
        );

        Stop muzium = new Stop(
            "S06", "Muzium Negara", 3.1371, 101.6871, true
        );

        Stop bukit = new Stop(
            "S07", "Bukit Bintang", 3.1467, 101.7114, true
        );

        this.stops = List.of(
            sentral, pasar, masjid, klcc,
            ampang, muzium, bukit
        );

        // ==========================================
        // 2. TRANSPORT ROUTES
        // ==========================================

        // LRT forward direction
        Route lrt = new Route(
            "R01",
            "Kelana Jaya Line (sample segment)",
            TransportMode.LRT,
            List.of(sentral, pasar, masjid, klcc, ampang)
        );

        // MRT forward direction
        Route mrt = new Route(
            "R02",
            "Kajang Line (sample segment)",
            TransportMode.MRT,
            List.of(muzium, pasar, bukit)
        );

        // LRT reverse direction
        Route lrtReverse = new Route(
            "R01-REV",
            "Kelana Jaya Line (reverse sample segment)",
            TransportMode.LRT,
            List.of(ampang, klcc, masjid, pasar, sentral)
        );

        // MRT reverse direction
        Route mrtReverse = new Route(
            "R02-REV",
            "Kajang Line (reverse sample segment)",
            TransportMode.MRT,
            List.of(bukit, pasar, muzium)
        );

        // Direct bus
        Route busDirect = new Route(
            "R03",
            "City Bus Line A",
            TransportMode.BUS,
            List.of(sentral, bukit)
        );

        // Reverse direct bus
        Route busDirectReverse = new Route(
            "R03-REV",
            "City Bus Line A (reverse)",
            TransportMode.BUS,
            List.of(bukit, sentral)
        );

        // Direct monorail
        Route monorail = new Route(
            "R04",
            "City Monorail Line",
            TransportMode.MONORAIL,
            List.of(sentral, bukit)
        );

        // Reverse monorail
        Route monorailReverse = new Route(
            "R04-REV",
            "City Monorail Line (reverse)",
            TransportMode.MONORAIL,
            List.of(bukit, sentral)
        );

        // Bus between KLCC and Bukit Bintang
        Route busKlccBukit = new Route(
            "R05",
            "City Bus Line B",
            TransportMode.BUS,
            List.of(klcc, bukit)
        );

        // Reverse bus
        Route busBukitKlcc = new Route(
            "R05-REV",
            "City Bus Line B (reverse)",
            TransportMode.BUS,
            List.of(bukit, klcc)
        );

        this.routes = List.of(
            lrt,
            mrt,
            lrtReverse,
            mrtReverse,
            busDirect,
            busDirectReverse,
            monorail,
            monorailReverse,
            busKlccBukit,
            busBukitKlcc
        );

        // ==========================================
        // 3. SCHEDULED TRANSPORT TRIPS
        // ==========================================

        this.trips = List.of(

            // --------------------------------------
            // FORWARD JOURNEY OPTIONS
            // --------------------------------------

            // Option 1: LRT + MRT (Fastest)
            new Trip(
                "T01", lrt, sentral, pasar,
                LocalTime.of(8, 0),
                LocalTime.of(8, 9),
                1.50, false,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T02", mrt, pasar, bukit,
                LocalTime.of(8, 10),
                LocalTime.of(8, 19),
                1.50, true,
                TripStatus.ON_TIME, 0
            ),

            // Option 2: Direct Bus (Cheapest)
            new Trip(
                "T03", busDirect, sentral, bukit,
                LocalTime.of(8, 0),
                LocalTime.of(8, 30),
                1.50, true,
                TripStatus.ON_TIME, 0
            ),

            // Option 3: Direct Monorail (Fewest Transfers)
            new Trip(
                "T04", monorail, sentral, bukit,
                LocalTime.of(8, 0),
                LocalTime.of(8, 25),
                2.20, false,
                TripStatus.ON_TIME, 0
            ),

            // Option 4: LRT + Bus (Step-Free)
            new Trip(
                "T05", lrt, sentral, klcc,
                LocalTime.of(8, 0),
                LocalTime.of(8, 12),
                1.80, true,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T06", busKlccBukit, klcc, bukit,
                LocalTime.of(8, 13),
                LocalTime.of(8, 23),
                1.60, true,
                TripStatus.ON_TIME, 0
            ),

            // --------------------------------------
            // REVERSE JOURNEY OPTIONS
            // --------------------------------------

            // MRT: Bukit Bintang to Pasar Seni
            new Trip(
                "T07", mrtReverse, bukit, pasar,
                LocalTime.of(9, 0),
                LocalTime.of(9, 9),
                1.50, true,
                TripStatus.ON_TIME, 0
            ),

            // LRT: Pasar Seni to KL Sentral
            new Trip(
                "T08", lrtReverse, pasar, sentral,
                LocalTime.of(9, 10),
                LocalTime.of(9, 19),
                1.50, false,
                TripStatus.ON_TIME, 0
            ),

            // Direct bus reverse
            new Trip(
                "T09", busDirectReverse, bukit, sentral,
                LocalTime.of(9, 0),
                LocalTime.of(9, 30),
                1.50, true,
                TripStatus.ON_TIME, 0
            ),

            // Direct monorail reverse
            new Trip(
                "T10", monorailReverse, bukit, sentral,
                LocalTime.of(9, 0),
                LocalTime.of(9, 25),
                2.20, false,
                TripStatus.ON_TIME, 0
            ),

            // Bus: Bukit Bintang to KLCC
            new Trip(
                "T11", busBukitKlcc, bukit, klcc,
                LocalTime.of(9, 0),
                LocalTime.of(9, 10),
                1.60, true,
                TripStatus.ON_TIME, 0
            ),

            // LRT: KLCC to KL Sentral
            new Trip(
                "T12", lrtReverse, klcc, sentral,
                LocalTime.of(9, 11),
                LocalTime.of(9, 23),
                1.80, true,
                TripStatus.ON_TIME, 0
            ),

            // --------------------------------------
            // ADDITIONAL LRT STATIONS
            // --------------------------------------

            new Trip(
                "T13", lrt, pasar, masjid,
                LocalTime.of(8, 30),
                LocalTime.of(8, 36),
                0.80, true,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T14", lrt, masjid, klcc,
                LocalTime.of(8, 40),
                LocalTime.of(8, 48),
                0.90, true,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T15", lrt, klcc, ampang,
                LocalTime.of(8, 52),
                LocalTime.of(8, 58),
                0.80, true,
                TripStatus.ON_TIME, 0
            ),

            // Reverse LRT segments
            new Trip(
                "T16", lrtReverse, ampang, klcc,
                LocalTime.of(9, 0),
                LocalTime.of(9, 6),
                0.80, true,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T17", lrtReverse, klcc, masjid,
                LocalTime.of(9, 10),
                LocalTime.of(9, 18),
                0.90, true,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T18", lrtReverse, masjid, pasar,
                LocalTime.of(9, 22),
                LocalTime.of(9, 28),
                0.80, true,
                TripStatus.ON_TIME, 0
            ),

            // --------------------------------------
            // ADDITIONAL MRT CONNECTIONS
            // --------------------------------------

            new Trip(
                "T19", mrt, muzium, pasar,
                LocalTime.of(8, 0),
                LocalTime.of(8, 8),
                1.00, true,
                TripStatus.ON_TIME, 0
            ),

            new Trip(
                "T20", mrtReverse, pasar, muzium,
                LocalTime.of(9, 20),
                LocalTime.of(9, 28),
                1.00, true,
                TripStatus.ON_TIME, 0
            )
        );
    }

    // ==========================================
    // 4. REPOSITORY METHODS
    // ==========================================

    @Override
    public List<Stop> getAllStops() {
        return stops;
    }

    @Override
    public Optional<Stop> findStopByName(String name) {

        if (name == null) {
            return Optional.empty();
        }

        return stops.stream()
            .filter(stop ->
                stop.getName().equalsIgnoreCase(name.trim())
            )
            .findFirst();
    }

    @Override
    public List<Route> getAllRoutes() {
        return routes;
    }

    @Override
    public List<Trip> getAllTrips() {
        return trips;
    }

    @Override
    public List<Trip> getTripsFrom(Stop stop) {

        return trips.stream()
            .filter(trip ->
                Objects.equals(trip.getOrigin(), stop)
            )
            .toList();
    }

    @Override
    public List<Trip> getTripsByRoute(Route route) {

        return trips.stream()
            .filter(trip -> trip.getRoute() == route)
            .toList();
    }
}
