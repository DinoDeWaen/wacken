package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.CanonicalBand;
import java.time.Instant;
import java.util.*;

/** Bound-member durable adapter contract for direct opinion synchronization. */
public interface OpinionSyncStore {
    Optional<PendingOpinionOperation> nextToSend(String member);
    void acknowledge(String member,PendingOpinionOperation expected,long revision);
    void markConflict(String member,PendingOpinionOperation expected,String reason);
    void mergeServerSnapshot(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions);
    void resolveConflict(String member,CanonicalBand band,boolean keepLocal,String operationId,Instant time);
}
