package be.wacken.planner.application.festival.api;

import be.wacken.planner.domain.*;
import java.util.List;
import java.util.Optional;

/** Already-scoped festival facts for planning; no opinion or after-rating access. */
public interface FestivalPlanningData {
    List<Performance> performances();
    List<SavedRating> planningRatings();
    Optional<StageDistance> distance(Stage from, Stage to);
}
