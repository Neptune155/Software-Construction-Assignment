import java.util.Comparator;
import java.util.List;

public class CheapestJourneyStrategy implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {

        journeys.sort(
            Comparator.comparingDouble(JourneyOption::getTotalFare)
                .thenComparingInt(JourneyOption::getTotalDurationMinutes)
        );

        return journeys;
    }
}
