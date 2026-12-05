package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.festival.api.FestivalLifecycleOperations;
import be.wacken.planner.domain.*;
import java.util.List;

/** Source-compatible delegate to Festival Experience. */
public final class AddFestivalUseCase {
    private final FestivalLifecycleOperations.Creation operation;
    public AddFestivalUseCase(FestivalCreationGateway gateway) { operation = ContextServices.creation(gateway); }
    public AddFestivalResult addFestival(String group,String member,String id,String name,List<Band> bands) {
        return operation.addFestival(group,member,id,name,bands);
    }
    public AddFestivalResult addReviewedFestival(String group,String member,String id,String name,List<ReviewedFestivalBand> bands) {
        return operation.addReviewedFestival(group,member,id,name,bands);
    }
}
