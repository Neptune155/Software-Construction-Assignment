import java.util.Comparator;
import java.util.List;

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
