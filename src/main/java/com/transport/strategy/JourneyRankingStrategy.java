package com.transport.strategy;

import com.transport.model.JourneyOption;
import java.util.List;

/**
 * Defines the ranking strategy for journey options.
 */
public interface JourneyRankingStrategy {

    List<JourneyOption> rank(List<JourneyOption> journeys);

}
