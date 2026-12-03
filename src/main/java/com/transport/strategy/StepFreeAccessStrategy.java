package com.transport.strategy;

import com.transport.model.JourneyOption;
import java.util.Comparator;
import java.util.List;

/**
 * Ranks journeys by prioritising step-free accessible options.
 */
public class StepFreeAccessStrategy implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {

        journeys.sort(
            Comparator.comparing(JourneyOption::isStepFreeAccessible)
                .reversed()
                .thenComparingInt(JourneyOption::getTotalDurationMinutes)
        );

        return journeys;
    }
}
