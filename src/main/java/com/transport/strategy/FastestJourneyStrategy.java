package com.transport.strategy;

import com.transport.model.JourneyOption;
import java.util.Comparator;
import java.util.List;

/**
 * Ranks journeys according to the shortest travel duration.
 */
public class FastestJourneyStrategy implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {

        journeys.sort(
            Comparator.comparingInt(
                JourneyOption::getTotalDurationMinutes
            )
        );

        return journeys;
    }
}
