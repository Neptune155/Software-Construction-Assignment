
package com.transport.cli;

import com.transport.model.JourneyOption;
import com.transport.model.Stop;
import com.transport.model.Trip;

import com.transport.repository.SampleTransportRepository;
import com.transport.repository.TransportRepository;

import com.transport.service.JourneyPlanningService;

import com.transport.strategy.JourneyRankingStrategy;
import com.transport.strategy.FastestJourneyStrategy;
import com.transport.strategy.CheapestJourneyStrategy;
import com.transport.strategy.FewestTransfersStrategy;
import com.transport.strategy.StepFreeAccessStrategy;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line interface for the Smart Public Transport Journey Planner.
 * Allows users to search and rank public transport journeys.
 */
public final class JourneyPlannerCLI {

    private final Scanner scanner;
    private final TransportRepository repository;
    private final JourneyPlanningService planningService;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Initialises the repository and journey planning service.
     */
    public JourneyPlannerCLI() {

        scanner = new Scanner(System.in);

        repository = new SampleTransportRepository();

        planningService = new JourneyPlanningService(repository);
    }

    /**
     * Main method.
     */
    public static void main(String[] args) {

        JourneyPlannerCLI application = new JourneyPlannerCLI();

        application.start();
    }

    /**
     * Starts the journey planner application.
     */
    public void start() {

        printWelcome();

        boolean running = true;

        while (running) {

            printAvailableStations();

            Stop origin = getStation(
                    "Enter starting station (or 0 to exit): "
            );

            if (origin == null) {
                break;
            }

            Stop destination = getStation(
                    "Enter destination station (or 0 to exit): "
            );

            if (destination == null) {
                break;
            }

            // Check that origin and destination are different.
            if (origin.equals(destination)) {

                System.out.println(
                        "\nError: Origin and destination cannot be the same."
                );

                continue;
            }

            // Ask user to select journey preference.
            JourneyRankingStrategy strategy = selectStrategy();

            if (strategy == null) {
                continue;
            }

            // Search and rank available journeys.
            List<JourneyOption> journeys =
                    planningService.planJourney(
                            origin,
                            destination,
                            strategy
                    );

            // Display journey results.
            displayResults(origin, destination, journeys);

            // Ask whether the user wants another search.
            running = askToContinue();
        }

        System.out.println(
                "\nThank you for using Smart Public Transport Journey Planner!"
        );

        scanner.close();
    }

    /**
     * Displays the application welcome message.
     */
    private void printWelcome() {

        System.out.println("\n==============================================");
        System.out.println("   SMART PUBLIC TRANSPORT JOURNEY PLANNER");
        System.out.println("==============================================");

        System.out.println("Find the best journey based on your preference.");

        System.out.println("\nNote: This application uses sample transport data.");
        System.out.println("Schedules and fares are not live operator data.");
    }

    /**
     * Displays all available transport stations.
     */
    private void printAvailableStations() {

        System.out.println("\n============== AVAILABLE STATIONS ==============");

        for (Stop stop : repository.getAllStops()) {

            System.out.println(
                    stop.getStopId() + " - " + stop.getName()
            );
        }

        System.out.println("================================================");
    }

    /**
     * Gets a valid station from the user.
     * Accepts both station IDs and station names.
     *
     * @param message input prompt
     * @return selected Stop or null when user exits
     */
    private Stop getStation(String message) {

        while (true) {

            System.out.print("\n" + message);

            String stationInput = scanner.nextLine().trim();

            if (stationInput.equals("0")) {
                return null;
            }

            Stop selectedStation = findStation(stationInput);

            if (selectedStation != null) {

                return selectedStation;
            }

            System.out.println(
                    "Invalid station. Please enter a valid station ID or station name."
            );
        }
    }

    /**
     * Searches for a station using its ID or name.
     * The search is case-insensitive.
     *
     * @param stationInput station ID or station name
     * @return matching Stop or null if not found
     */
    private Stop findStation(String stationInput) {

        if (stationInput == null || stationInput.isBlank()) {
            return null;
        }

        for (Stop stop : repository.getAllStops()) {

            if (stop.getStopId().equalsIgnoreCase(stationInput)
                    || stop.getName().equalsIgnoreCase(stationInput)) {

                return stop;
            }
        }

        return null;
    }

    /**
     * Displays journey ranking options and returns
     * the selected ranking strategy.
     *
     * @return selected JourneyRankingStrategy
     */
    private JourneyRankingStrategy selectStrategy() {

        System.out.println("\n========== JOURNEY PREFERENCES ==========");

        System.out.println("1. Fastest Journey");
        System.out.println("2. Cheapest Journey");
        System.out.println("3. Fewest Transfers");
        System.out.println("4. Step-Free Access");
        System.out.println("0. Back to Station Selection");

        System.out.println("=========================================");

        while (true) {

            System.out.print("\nSelect your preference: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    return new FastestJourneyStrategy();

                case "2":
                    return new CheapestJourneyStrategy();

                case "3":
                    return new FewestTransfersStrategy();

                case "4":
                    return new StepFreeAccessStrategy();

                case "0":
                    return null;

                default:
                    System.out.println(
                            "Invalid choice. Please select between 0 and 4."
                    );
            }
        }
    }

    /**
     * Displays all available journey results.
     *
     * @param origin starting station
     * @param destination destination station
     * @param journeys ranked journey options
     */
    private void displayResults(
            Stop origin,
            Stop destination,
            List<JourneyOption> journeys) {

        System.out.println("\n==============================================");
        System.out.println("                JOURNEY RESULTS");
        System.out.println("==============================================");

        System.out.println("From: " + origin.getName());
        System.out.println("To: " + destination.getName());

        if (journeys.isEmpty()) {

            System.out.println("\nNo available journey was found.");

            System.out.println(
                    "Please try another station or journey preference."
            );

            return;
        }

        System.out.println(
                "\nNumber of available journeys: " + journeys.size()
        );

        int journeyNumber = 1;

        for (JourneyOption journey : journeys) {

            System.out.println("\n----------------------------------------------");

            System.out.println(
                    "JOURNEY OPTION " + journeyNumber
            );

            System.out.println("----------------------------------------------");

            List<Trip> trips = journey.getTrips();

            // Display each trip or journey leg.
            for (int i = 0; i < trips.size(); i++) {

                Trip trip = trips.get(i);

                System.out.println(
                        "\nLeg " + (i + 1)
                );

                System.out.println(
                        "From: " + trip.getOrigin().getName()
                );

                System.out.println(
                        "To: " + trip.getDestination().getName()
                );

                System.out.println(
                        "Transport: " + trip.getRoute().getMode()
                );

                System.out.println(
                        "Route: " + trip.getRoute().getName()
                );

                System.out.println(
                        "Departure: " +
                        trip.getDeparture().format(TIME_FORMAT)
                );

                System.out.println(
                        "Expected Arrival: " +
                        trip.getEffectiveArrival().format(TIME_FORMAT)
                );

                System.out.printf(
                        "Fare: RM%.2f%n",
                        trip.getFare()
                );

                System.out.println(
                        "Status: " + trip.getStatus()
                );

                if (trip.getDelayMinutes() > 0) {

                    System.out.println(
                            "Recorded Delay: " +
                            trip.getDelayMinutes() + " minutes"
                    );
                }
            }

            // Display overall journey information.
            System.out.println("\n----------- JOURNEY SUMMARY -----------");

            System.out.printf(
                    "Total Fare: RM%.2f%n",
                    journey.getTotalFare()
            );

            System.out.println(
                    "Total In-Vehicle Duration: " +
                    journey.getTotalDurationMinutes() + " minutes"
            );

            System.out.println(
                    "Number of Transfers: " +
                    journey.getTransferCount()
            );

            System.out.println(
                    "Step-Free Accessible: " +
                    (journey.isStepFreeAccessible() ? "Yes" : "No")
            );

            System.out.println("---------------------------------------");

            journeyNumber++;
        }

        System.out.println("\n==============================================");
    }

    /**
     * Asks the user whether to perform another journey search.
     *
     * @return true if the user wants to continue
     */
    private boolean askToContinue() {

        while (true) {

            System.out.print(
                    "\nWould you like to plan another journey? (Y/N): "
            );

            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {

                return true;
            }

            if (answer.equalsIgnoreCase("N")) {

                return false;
            }

            System.out.println(
                    "Invalid input. Please enter Y or N."
            );
        }
    }
}
