package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.*;
import java.util.Objects;

/** Accepted own opinion paired with its existing server canonical band ID. */
public record BandOpinionSnapshot(String bandId,PersonalBandRating opinion) {
    public BandOpinionSnapshot {
        if(bandId==null||bandId.isBlank())throw new DomainValidationException("A canonical opinion reference is required.");
        Objects.requireNonNull(opinion);
    }
}
