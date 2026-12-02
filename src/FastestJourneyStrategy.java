import java.util.Comparator;
import java.util.List;

public class FastestJourneyStrategy implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {
        journeys.sort(
            Comparator.comparingInt(JourneyOption::getTotalDurationMinutes)
        );

        return journeys;
    }
}