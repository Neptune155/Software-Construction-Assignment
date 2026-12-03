package com.transport.util;

/** Geographical calculation helpers. */
public final class GeoUtils {
    private static final double EARTH_RADIUS_KM = 6371.0088;
    private GeoUtils() { }

    /** Returns the approximate great-circle distance between two coordinates in kilometres. */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        validateCoordinate(lat1, lon1);
        validateCoordinate(lat2, lon2);
        double latDelta = Math.toRadians(lat2 - lat1);
        double lonDelta = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(latDelta / 2), 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.pow(Math.sin(lonDelta / 2), 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(Math.min(1.0, a)));
    }

    /** Rejects coordinates outside terrestrial latitude and longitude ranges. */
    public static void validateCoordinate(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid latitude or longitude");
        }
    }
}
