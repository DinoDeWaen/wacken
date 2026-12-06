package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.*;
import java.util.*;

/** Own overall opinions without any selected-festival requirement. */
public interface OpinionEditing {
    State view(String member,CanonicalBand band);
    PendingOpinionOperation set(String member,CanonicalBand band,int value);
    record State(Optional<PersonalBandRating> accepted,Optional<PendingOpinionOperation> pending,
                 Optional<PendingOpinionOperation> conflict) {
        public State { Objects.requireNonNull(accepted);Objects.requireNonNull(pending);Objects.requireNonNull(conflict); }
    }
}
