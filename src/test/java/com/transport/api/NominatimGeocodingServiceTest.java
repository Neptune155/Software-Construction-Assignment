package com.transport.api;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class NominatimGeocodingServiceTest {

    private HttpServer server;
    private final AtomicReference<ServerResponse> nextResponse =
        new AtomicReference<>(new ServerResponse(200, "[]", 0));
    private final AtomicReference<String> lastUserAgent =
        new AtomicReference<>();
    private final AtomicReference<String> lastQuery =
        new AtomicReference<>();
    private final AtomicInteger requestCount = new AtomicInteger();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search", exchange -> {
            requestCount.incrementAndGet();
            lastUserAgent.set(exchange.getRequestHeaders().getFirst("User-Agent"));
            lastQuery.set(exchange.getRequestURI().getRawQuery());

            ServerResponse configured = nextResponse.get();

            if (configured.delayMillis() > 0) {
                try {
                    Thread.sleep(configured.delayMillis());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }

            byte[] body = configured.body().getBytes(StandardCharsets.UTF_8);

            try {
                exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json; charset=utf-8"
                );
                exchange.sendResponseHeaders(configured.status(), body.length);
                exchange.getResponseBody().write(body);
            } catch (IOException ignored) {
                // A timeout test may close the client connection before
                // the delayed local test server writes its response.
            } finally {
                exchange.close();
            }
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private NominatimGeocodingService service() {
        return service(Duration.ofSeconds(2));
    }

    private NominatimGeocodingService service(Duration timeout) {
        return new NominatimGeocodingService(
            "http://127.0.0.1:" + server.getAddress().getPort() + "/search",
            timeout,
            0
        );
    }

    private void respond(int status, String body) {
        nextResponse.set(new ServerResponse(status, body, 0));
    }

    private static String locationJson() {
        return """
            [
              {
                "display_name": "KL Sentral, Kuala Lumpur, Malaysia",
                "lat": "3.1340",
                "lon": "101.6860"
              }
            ]
            """;
    }

    @Test
    void geocode_successfulResponse_parsesLocationAndSendsRequiredHeaders() throws Exception {
        respond(200, locationJson());

        Optional<GeoLocation> result = service().geocode("KL Sentral");

        assertTrue(result.isPresent());
        assertEquals(3.1340, result.get().latitude(), 0.0001);
        assertEquals(101.6860, result.get().longitude(), 0.0001);
        assertEquals(
            "KL Sentral, Kuala Lumpur, Malaysia",
            result.get().displayName()
        );
        assertFalse(result.get().cached());
        assertNotNull(lastUserAgent.get());
        assertTrue(lastUserAgent.get().contains("SmartPublicTransportJourneyPlanner"));
        assertTrue(lastQuery.get().contains("format=json"));
        assertTrue(lastQuery.get().contains("countrycodes=my"));
        assertTrue(lastQuery.get().contains("q=KL+Sentral"));
    }

    @Test
    void geocode_noMatches_returnsEmptyResult() throws Exception {
        respond(200, "[]");

        assertTrue(service().geocode("Unknown landmark").isEmpty());
    }

    @Test
    void geocode_notFoundResponse_returnsFriendlyMessage() {
        respond(404, "{}");

        ApiException exception = assertThrows(
            ApiException.class,
            () -> service().geocode("No such address")
        );

        assertTrue(exception.getMessage().contains("could not find"));
    }

    @Test
    void geocode_serverErrorResponse_returnsFriendlyMessage() {
        respond(500, "{\"error\":\"temporary failure\"}");

        ApiException exception = assertThrows(
            ApiException.class,
            () -> service().geocode("KL Sentral")
        );

        assertTrue(exception.getMessage().contains("having problems"));
    }

    @Test
    void geocode_otherClientError_returnsFriendlyMessage() {
        respond(400, "{\"error\":\"bad request\"}");

        ApiException exception = assertThrows(
            ApiException.class,
            () -> service().geocode("KL Sentral")
        );

        assertTrue(exception.getMessage().contains("rejected"));
    }

    @Test
    void geocode_rateLimitResponse_returnsFriendlyMessage() {
        respond(429, "{\"error\":\"rate limited\"}");

        ApiException exception = assertThrows(
            ApiException.class,
            () -> service().geocode("KL Sentral")
        );

        assertTrue(exception.getMessage().contains("too many requests"));
    }

    @Test
    void geocode_refreshFails_usesLastKnownLocation() throws Exception {
        respond(200, locationJson());
        NominatimGeocodingService geocoder = service();

        GeoLocation first = geocoder.geocode("KL Sentral").orElseThrow();
        assertFalse(first.cached());

        respond(500, "{\"error\":\"temporary failure\"}");

        GeoLocation fallback = geocoder.geocode("KL Sentral").orElseThrow();

        assertTrue(fallback.cached());
        assertEquals(first.latitude(), fallback.latitude(), 0.0001);
        assertEquals(first.longitude(), fallback.longitude(), 0.0001);
        assertEquals(2, requestCount.get());
    }

    @Test
    void geocode_cachedQuery_refreshesFromApiBeforeUsingFallback()
            throws Exception {
        respond(200, locationJson());
        NominatimGeocodingService geocoder = service();

        geocoder.geocode("KL Sentral").orElseThrow();
        respond(200, """
            [
              {
                "display_name": "Updated KL Sentral",
                "lat": "3.1350",
                "lon": "101.6870"
              }
            ]
            """);

        GeoLocation refreshed = geocoder.geocode("KL Sentral").orElseThrow();

        assertEquals(2, requestCount.get());
        assertEquals("Updated KL Sentral", refreshed.displayName());
        assertFalse(refreshed.cached());
    }

    @Test
    void geocode_malformedJsonOrCoordinates_throwsApiException() {
        respond(200, "{not-json");

        ApiException malformed = assertThrows(
            ApiException.class,
            () -> service().geocode("KL Sentral")
        );
        assertTrue(malformed.getMessage().contains("could not understand"));

        respond(200, """
            [{"display_name":"Invalid","lat":"999","lon":"101.0"}]
            """);

        ApiException coordinates = assertThrows(
            ApiException.class,
            () -> service().geocode("Invalid coordinates")
        );
        assertTrue(coordinates.getMessage().contains("could not understand"));
    }

    @Test
    void sendRequest_slowResponse_appliesTimeout() {
        nextResponse.set(new ServerResponse(200, locationJson(), 300));

        ApiException exception = assertThrows(
            ApiException.class,
            () -> service(Duration.ofMillis(75)).geocode("KL Sentral")
        );

        assertTrue(exception.getMessage().contains("Cannot reach"));
    }

    @Test
    void geocode_blankQueryOrInvalidConstructor_throwsApiException() {
        assertThrows(
            ApiException.class,
            () -> service().geocode("   ")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new NominatimGeocodingService(" ", Duration.ofSeconds(1), 0)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new NominatimGeocodingService(
                "ftp://example.com/search",
                Duration.ofSeconds(1),
                0
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new NominatimGeocodingService(
                "http://localhost/search",
                Duration.ZERO,
                0
            )
        );
    }

    private record ServerResponse(int status, String body, long delayMillis) {
    }
}
