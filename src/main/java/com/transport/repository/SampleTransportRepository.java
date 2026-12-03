
package com.transport.repository;

import com.transport.model.*;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Synthetic demonstration data for the Kuala Lumpur transport network.
 * Times, fares and accessibility are NOT live operator data.
 */
public final class SampleTransportRepository implements TransportRepository {

    private final List<Stop> stops;
    private final List<Route> routes;
    private final List<Trip> trips;

    /**
     * Creates a small, deterministic Kuala Lumpur-themed sample network.
     */
    public SampleTransportRepository() {

        // Create transport stops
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

        // Create transport routes
        Route lrt = new Route(
            "R01",
            "Kelana Jaya Line (sample segment)",
            TransportMode.LRT,
            List.of(sentral, pasar, masjid, klcc, ampang)
        );

        Route mrt = new Route(
            "R02",
            "Kajang Line (sample segment)",
            TransportMode.MRT,
            List.of(muzium, pasar, bukit)
        );

        this.routes = List.of(lrt, mrt);

        // Create sample scheduled trips
        this.trips = List.of(

            // T01: KL Sentral to KLCC (LRT)
            new Trip(
                "T01", lrt, sentral, klcc,
                LocalTime.of(8, 0),
                LocalTime.of(8, 22),
                2.60, true,
                TripStatus.ON_TIME, 0
            ),

            // T02: KL Sentral to Ampang Park (LRT)
            new Trip(
                "T02", lrt, sentral, ampang,
                LocalTime.of(8, 15),
                LocalTime.of(8, 43),
                3.10, true,
                TripStatus.DELAYED, 5
            ),

            // T03: Muzium Negara to Bukit Bintang (MRT)
            new Trip(
                "T03", mrt, muzium, bukit,
                LocalTime.of(9, 0),
                LocalTime.of(9, 17),
                2.40, true,
                TripStatus.ON_TIME, 0
            ),

            // T04: KL Sentral to Pasar Seni (LRT)
            new Trip(
                "T04", lrt, sentral, pasar,
                LocalTime.of(8, 0),
                LocalTime.of(8, 10),
                1.20, true,
                TripStatus.ON_TIME, 0
            ),

            // T05: Pasar Seni to Bukit Bintang (MRT)
            new Trip(
                "T05", mrt, pasar, bukit,
                LocalTime.of(8, 15),
                LocalTime.of(8, 30),
                1.80, true,
                TripStatus.ON_TIME, 0
            )
        );
    }

    // Return all transport stops
    @Override
    public List<Stop> getAllStops() {
        return stops;
    }

    // Find a stop by name (case-insensitive)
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

    // Return all transport routes
    @Override
    public List<Route> getAllRoutes() {
        return routes;
    }

    // Return all scheduled trips
    @Override
    public List<Trip> getAllTrips() {
        return trips;
    }

    // Find trips departing from a particular stop
    @Override
    public List<Trip> getTripsFrom(Stop stop) {

        return trips.stream()
            .filter(trip ->
                Objects.equals(trip.getOrigin(), stop)
            )
            .toList();
    }

    // Find trips operating on a particular route
    @Override
    public List<Trip> getTripsByRoute(Route route) {

        return trips.stream()
            .filter(trip -> trip.getRoute() == route)
            .toList();
    }
}
