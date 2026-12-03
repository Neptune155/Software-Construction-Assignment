
package com.transport.model;

import java.util.List;

/**
 * Represents a complete journey containing one or more trips.
 * Calculates the total duration, fare, transfers and accessibility.
 */
public final class JourneyOption {

    private final List<Trip> trips;
    private final int totalDurationMinutes;
    private final double totalFare;
    private final int transferCount;
    private final boolean stepFreeAccessible;

    /**
     * Creates a journey option from a list of trips.
     *
     * @param trips trips included in the journey
     */
    public JourneyOption(List<Trip> trips) {

        if (trips == null || trips.isEmpty()) {
            throw new IllegalArgumentException(
                "Journey must contain at least one trip."
            );
        }

        this.trips = List.copyOf(trips);

        int duration = 0;
        double fare = 0.0;
        boolean accessible = true;

        for (Trip trip : this.trips) {
            duration += trip.getDurationMinutes();
            fare += trip.getFare();

            accessible = accessible
                && trip.isStepFreeAccessible();
        }

        this.totalDurationMinutes = duration;
        this.totalFare = fare;
        this.transferCount = this.trips.size() - 1;
        this.stepFreeAccessible = accessible;
    }

    public List<Trip> getTrips() {
        return trips;
    }

    public int getTotalDurationMinutes() {
        return totalDurationMinutes;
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
