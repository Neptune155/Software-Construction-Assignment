package com.transport.api;

public record GeoLocation(
        double latitude,
        double longitude,
        String displayName,
        boolean cached) {

    public GeoLocation {
        if (!Double.isFinite(latitude)
                || latitude < -90 || latitude > 90
                || !Double.isFinite(longitude)
                || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid coordinates.");
        }

        displayName = displayName == null ? "" : displayName;
    }

    public GeoLocation asCached() {
        return new GeoLocation(
            latitude,
            longitude,
            displayName,
            true
        );
    }
}