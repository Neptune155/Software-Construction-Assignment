
package com.transport.service;

import com.transport.model.*;
import com.transport.repository.TransportRepository;
import com.transport.strategy.JourneyRankingStrategy;

import java.time.LocalTime;
import java.util.*;

 /**
  * Handles journey searching and ranking.
  * Uses Breadth-First Search (BFS) to find possible journeys.
  */
public final class JourneyPlanningService {

    private final TransportRepository repository;

    public JourneyPlanningService(TransportRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    /**
     * Finds possible journeys between two stops
     * and ranks them using the selected strategy.
     */
    public List<JourneyOption> planJourney(
            Stop origin,
            Stop destination,
            JourneyRankingStrategy rankingStrategy) {

        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(rankingStrategy, "rankingStrategy");

        if (origin.equals(destination)) {
            throw new IllegalArgumentException(
                "Origin and destination must be different."
            );
        }

        if (!repository.getAllStops().contains(origin)
                || !repository.getAllStops().contains(destination)) {
            throw new IllegalArgumentException(
                "Origin or destination is not in the repository."
            );
        }

        Queue<SearchState> queue = new ArrayDeque<>();

        queue.add(new SearchState(
            origin,
            List.of(),
            Set.of(origin),
            null
        ));

        List<JourneyOption> journeys = new ArrayList<>();

        // BFS journey searching
        while (!queue.isEmpty()) {

            SearchState current = queue.poll();

            for (Trip trip : repository.getTripsFrom(current.currentStop())) {

                // Ignore cancelled trips
                if (trip.getStatus() == TripStatus.CANCELLED) {
                    continue;
                }

                // Check connection timing
                LocalTime previousArrival = current.arrivalTime();

                if (previousArrival != null
                        && trip.getDeparture().isBefore(previousArrival)) {
                    continue;
                }

                Stop nextStop = trip.getDestination();

                // Prevent circular journeys
                if (current.visitedStops().contains(nextStop)) {
                    continue;
                }

                List<Trip> newTrips =
                    new ArrayList<>(current.trips());

                newTrips.add(trip);

                // Destination reached
                if (nextStop.equals(destination)) {

                    journeys.add(new JourneyOption(newTrips));
                    continue;
                }

                // Record visited stops
                Set<Stop> visited =
                    new HashSet<>(current.visitedStops());

                visited.add(nextStop);

                // Add next journey state to BFS queue
                queue.add(new SearchState(
                    nextStop,
                    List.copyOf(newTrips),
                    Set.copyOf(visited),
                    trip.getEffectiveArrival()
                ));
            }
        }

        // Rank journeys using the selected strategy
        return List.copyOf(
            rankingStrategy.rank(new ArrayList<>(journeys))
        );
    }

    /**
     * Stores the current BFS search information.
     */
    private record SearchState(
        Stop currentStop,
        List<Trip> trips,
        Set<Stop> visitedStops,
        LocalTime arrivalTime
    ) {}
}
