package be.wacken.planner.application.festival.api;

import be.wacken.planner.application.AddFestivalResult;
import be.wacken.planner.application.FestivalStartState;
import be.wacken.planner.domain.*;
import java.util.List;

/** Separate published business actions; atomic persistence remains behind their owner. */
public interface FestivalLifecycleOperations {
    interface Creation {
        AddFestivalResult addFestival(String group, String member, String id, String name, List<Band> bands);
        AddFestivalResult addReviewedFestival(String group, String member, String id, String name,
                                              List<ReviewedFestivalBand> bands);
    }
    @FunctionalInterface interface Start { FestivalStartState show(); }
    @FunctionalInterface interface Archive { FestivalStartState archiveActiveFestival(); }
    interface Corrections {
        ArchivedRatingReview review(String member, String festival, Band band, ArchivedRatingKind kind);
        RatingCorrection correct(String member, String operation, ArchivedRatingReview expected, int value);
    }
}
