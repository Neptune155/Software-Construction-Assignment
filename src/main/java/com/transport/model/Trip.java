package com.transport.model;

import com.transport.util.InputValidator;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

/** A service travelling between two ordered stops on a route. */
public final class Trip {
    private final String tripId;
    private final Route route;
    private final Stop origin;
    private final Stop destination;
    private final LocalTime departure;
    private final LocalTime arrival;
    private final double fare;
    private final boolean stepFreeAccessible;
    private TripStatus status;
    private int delayMinutes;

    /** Creates a validated scheduled trip (same-day arrival for this prototype). */
    public Trip(String tripId, Route route, Stop origin, Stop destination,
                LocalTime departure, LocalTime arrival, double fare, boolean stepFreeAccessible,
                TripStatus status, int delayMinutes) {
        InputValidator.requireNonBlank(tripId, "tripId");
        this.route = Objects.requireNonNull(route, "route");
        InputValidator.requireDifferentStops(origin, destination);
        if (route.getStopIndex(origin) < 0 || route.getStopIndex(origin) >= route.getStopIndex(destination)) {
            throw new IllegalArgumentException("Stops must be on the route in travel order");
        }
        this.departure = Objects.requireNonNull(departure, "departure");
        this.arrival = Objects.requireNonNull(arrival, "arrival");
        if (!arrival.isAfter(departure) || !Double.isFinite(fare) || fare < 0) {
            throw new IllegalArgumentException("Invalid trip schedule or fare");
        }
        this.tripId = tripId;
        this.origin = origin;
        this.destination = destination;
        this.fare = fare;
        this.stepFreeAccessible = stepFreeAccessible;
        setStatus(status);
        setDelayMinutes(delayMinutes);
    }

    /** Returns the unique trip ID. */
    public String getTripId() { return tripId; }
    /** Returns the parent route. */
    public Route getRoute() { return route; }
    /** Returns the origin. */
    public Stop getOrigin() { return origin; }
    /** Returns the destination. */
    public Stop getDestination() { return destination; }
    /** Returns the planned departure. */
    public LocalTime getDeparture() { return departure; }
    /** Returns the planned arrival. */
    public LocalTime getArrival() { return arrival; }
    /** Returns the sample fare in MYR. */
    public double getFare() { return fare; }
    /** Returns the accessibility flag assigned to the service. */
    public boolean isStepFreeAccessible() { return stepFreeAccessible; }
    /** Returns the current trip status. */
    public TripStatus getStatus() { return status; }
    /** Returns the current delay in minutes. */
    public int getDelayMinutes() { return delayMinutes; }
    /** Returns the scheduled travel duration in minutes. */
    public int getDurationMinutes() { return Math.toIntExact(Duration.between(departure, arrival).toMinutes()); }
    /** Returns expected arrival after the recorded delay. */
    public LocalTime getEffectiveArrival() { return arrival.plusMinutes(delayMinutes); }
    /** Updates the status; cancellation and delay alerts are handled by the service/Observer layer. */
    public void setStatus(TripStatus status) { this.status = Objects.requireNonNull(status, "status"); }
    /** Updates delay minutes, rejecting negative values. */
    public void setDelayMinutes(int delayMinutes) {
        if (delayMinutes < 0) throw new IllegalArgumentException("Delay cannot be negative");
        this.delayMinutes = delayMinutes;
    }
}
