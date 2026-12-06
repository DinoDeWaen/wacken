package be.wacken.planner.application.assembly;

import be.wacken.planner.application.*;
import be.wacken.planner.application.festival.api.FestivalLifecycleOperations;
import be.wacken.planner.domain.FestivalRepository;
import be.wacken.planner.domain.PerformanceRepository;
import be.wacken.planner.domain.RatingRepository;
import be.wacken.planner.domain.StageDistanceRepository;
import be.wacken.planner.application.planning.api.GroupPlanning;
import be.wacken.planner.application.festival.api.PlanningStars;
import be.wacken.planner.application.festival.internal.PlanningStarsProjection;
import be.wacken.planner.application.festival.internal.RepositoryPlanningData;
import be.wacken.planner.application.planning.internal.SharedScheduleGenerator;
import be.wacken.planner.domain.FestivalLineupRepository;
import be.wacken.planner.application.catalog.api.BandCatalog;
import be.wacken.planner.application.catalog.internal.CatalogOperations;
import be.wacken.planner.domain.BandRepository;
import be.wacken.planner.domain.PersonalBandRatingRepository;
import be.wacken.planner.application.preferences.api.BandOpinions;
import be.wacken.planner.application.preferences.internal.StoredBandOpinions;

/** The application composition seam. Callers provide ports and facts, never rule policies. */
public final class ContextServices {
    private ContextServices() {}

    public static be.wacken.planner.application.planning.api.ManualScheduleChoices manualChoices(
            String festivalId, java.util.Map<String,String> locks) {
        return new be.wacken.planner.application.planning.internal.ManualScheduleChoiceState(festivalId, locks);
    }

    public static be.wacken.planner.application.preferences.api.OpinionEditing opinionEditing(
            be.wacken.planner.application.preferences.api.OpinionEditingStore store,java.time.Clock clock) {
        return new be.wacken.planner.application.preferences.internal.StoredOpinionEditing(store,clock);
    }

    public static be.wacken.planner.application.preferences.api.OpinionReview opinionReview(
            be.wacken.planner.application.preferences.api.OpinionReviewStore store,java.time.Clock clock) {
        return new be.wacken.planner.application.preferences.internal.StoredOpinionReview(store,clock);
    }

    public static BandCatalog.Snapshots catalogSnapshots(FestivalBandCatalog source) {
        return java.util.Objects.requireNonNull(source)::load;
    }

    public static PlanningStars memberStars() { return new PlanningStarsProjection(); }

    public static GroupPlanning planning(PerformanceRepository performances, RatingRepository ratings,
                                         StageDistanceRepository distances) {
        return new SharedScheduleGenerator(new RepositoryPlanningData(performances, ratings, distances), memberStars());
    }

    public static FestivalLifecycleOperations.Creation creation(FestivalCreationGateway gateway) {
        return new be.wacken.planner.application.festival.internal.AddFestivalUseCase(gateway);
    }

    public static FestivalLifecycleOperations.Start start(FestivalRepository festivals) {
        return new be.wacken.planner.application.festival.internal.ShowFestivalStartUseCase(festivals);
    }

    public static FestivalLifecycleOperations.Archive archive(FestivalRepository festivals, FestivalArchiveGateway gateway) {
        return new be.wacken.planner.application.festival.internal.ArchiveActiveFestivalUseCase(festivals, gateway);
    }

    public static FestivalLifecycleOperations.Corrections corrections(FestivalRepository festivals,
            FestivalLineupRepository lineup, ArchivedRatingCorrectionGateway gateway) {
        return new be.wacken.planner.application.festival.internal.ArchivedRatingCorrectionUseCase(festivals, lineup, gateway);
    }

    public static BandOpinions opinions(PersonalBandRatingRepository opinions) {
        return new StoredBandOpinions(opinions);
    }

    public static BandCatalog catalog(BandRepository bands) {
        return new CatalogOperations(bands);
    }
}
