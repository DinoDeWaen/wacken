package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.festival.api.FestivalLifecycleOperations;
import be.wacken.planner.domain.*;
import java.util.List;

/** Source-compatible delegate to Festival Experience. */
public final class ShowFestivalStartUseCase {
    private final FestivalLifecycleOperations.Start operation;
    public ShowFestivalStartUseCase(FestivalRepository festivals) { operation = ContextServices.start(festivals); }
    public FestivalStartState show() { return operation.show(); }
}
