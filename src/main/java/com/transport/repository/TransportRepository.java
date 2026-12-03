package com.transport.repository;

import com.transport.model.*;
import java.util.List;
import java.util.Optional;

/** Read-only access to transport data, replaceable by an API or database repository. */
public interface TransportRepository {
    /** Returns every known stop. */
    List<Stop> getAllStops();
    /** Looks up a stop by name without regard to case. */
    Optional<Stop> findStopByName(String name);
    /** Returns every known route. */
    List<Route> getAllRoutes();
    /** Returns every known trip. */
    List<Trip> getAllTrips();
    /** Returns trips departing at the given stop. */
    List<Trip> getTripsFrom(Stop stop);
    /** Returns trips on the given route. */
    List<Trip> getTripsByRoute(Route route);
}
