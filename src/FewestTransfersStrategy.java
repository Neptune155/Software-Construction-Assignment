import java.util.Comparator;
import java.util.List;

public class FewestTransfersStrategy implements JourneyRankingStrategy {

    @Override
    public List<JourneyOption> rank(List<JourneyOption> journeys) {
        journeys.sort(
            Comparator.comparingInt(JourneyOption::getTransferCount)
                .thenComparingInt(JourneyOption::getTotalDurationMinutes)
        );

        return journeys;
    }
}
