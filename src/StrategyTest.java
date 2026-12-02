import java.util.ArrayList;
import java.util.List;

public class StrategyTest {

    public static void main(String[] args) {
        List<JourneyOption> journeys = new ArrayList<>();

        journeys.add(new JourneyOption(45, 3.50, 2, false));
        journeys.add(new JourneyOption(20, 5.00, 0, true));
        journeys.add(new JourneyOption(35, 2.00, 1, true));
        journeys.add(new JourneyOption(25, 2.00, 1, false));

        testStrategy("Fastest", new FastestJourneyStrategy(), journeys);
        testStrategy("Cheapest", new CheapestJourneyStrategy(), journeys);
        testStrategy("Fewest transfers", new FewestTransfersStrategy(), journeys);
        testStrategy("Step-free", new StepFreeAccessStrategy(), journeys);
        List<JourneyOption> emptyJourneys = new ArrayList<>();

        testStrategy("Fastest - empty", new FastestJourneyStrategy(), emptyJourneys);
        testStrategy("Cheapest - empty", new CheapestJourneyStrategy(), emptyJourneys);
        testStrategy("Fewest transfers - empty", new FewestTransfersStrategy(), emptyJourneys);
        testStrategy("Step-free - empty", new StepFreeAccessStrategy(), emptyJourneys);
    }

    private static void testStrategy(
            String name,
            JourneyRankingStrategy strategy,
            List<JourneyOption> originalJourneys) {

        // Give each strategy its own copy of the list to sort.
        List<JourneyOption> copy = new ArrayList<>(originalJourneys);
        List<JourneyOption> ranked = strategy.rank(copy);

        System.out.println("\n" + name + ":");

        for (JourneyOption journey : ranked) {
            System.out.println(
                journey.getTotalDurationMinutes() + " min, RM"
                + journey.getTotalFare() + ", "
                + journey.getTransferCount() + " transfers, step-free: "
                + journey.isStepFreeAccessible()
            );
        }
    }
}