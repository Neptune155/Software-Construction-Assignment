
package com.transport.repository;

import com.transport.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleTransportRepositoryTest {

    private final SampleTransportRepository repository =
        new SampleTransportRepository();

    // ==========================================
    // 1. TEST TRANSPORT DATA
    // ==========================================

    @Test
    void getAllStops_sampleNetwork_returnsSeven() {
        assertEquals(7, repository.getAllStops().size());
    }

    @Test
    void getAllRoutes_sampleNetwork_returnsTen() {
        assertEquals(10, repository.getAllRoutes().size());
    }

    @Test
    void getAllTrips_sampleNetwork_returnsTwenty() {
        assertEquals(20, repository.getAllTrips().size());
    }

    // ==========================================
    // 2. TEST STOP SEARCH
    // ==========================================

    @Test
    void findStopByName_lowercaseName_findsStop() {
        assertTrue(
            repository.findStopByName("kl sentral").isPresent()
        );
    }

    @Test
    void findStopByName_unknownName_returnsEmpty() {
        assertTrue(
            repository.findStopByName("unknown").isEmpty()
        );
    }

    // ==========================================
    // 3. TEST TRIPS FROM STATIONS
    // ==========================================

    @Test
    void getTripsFrom_klSentral_returnsFour() {

        Stop klSentral = repository
            .findStopByName("KL Sentral")
            .orElseThrow();

        assertEquals(
            4,
            repository.getTripsFrom(klSentral).size()
        );
    }

    @Test
    void getTripsFrom_unknownStop_returnsEmpty() {

        Stop unknown = new Stop(
            "S99", "Unknown Station",
            3.1000, 101.1000, true
        );

        assertTrue(
            repository.getTripsFrom(unknown).isEmpty()
        );
    }

    // ==========================================
    // 4. TEST TRIPS BY ROUTE
    // ==========================================

    @Test
    void getTripsByRoute_LRT_returnsFive() {

        Route lrt = repository.getAllRoutes().get(0);

        assertEquals(
            5,
            repository.getTripsByRoute(lrt).size()
        );
    }

    @Test
    void getTripsByRoute_MRT_returnsTwo() {

        Route mrt = repository.getAllRoutes().get(1);

        assertEquals(
            2,
            repository.getTripsByRoute(mrt).size()
        );
    }

    @Test
    void getTripsByRoute_reverseLRT_returnsFive() {

        Route reverseLRT = repository.getAllRoutes().get(2);

        assertEquals(
            5,
            repository.getTripsByRoute(reverseLRT).size()
        );
    }

    // ==========================================
    // 5. TEST TRANSFER JOURNEY
    // ==========================================

    @Test
    void getSampleNetwork_transferRoute_containsTransferJourney() {

        Stop klSentral = repository
            .findStopByName("KL Sentral")
            .orElseThrow();

        Stop pasarSeni = repository
            .findStopByName("Pasar Seni")
            .orElseThrow();

        Stop bukitBintang = repository
            .findStopByName("Bukit Bintang")
            .orElseThrow();

        assertEquals(
            1,
            repository.getTripsFrom(klSentral)
                .stream()
                .filter(trip ->
                    trip.getDestination().equals(pasarSeni))
                .count()
        );

        assertEquals(
            1,
            repository.getTripsFrom(pasarSeni)
                .stream()
                .filter(trip ->
                    trip.getDestination().equals(bukitBintang))
                .count()
        );
    }
}
