package com.transport.model;

import java.time.Duration;
import java.util.List;

/**
 * Represents a complete journey containing one or more trips.
 * Calculates ride time, elapsed time, transfer waiting, fare, transfers
 * and step-free accessibility.
 */
public final class JourneyOption {

    private final List<Trip> trips;
    private final int totalDurationMinutes;
    private final int totalElapsedMinutes;
    private final int totalWaitingMinutes;
    private final int totalDelayMinutes;
    private final double totalFare;
    private final int transferCount;
    private final boolean stepFreeAccessible;

    public JourneyOption(List<Trip> trips) {
        if (trips == null || trips.isEmpty()) {
            throw new IllegalArgumentException(
                "Journey must contain at least one trip."
            );
        }

        this.trips = List.copyOf(trips);

        int duration = 0;
        int waiting = 0;
        int delay = 0;
        double fare = 0.0;
        int transfers = 0;
        boolean accessible = true;

        String previousRouteId = null;
        Trip previousTrip = null;

        for (Trip trip : this.trips) {
            duration += trip.getDurationMinutes();
            fare += trip.getFare();
            delay += trip.getDelayMinutes();

            String currentRouteId = trip.getRoute().getRouteId();

            // A transfer occurs when changing transport routes.
            if (previousRouteId != null
                    && !previousRouteId.equals(currentRouteId)) {
                transfers++;
            }

            // Count only non-negative connection time after the previous
            // service's estimated arrival.
            if (previousTrip != null) {
                long connectionMinutes = Duration.between(
                    previousTrip.getEffectiveArrival(),
                    trip.getDeparture()
                ).toMinutes();

                waiting += (int) Math.max(0, connectionMinutes);
            }

            previousRouteId = currentRouteId;
            previousTrip = trip;

            // A journey is step-free only when the vehicle/service and
            // both endpoint stations support step-free access.
            accessible = accessible
                && trip.isStepFreeAccessible()
                && trip.getOrigin().isStepFree()
                && trip.getDestination().isStepFree();
        }

        this.totalDurationMinutes = duration;
        this.totalWaitingMinutes = waiting;
        this.totalDelayMinutes = delay;
        this.totalElapsedMinutes = duration + waiting + delay;
        this.totalFare = fare;
        this.transferCount = transfers;
        this.stepFreeAccessible = accessible;
    }

    public List<Trip> getTrips() {
        return trips;
    }

    /** Sum of scheduled in-vehicle durations, excluding waiting and delays. */
    public int getTotalDurationMinutes() {
        return totalDurationMinutes;
    }

    /** Estimated end-to-end time including connection waiting and delays. */
    public int getTotalElapsedMinutes() {
        return totalElapsedMinutes;
    }

    /** Total connection waiting between consecutive services. */
    public int getTotalWaitingMinutes() {
        return totalWaitingMinutes;
    }

    /** Sum of the delay minutes currently recorded against the trips. */
    public int getTotalDelayMinutes() {
        return totalDelayMinutes;
    }

    public double getTotalFare() {
        return totalFare;
    }

    public int getTransferCount() {
        return transferCount;
    }

    public boolean isStepFreeAccessible() {
        return stepFreeAccessible;
    }
}
