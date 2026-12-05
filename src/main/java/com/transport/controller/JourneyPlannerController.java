package com.transport.controller;

import com.transport.api.ApiException;
import com.transport.api.GeoLocation;
import com.transport.api.GeocodingService;
import com.transport.api.NominatimGeocodingService;
import com.transport.disruption.DisruptionService;
import com.transport.disruption.InMemoryDisruptionService;
import com.transport.model.JourneyOption;
import com.transport.model.Stop;
import com.transport.repository.TransportRepository;
import com.transport.service.JourneyPlanningService;
import com.transport.service.StopLocator;
import com.transport.strategy.CheapestJourneyStrategy;
import com.transport.strategy.FastestJourneyStrategy;
import com.transport.strategy.FewestTransfersStrategy;
import com.transport.strategy.JourneyRankingStrategy;
import com.transport.strategy.StepFreeAccessStrategy;
import com.transport.view.JourneyPlannerView;

import javax.swing.SwingWorker;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public final class JourneyPlannerController
        implements JourneyPlannerView.Listener {

    private static final double MAX_AUTO_SELECT_DISTANCE_KM = 15.0;

    private final JourneyPlanningService journeyPlanningService;
    private final DisruptionService disruptionService;
    private final GeocodingService geocodingService;
    private final List<Stop> availableStops;
    private final JourneyPlannerView view;

    public JourneyPlannerController(TransportRepository repository) {
        this(repository, new NominatimGeocodingService());
    }

    /**
     * Allows the geocoding service to be substituted in tests or deployments.
     */
    public JourneyPlannerController(
            TransportRepository repository,
            GeocodingService geocodingService) {

        Objects.requireNonNull(repository, "repository");
        this.geocodingService =
            Objects.requireNonNull(geocodingService, "geocodingService");
        this.availableStops = List.copyOf(repository.getAllStops());

        // Keep the existing journey planning service and BFS behaviour.
        this.journeyPlanningService =
            new JourneyPlanningService(repository);

        // Keep disruption management separate from journey calculations.
        this.disruptionService = new InMemoryDisruptionService(
            Path.of("data", "disruptions.csv")
        );

        // Create the existing GUI with the same sample stops and routes.
        this.view = new JourneyPlannerView(
            availableStops,
            repository.getAllRoutes(),
            disruptionService,
            this
        );
    }

    public void show() {
        view.setVisible(true);
    }

    @Override
    public void onSearchRequested(
            Stop origin,
            Stop destination,
            String preference) {

        try {
            JourneyRankingStrategy strategy =
                getRankingStrategy(preference);

            List<JourneyOption> journeys =
                journeyPlanningService.planJourney(
                    origin,
                    destination,
                    strategy
                );

            view.showResults(
                origin,
                destination,
                journeys,
                preference
            );

        } catch (IllegalArgumentException exception) {
            view.showError(exception.getMessage());
        }
    }

    /**
     * Resolves a user-entered address in the background so the Swing event
     * dispatch thread remains responsive during the network request.
     */
    @Override
    public void onNearestStationRequested(String locationQuery) {
        if (locationQuery == null || locationQuery.isBlank()) {
            view.showLocationLookupMessage(
                "Enter an address or landmark first."
            );
            return;
        }

        view.setLocationLookupInProgress(true);

        new SwingWorker<LocationLookupResult, Void>() {

            @Override
            protected LocationLookupResult doInBackground()
                    throws Exception {

                Optional<GeoLocation> location =
                    geocodingService.geocode(locationQuery);

                if (location.isEmpty()) {
                    return null;
                }

                Optional<StopLocator.StopMatch> nearest =
                    StopLocator.findNearest(location.get(), availableStops);

                return nearest
                    .map(match -> new LocationLookupResult(
                        location.get(),
                        match
                    ))
                    .orElse(null);
            }

            @Override
            protected void done() {
                view.setLocationLookupInProgress(false);

                try {
                    LocationLookupResult result = get();

                    if (result == null) {
                        view.showLocationLookupMessage(
                            "No matching address or sample station was found. "
                                + "Try a nearby landmark or choose a station manually."
                        );
                        return;
                    }

                    StopLocator.StopMatch match = result.match();

                    if (match.distanceKm() > MAX_AUTO_SELECT_DISTANCE_KM) {
                        view.showLocationLookupMessage(
                            String.format(
                                Locale.US,
                                "The closest station in this demo network is %s "
                                    + "(%.1f km away). The sample network covers "
                                    + "central Kuala Lumpur, so please choose a "
                                    + "station manually for this location.",
                                match.stop().getName(),
                                match.distanceKm()
                            )
                        );
                        return;
                    }

                    view.setOriginStation(
                        match.stop(),
                        match.distanceKm(),
                        result.location().cached()
                    );

                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    view.showLocationLookupMessage(
                        "Location lookup was interrupted. Please try again."
                    );

                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();

                    String message = cause instanceof ApiException apiException
                        ? apiException.getMessage()
                        : "Location lookup failed. Please check your connection "
                            + "or select a station manually.";

                    view.showLocationLookupMessage(message);
                }
            }
        }.execute();
    }

    private JourneyRankingStrategy getRankingStrategy(String preference) {
        if (preference == null) {
            throw new IllegalArgumentException("Please select a journey preference.");
        }

        return switch (preference) {
            case "Fastest Journey" ->
                new FastestJourneyStrategy();
            case "Cheapest Journey" ->
                new CheapestJourneyStrategy();
            case "Fewest Transfers" ->
                new FewestTransfersStrategy();
            case "Step-Free Access" ->
                new StepFreeAccessStrategy();
            default ->
                throw new IllegalArgumentException(
                    "Invalid journey preference."
                );
        };
    }

    private record LocationLookupResult(
        GeoLocation location,
        StopLocator.StopMatch match) {
    }
}
