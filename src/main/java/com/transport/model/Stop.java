package com.transport.model;

import com.transport.util.GeoUtils;
import com.transport.util.InputValidator;
import java.util.Objects;

/** An identifiable public transport stop. Equality is based on its immutable identifier. */
public final class Stop {
    private final String stopId;
    private final String name;
    private final double latitude;
    private final double longitude;
    private final boolean stepFree;

    /** Creates a validated transport stop. */
    public Stop(String stopId, String name, double latitude, double longitude, boolean stepFree) {
        InputValidator.requireNonBlank(stopId, "stopId");
        InputValidator.requireNonBlank(name, "name");
        GeoUtils.validateCoordinate(latitude, longitude);
        this.stopId = stopId;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.stepFree = stepFree;
    }

    /** Returns the unique stop ID. */
    public String getStopId() { return stopId; }
    /** Returns the stop name. */
    public String getName() { return name; }
    /** Returns the stop latitude. */
    public double getLatitude() { return latitude; }
    /** Returns the stop longitude. */
    public double getLongitude() { return longitude; }
    /** Returns whether step-free access is available in the sample data. */
    public boolean isStepFree() { return stepFree; }

    @Override public boolean equals(Object other) {
        return other instanceof Stop stop && stopId.equals(stop.stopId);
    }
    @Override public int hashCode() { return Objects.hash(stopId); }
    @Override public String toString() { return name + " (" + stopId + ")"; }
}
