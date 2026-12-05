
package com.transport.strategy;

import com.transport.model.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JourneyRankingStrategyTest {

    // TEST 1: Fastest Journey
    @Test
    void rankJourneys_fastestStrategy_placesShortestJourneyFirst() {

        JourneyOption slow = createJourney("F1", 1, 45, 3.50, false);
        JourneyOption fast = createJourney("F2", 1, 20, 5.00, true);
        JourneyOption medium = createJourney("F3", 1, 35, 2.00, true);

        List<JourneyOption> journeys = new ArrayList<>(
            List.of(slow, fast, medium)
        );

        new FastestJourneyStrategy().rank(journeys);

        assertEquals(
            List.of(fast, medium, slow),
            journeys
        );
    }

    // TEST 2: Cheapest Journey
    @Test
    void rankJourneys_cheapestStrategy_placesLowestFareFirst() {

        JourneyOption expensive = createJourney("C1", 1, 20, 5.00, true);
        JourneyOption cheapLong = createJourney("C2", 1, 35, 2.00, true);
        JourneyOption cheapShort = createJourney("C3", 1, 25, 2.00, false);

        List<JourneyOption> journeys = new ArrayList<>(
            List.of(expensive, cheapLong, cheapShort)
        );

        new CheapestJourneyStrategy().rank(journeys);

        assertEquals(
            List.of(cheapShort, cheapLong, expensive),
            journeys
        );
    }

    // TEST 3: Fewest Transfers
    @Test
    void rankJourneys_fewestTransfersStrategy_placesFewestTransfersFirst() {

        JourneyOption zeroTransfer =
            createJourney("T1", 1, 45, 3.00, true);

        JourneyOption oneTransferSlow =
            createJourney("T2", 2, 35, 4.00, true);

        JourneyOption oneTransferFast =
            createJourney("T3", 2, 25, 6.00, false);

        JourneyOption twoTransfers =
            createJourney("T4", 3, 20, 6.00, true);

        List<JourneyOption> journeys = new ArrayList<>(
            List.of(twoTransfers, oneTransferSlow,
                    zeroTransfer, oneTransferFast)
        );

        new FewestTransfersStrategy().rank(journeys);

        assertEquals(
            List.of(zeroTransfer, oneTransferFast,
                    oneTransferSlow, twoTransfers),
            journeys
        );
    }

    // TEST 4: Step-Free Accessibility
    @Test
    void rankJourneys_stepFreeStrategy_prioritisesAccessibleJourneys() {

        JourneyOption inaccessibleFast =
            createJourney("S1", 1, 20, 2.00, false);

        JourneyOption accessibleSlow =
            createJourney("S2", 1, 35, 3.00, true);

        JourneyOption accessibleFast =
            createJourney("S3", 1, 25, 4.00, true);

        JourneyOption inaccessibleSlow =
            createJourney("S4", 1, 40, 5.00, false);

        List<JourneyOption> journeys = new ArrayList<>(
            List.of(inaccessibleFast, accessibleSlow,
                    accessibleFast, inaccessibleSlow)
        );

        new StepFreeAccessStrategy().rank(journeys);

        assertEquals(
            List.of(accessibleFast, accessibleSlow,
                    inaccessibleFast, inaccessibleSlow),
            journeys
        );
    }

    // TEST 5: Empty Journey List
    @Test
    void rankJourneys_emptyJourneyList_returnsEmptyList() {

        List<JourneyRankingStrategy> strategies = List.of(
            new FastestJourneyStrategy(),
            new CheapestJourneyStrategy(),
            new FewestTransfersStrategy(),
            new StepFreeAccessStrategy()
        );

        for (JourneyRankingStrategy strategy : strategies) {

            List<JourneyOption> emptyJourneys = new ArrayList<>();

            assertTrue(strategy.rank(emptyJourneys).isEmpty());
        }
    }

    // Helper method to create sample journeys
    private JourneyOption createJourney(
            String id,
            int tripCount,
            int totalDuration,
            double totalFare,
            boolean stepFree) {

        if (tripCount < 1 || totalDuration < tripCount) {
            throw new IllegalArgumentException("Invalid test journey");
        }

        List<Stop> stops = new ArrayList<>();

        for (int i = 0; i <= tripCount; i++) {

            stops.add(new Stop(
                id + "-S" + i,
                "Test Stop " + i,
                3.0 + (i * 0.01),
                101.0 + (i * 0.01),
                stepFree
            ));
        }

        List<Trip> trips = new ArrayList<>();

        int baseDuration = totalDuration / tripCount;
        int remainder = totalDuration % tripCount;

        double farePerTrip = totalFare / tripCount;

        for (int i = 0; i < tripCount; i++) {

            int duration = baseDuration + (i < remainder ? 1 : 0);

            LocalTime departure = LocalTime.of(8, 0)
                .plusMinutes(i * 60L);

            LocalTime arrival = departure.plusMinutes(duration);

            // Create a separate route for each trip.
            // Changing routes represents a transfer.
            Route route = new Route(
                id + "-R" + i,
                "Test Route " + id + "-" + i,
                TransportMode.BUS,
                List.of(stops.get(i), stops.get(i + 1))
            );

            Trip trip = new Trip(
                id + "-T" + i,
                route,
                stops.get(i),
                stops.get(i + 1),
                departure,
                arrival,
                farePerTrip,
                stepFree,
                TripStatus.ON_TIME,
                0
            );

            trips.add(trip);
        }

        return new JourneyOption(trips);
    }
}
