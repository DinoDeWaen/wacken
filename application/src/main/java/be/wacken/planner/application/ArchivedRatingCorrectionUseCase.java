package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.festival.api.FestivalLifecycleOperations;
import be.wacken.planner.domain.*;
import java.util.List;

/** Source-compatible delegate to Festival Experience. */
public final class ArchivedRatingCorrectionUseCase {
    private final FestivalLifecycleOperations.Corrections operation;
    public ArchivedRatingCorrectionUseCase(FestivalRepository festivals,FestivalLineupRepository lineup,
                                          ArchivedRatingCorrectionGateway gateway) {
        operation = ContextServices.corrections(festivals,lineup,gateway);
    }
    public ArchivedRatingReview review(String member,String festival,Band band,ArchivedRatingKind kind) {
        return operation.review(member,festival,band,kind);
    }
    public RatingCorrection correct(String member,String operationId,ArchivedRatingReview expected,int value) {
        return operation.correct(member,operationId,expected,value);
    }
}
