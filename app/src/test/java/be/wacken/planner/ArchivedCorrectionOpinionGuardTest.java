package be.wacken.planner;
import be.wacken.planner.domain.*;
import be.wacken.planner.persistence.RoomPendingOpinionOperation;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public final class ArchivedCorrectionOpinionGuardTest {
    private RoomPendingOpinionOperation draft(){var r=new RoomPendingOpinionOperation();r.bandId="other-canonical";r.bandName="Same display";r.state="CONFLICT";return r;}
    @Test public void independentPlanningCorrectionIsNeverBlockedByAnOverallDraft(){RoomArchivedRatingCorrectionCache.guard(ArchivedRatingKind.PLANNING,"other-canonical","Same display",List.of(draft()));}
    @Test public void sameNamedDifferentCanonicalDraftCannotBlockPerformanceCorrection(){RoomArchivedRatingCorrectionCache.guard(ArchivedRatingKind.AFTER,"target-canonical","Same display",List.of(draft()));}
    @Test public void onlyUnresolvedDraftForExactCanonicalPerformanceTargetBlocks(){var draft=draft();try{RoomArchivedRatingCorrectionCache.guard(ArchivedRatingKind.AFTER,"other-canonical","Same display",List.of(draft));fail();}catch(IllegalStateException expected){}draft.state="RESOLVED";RoomArchivedRatingCorrectionCache.guard(ArchivedRatingKind.AFTER,"other-canonical","Same display",List.of(draft));}
}
