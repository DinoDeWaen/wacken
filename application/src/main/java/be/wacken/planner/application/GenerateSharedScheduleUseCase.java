package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.planning.api.GroupPlanning;
import be.wacken.planner.domain.*;

/** Source-compatible delegate to Group Planning. */
public final class GenerateSharedScheduleUseCase {
    private final GroupPlanning planning;
    public GenerateSharedScheduleUseCase(PerformanceRepository performances, RatingRepository ratings) {
        this(performances, ratings, null);
    }
    public GenerateSharedScheduleUseCase(PerformanceRepository performances, RatingRepository ratings,
                                         StageDistanceRepository distances) {
        planning = ContextServices.planning(performances, ratings, distances);
    }
    public SharedSchedule generate() { return planning.generate(); }
}
