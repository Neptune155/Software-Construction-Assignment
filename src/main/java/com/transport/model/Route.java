package com.transport.model;

import com.transport.util.InputValidator;
import java.util.List;
import java.util.Objects;

/** An ordered set of stops on one public transport service line. */
public final class Route {
    private final String routeId;
    private final String name;
    private final TransportMode mode;
    private final List<Stop> stops;

    /** Creates a route with two or more distinct stops. */
    public Route(String routeId, String name, TransportMode mode, List<Stop> stops) {
        InputValidator.requireNonBlank(routeId, "routeId");
        InputValidator.requireNonBlank(name, "name");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(stops, "stops");
        if (stops.size() < 2 || stops.stream().anyMatch(Objects::isNull)
                || stops.stream().distinct().count() != stops.size()) {
            throw new IllegalArgumentException("Route needs at least two distinct non-null stops");
        }
        this.routeId = routeId;
        this.name = name;
        this.mode = mode;
        this.stops = List.copyOf(stops);
    }

    /** Returns the ID. */
    public String getRouteId() { return routeId; }
    /** Returns the public route name. */
    public String getName() { return name; }
    /** Returns the travel mode. */
    public TransportMode getMode() { return mode; }
    /** Returns the unmodifiable ordered list of stops. */
    public List<Stop> getStops() { return stops; }
    /** Tests membership using stop IDs. */
    public boolean containsStop(Stop stop) { return stops.contains(stop); }
    /** Returns zero-based index or -1 for a stop not on the route. */
    public int getStopIndex(Stop stop) { return stops.indexOf(stop); }
    @Override public String toString() { return name + " (" + mode + ")"; }
}
