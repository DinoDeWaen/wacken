package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.*;
import java.time.Instant;

/** Bound-member persistence: validate actor/reference and enqueue the whole local action atomically. */
public interface OpinionEditingStore {
    OpinionEditing.State view(String member,CanonicalBand band);
    PendingOpinionOperation enqueue(String member,CanonicalBand band,Rating rating,String operationId,Instant recordedAt);
}
