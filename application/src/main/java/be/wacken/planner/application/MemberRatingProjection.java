package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.festival.api.PlanningStars;
import be.wacken.planner.domain.*;
import java.util.List;
import java.util.stream.Collectors;

/** Compatibility projection; the single implementation belongs to Festival Experience. */
final class MemberRatingProjection {
    private static final PlanningStars PROJECTION = ContextServices.memberStars();
    private MemberRatingProjection() {}
    static List<PersonRatingStars> forBand(List<SavedRating> ratings, Band band) {
        return PROJECTION.forBand(ratings, band);
    }
    static List<PersonRatingStars> forFestivalBand(List<SavedFestivalPlanningRating> ratings, Band band) {
        return PROJECTION.forBand(ratings.stream()
                .map(r -> new SavedRating(r.userName(), r.band(), r.rating()))
                .collect(Collectors.toList()), band);
    }
}
