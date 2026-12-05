package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.PersonalBandRating;
import java.util.List;
import java.util.Optional;

/** Accepted member opinions. Festival edits and proposals are not accepted opinions. */
public interface BandOpinions {
    Optional<PersonalBandRating> findByUserAndBand(String member, Band band);
    List<PersonalBandRating> findByUser(String member);
}
