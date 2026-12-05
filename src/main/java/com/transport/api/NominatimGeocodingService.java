package com.transport.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Nominatim geocoder with request timeouts, polite rate limiting and
 * session-level last-known-result fallback.
 */
public class NominatimGeocodingService implements GeocodingService {

    public static final String DEFAULT_BASE_URL =
        "https://nominatim.openstreetmap.org/search";

    private static final String MSG_NOT_FOUND =
        "The location service could not find that address. Please try another name.";

    private static final String MSG_SERVER_ERROR =
        "The location service is having problems right now. Please try again later.";

    private static final String MSG_UNREACHABLE =
        "Cannot reach the location service. Please check your internet connection.";

    private static final String MSG_BAD_RESPONSE =
        "The location service sent an answer we could not understand.";

    private static final String MSG_RATE_LIMIT =
        "The location service is receiving too many requests. Please wait and try again.";

    private static final String MSG_REQUEST_ERROR =
        "The location service rejected the search request. Please check the address and try again.";

    private static final String USER_AGENT =
        "SmartPublicTransportJourneyPlanner/1.0 (academic project)";

    private static final String QUERY_PARAMS =
        "?format=json&limit=1&countrycodes=my&q=";

    private static final Duration DEFAULT_TIMEOUT =
        Duration.ofSeconds(10);

    private static final long DEFAULT_MIN_REQUEST_INTERVAL_MS = 1000;

    private final HttpClient client;
    private final String baseUrl;
    private final Duration timeout;
    private final long minRequestIntervalMs;

    private final Map<String, GeoLocation> lastKnown =
        new ConcurrentHashMap<>();

    private final Object rateLimitLock = new Object();

    private long lastRequestTimeMillis = 0;

    public NominatimGeocodingService() {
        this(DEFAULT_BASE_URL, DEFAULT_TIMEOUT, DEFAULT_MIN_REQUEST_INTERVAL_MS);
    }

    public NominatimGeocodingService(String baseUrl) {
        this(baseUrl, DEFAULT_TIMEOUT, DEFAULT_MIN_REQUEST_INTERVAL_MS);
    }

    /**
     * Package-private constructor used by deterministic local HTTP tests.
     * Production callers should use one of the public constructors.
     */
    NominatimGeocodingService(
            String baseUrl,
            Duration timeout,
            long minRequestIntervalMs) {

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Base URL is required.");
        }

        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Timeout must be positive.");
        }

        if (minRequestIntervalMs < 0) {
            throw new IllegalArgumentException(
                "Minimum request interval cannot be negative."
            );
        }

        URI baseUri;
        try {
            baseUri = URI.create(baseUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Base URL is invalid.", exception);
        }

        if (!"http".equalsIgnoreCase(baseUri.getScheme())
                && !"https".equalsIgnoreCase(baseUri.getScheme())) {
            throw new IllegalArgumentException(
                "Base URL must use HTTP or HTTPS."
            );
        }

        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.minRequestIntervalMs = minRequestIntervalMs;
        this.client = HttpClient.newBuilder()
            .connectTimeout(timeout)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    }

    @Override
    public Optional<GeoLocation> geocode(String query)
            throws ApiException {

        if (query == null || query.isBlank()) {
            throw new ApiException("Please enter a location.");
        }

        String cleanQuery = query.trim().replaceAll("\\s+", " ");
        String key = cleanQuery.toLowerCase(Locale.ROOT);
        GeoLocation cached = lastKnown.get(key);

        try {
            Optional<GeoLocation> place =
                parseFirstPlace(fetchBody(cleanQuery));

            if (place.isPresent()) {
                lastKnown.put(key, place.get());
                return place;
            }

            // A valid but empty response can still use the last known result
            // for this exact query. It is marked cached in the returned value.
            return cached == null
                ? Optional.empty()
                : Optional.of(cached.asCached());

        } catch (ApiException exception) {
            // A previous successful result is safer than failing completely
            // when the API is temporarily unavailable.
            if (cached != null) {
                return Optional.of(cached.asCached());
            }
            throw exception;
        }
    }

    private void waitForRateLimit() throws ApiException {
        synchronized (rateLimitLock) {
            long elapsed =
                System.currentTimeMillis() - lastRequestTimeMillis;

            long wait =
                minRequestIntervalMs - elapsed;

            if (wait > 0) {
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new ApiException(
                        "Location lookup was interrupted. Please try again.",
                        exception
                    );
                }
            }

            lastRequestTimeMillis = System.currentTimeMillis();
        }
    }

    private String fetchBody(String query) throws ApiException {
        waitForRateLimit();

        String encoded =
            URLEncoder.encode(query, StandardCharsets.UTF_8);

        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(
                    URI.create(baseUrl + QUERY_PARAMS + encoded)
                )
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .timeout(timeout)
                .GET()
                .build();
        } catch (IllegalArgumentException exception) {
            throw new ApiException(MSG_BAD_RESPONSE, exception);
        }

        HttpResponse<String> response;
        try {
            response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );
        } catch (IOException exception) {
            throw new ApiException(MSG_UNREACHABLE, exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ApiException(MSG_UNREACHABLE, exception);
        }

        int status = response.statusCode();

        if (status == 404) {
            throw new ApiException(MSG_NOT_FOUND);
        }

        if (status == 429) {
            throw new ApiException(MSG_RATE_LIMIT);
        }

        if (status >= 500) {
            throw new ApiException(MSG_SERVER_ERROR);
        }

        if (status < 200 || status >= 300) {
            throw new ApiException(MSG_REQUEST_ERROR);
        }

        return response.body();
    }

    private Optional<GeoLocation> parseFirstPlace(String body)
            throws ApiException {

        try {
            if (body == null || body.isBlank()) {
                throw new IllegalStateException("Empty response body.");
            }

            var root = JsonParser.parseString(body);
            if (!root.isJsonArray()) {
                throw new IllegalStateException("Expected a JSON array.");
            }

            JsonArray results = root.getAsJsonArray();
            if (results.isEmpty()) {
                return Optional.empty();
            }

            if (!results.get(0).isJsonObject()) {
                throw new IllegalStateException("Expected a JSON object.");
            }

            JsonObject place = results.get(0).getAsJsonObject();

            if (!place.has("display_name")
                    || !place.has("lat")
                    || !place.has("lon")
                    || place.get("display_name").isJsonNull()
                    || place.get("lat").isJsonNull()
                    || place.get("lon").isJsonNull()) {
                throw new IllegalStateException(
                    "Required location fields are missing."
                );
            }

            String name = place.get("display_name").getAsString();
            double latitude = place.get("lat").getAsDouble();
            double longitude = place.get("lon").getAsDouble();

            if (name.isBlank()) {
                throw new IllegalStateException("Location name is empty.");
            }

            return Optional.of(
                new GeoLocation(latitude, longitude, name, false)
            );

        } catch (RuntimeException exception) {
            throw new ApiException(MSG_BAD_RESPONSE, exception);
        }
    }
}
