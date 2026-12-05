package com.transport.api;

import java.util.Optional;

public interface GeocodingService {

    Optional<GeoLocation> geocode(String query) throws ApiException;
}