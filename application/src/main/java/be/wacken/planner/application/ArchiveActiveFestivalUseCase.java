package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.festival.api.FestivalLifecycleOperations;
import be.wacken.planner.domain.*;
import java.util.List;

/** Source-compatible delegate to Festival Experience. */
public final class ArchiveActiveFestivalUseCase {
    private final FestivalLifecycleOperations.Archive operation;
    public ArchiveActiveFestivalUseCase(FestivalRepository festivals,FestivalArchiveGateway gateway) {
        operation = ContextServices.archive(festivals,gateway);
    }
    public FestivalStartState archiveActiveFestival() { return operation.archiveActiveFestival(); }
}
