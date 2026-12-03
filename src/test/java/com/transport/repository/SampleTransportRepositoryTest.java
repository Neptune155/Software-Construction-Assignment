package com.transport.repository;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SampleTransportRepositoryTest {
    private final SampleTransportRepository repository = new SampleTransportRepository();
    @Test void getAllStops_sampleNetwork_returnsSeven() { assertEquals(7,repository.getAllStops().size()); }
    @Test void getAllRoutes_sampleNetwork_returnsTwo() { assertEquals(2,repository.getAllRoutes().size()); }
    @Test void getAllTrips_sampleNetwork_returnsThree() { assertEquals(3,repository.getAllTrips().size()); }
    @Test void findStopByName_lowercaseName_findsStop() { assertTrue(repository.findStopByName("kl sentral").isPresent()); }
    @Test void findStopByName_unknownName_returnsEmpty() { assertTrue(repository.findStopByName("unknown").isEmpty()); }
    @Test void getTripsFrom_klSentral_returnsTwo() { assertEquals(2,repository.getTripsFrom(repository.findStopByName("KL Sentral").orElseThrow()).size()); }
    @Test void getTripsByRoute_mrtRoute_returnsOne() { assertEquals(1,repository.getTripsByRoute(repository.getAllRoutes().get(1)).size()); }
}
