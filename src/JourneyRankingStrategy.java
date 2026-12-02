import java.util.List;

public interface JourneyRankingStrategy {

    List<JourneyOption> rank(
        List<JourneyOption> journeys
    );

}
