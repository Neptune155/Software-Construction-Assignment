
package com.transport.strategy;

import com.transport.model.JourneyOption;
import java.util.Comparator;
import java.util.List;

/**
 * Ranks journeys according to the fewest number
 * of transfers.
 *
 * If two journeys have the same number of transfers,
 * the faster journey is ranked first.
 */
public class FewestTransfersStrategy
        implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {

        journeys.sort(
            Comparator
                .comparingInt(JourneyOption::getTransferCount)
                .thenComparingInt(
                    JourneyOption::getTotalDurationMinutes
                )
        );

        return journeys;
    }
}
