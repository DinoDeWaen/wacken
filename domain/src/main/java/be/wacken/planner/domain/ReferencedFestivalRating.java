package be.wacken.planner.domain;

import java.util.Objects;

/** A canonical reference kept separately from the assessment's display metadata. */
public record ReferencedFestivalRating(FestivalRatingReference reference, FestivalAfterRating state) {
    public ReferencedFestivalRating {
        Objects.requireNonNull(reference, "reference");
        Objects.requireNonNull(state, "state");
        if (!reference.userName().equals(state.userName()) || !reference.festivalId().equals(state.festivalId())) {
            throw new DomainValidationException("The assessment must belong to the referenced member and festival.");
        }
    }
}
