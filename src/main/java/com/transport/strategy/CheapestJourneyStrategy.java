package com.transport.strategy;

import com.transport.model.JourneyOption;
import java.util.Comparator;
import java.util.List;

/**
 * Ranks journeys according to the lowest total fare.
 */
public class CheapestJourneyStrategy implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {

        journeys.sort(
            Comparator.comparingDouble(JourneyOption::getTotalFare)
                .thenComparingInt(JourneyOption::getTotalDurationMinutes)
        );

        return journeys;
    }
}
