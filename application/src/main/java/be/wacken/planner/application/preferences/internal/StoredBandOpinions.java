package be.wacken.planner.application.preferences.internal;

import be.wacken.planner.application.preferences.api.BandOpinions;
import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.PersonalBandRating;
import be.wacken.planner.domain.PersonalBandRatingRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Storage access stays inside the opinion owner. */
public final class StoredBandOpinions implements BandOpinions {
    private final PersonalBandRatingRepository opinions;

    public StoredBandOpinions(PersonalBandRatingRepository opinions) {
        this.opinions = Objects.requireNonNull(opinions);
    }

    @Override public Optional<PersonalBandRating> findByUserAndBand(String member, Band band) {
        return opinions.findByUserAndBand(member, band);
    }

    @Override public List<PersonalBandRating> findByUser(String member) {
        return opinions.findByUser(member);
    }
}
