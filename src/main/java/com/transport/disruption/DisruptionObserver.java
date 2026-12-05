package com.transport.disruption;

@FunctionalInterface
public interface DisruptionObserver {

    void onDisruptionChanged(Disruption disruption);
}