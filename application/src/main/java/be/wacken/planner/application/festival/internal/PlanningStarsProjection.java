package be.wacken.planner.application.festival.internal;

import be.wacken.planner.application.festival.api.PlanningStars;
import be.wacken.planner.application.PersonRatingStars;
import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.SavedRating;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class PlanningStarsProjection implements PlanningStars {
    @Override public List<PersonRatingStars> forBand(List<SavedRating> scopedRatings, Band band) {
        return scopedRatings.stream()
                .filter(rating -> rating.band().name().equals(band.name()))
                .filter(rating -> rating.rating().value() > 0)
                .sorted(Comparator.comparing(SavedRating::userName, String.CASE_INSENSITIVE_ORDER))
                .map(rating -> new PersonRatingStars(rating.userName(), rating.rating().value()))
                .collect(Collectors.toList());
    }

}
