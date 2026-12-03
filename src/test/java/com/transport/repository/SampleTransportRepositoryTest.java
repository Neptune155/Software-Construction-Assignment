
package com.transport.repository;

import com.transport.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleTransportRepositoryTest {

    private final SampleTransportRepository repository =
        new SampleTransportRepository();

    @Test
    void getAllStops_sampleNetwork_returnsSeven() {
        assertEquals(7, repository.getAllStops().size());
    }

    @Test
    void getAllRoutes_sampleNetwork_returnsTwo() {
        assertEquals(2, repository.getAllRoutes().size());
    }

    @Test
    void getAllTrips_sampleNetwork_returnsFive() {
        assertEquals(5, repository.getAllTrips().size());
    }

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

    @Test
    void getTripsFrom_klSentral_returnsThree() {

        Stop klSentral = repository
            .findStopByName("KL Sentral")
            .orElseThrow();

        assertEquals(
            3,
            repository.getTripsFrom(klSentral).size()
        );
    }

    @Test
    void getTripsByRoute_mrtRoute_returnsTwo() {

        Route mrt = repository.getAllRoutes().get(1);

        assertEquals(
            2,
            repository.getTripsByRoute(mrt).size()
        );
    }

    @Test
    void sampleNetwork_containsTransferJourney() {

        Stop klSentral = repository
            .findStopByName("KL Sentral")
            .orElseThrow();

        Stop pasarSeni = repository
            .findStopByName("Pasar Seni")
            .orElseThrow();

        Stop bukitBintang = repository
            .findStopByName("Bukit Bintang")
            .orElseThrow();

        assertEquals(1, repository.getTripsFrom(klSentral)
            .stream()
            .filter(trip -> trip.getDestination().equals(pasarSeni))
            .count());

        assertEquals(1, repository.getTripsFrom(pasarSeni)
            .stream()
            .filter(trip -> trip.getDestination().equals(bukitBintang))
            .count());
    }
}
