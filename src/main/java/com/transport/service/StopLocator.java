package com.transport.service;

import com.transport.api.GeoLocation;
import com.transport.model.Stop;
import com.transport.util.GeoUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Finds the closest stop in the configured sample transport network. */
public final class StopLocator {

    private StopLocator() {
        // Utility class.
    }

    /**
     * Returns the closest non-null stop to a geocoded location.
     * The distance is a straight-line estimate in kilometres, not walking
     * distance or a live route distance.
     */
    public static Optional<StopMatch> findNearest(
            GeoLocation location,
            List<Stop> stops) {

        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(stops, "stops");

        return stops.stream()
            .filter(Objects::nonNull)
            .map(stop -> new StopMatch(
                stop,
                GeoUtils.haversineKm(
                    location.latitude(),
                    location.longitude(),
                    stop.getLatitude(),
                    stop.getLongitude()
                )
            ))
            .min(Comparator.comparingDouble(StopMatch::distanceKm));
    }

    public record StopMatch(Stop stop, double distanceKm) {
        public StopMatch {
            Objects.requireNonNull(stop, "stop");
            if (!Double.isFinite(distanceKm) || distanceKm < 0) {
                throw new IllegalArgumentException("Invalid stop distance.");
            }
        }
    }
}
