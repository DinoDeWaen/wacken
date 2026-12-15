package be.wacken.planner.application.festival.internal;

import be.wacken.planner.application.festival.api.FestivalPlanningData;
import be.wacken.planner.domain.*;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Adapts the existing festival-bound repositories without changing read cadence. */
public final class RepositoryPlanningData implements FestivalPlanningData {
    private final PerformanceRepository performances;
    private final RatingRepository ratings;
    private final Optional<StageDistanceRepository> distances;

    public RepositoryPlanningData(PerformanceRepository performances, RatingRepository ratings,
                                  StageDistanceRepository distances) {
        this.performances = Objects.requireNonNull(performances, "performances must not be null");
        this.ratings = Objects.requireNonNull(ratings, "ratings must not be null");
        this.distances = Optional.ofNullable(distances);
    }
    @Override public List<Performance> performances() { return performances.findAll(); }
    @Override public List<SavedRating> planningRatings() { return ratings.findAll(); }
    @Override public Optional<StageDistance> distance(Stage from, Stage to) {
        return distances.flatMap(repository -> repository.findBetween(from, to));
    }
}
