package be.wacken.planner.application.festival.api;

import be.wacken.planner.application.PersonRatingStars;
import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.SavedRating;
import java.util.List;

/** Read-only projection of an already scoped planning snapshot. */
@FunctionalInterface
public interface PlanningStars {
    List<PersonRatingStars> forBand(List<SavedRating> ratings, Band band);
}
