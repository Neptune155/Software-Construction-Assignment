package com.transport.disruption;

import com.transport.model.Route;
import java.util.List;

public interface DisruptionService {

    Disruption reportDisruption(
        Route route,
        String description,
        int delayMinutes
    );

    List<Disruption> getDisruptions();

    boolean resolveDisruption(String id);

    void subscribe(DisruptionObserver observer);

    void unsubscribe(DisruptionObserver observer);
}