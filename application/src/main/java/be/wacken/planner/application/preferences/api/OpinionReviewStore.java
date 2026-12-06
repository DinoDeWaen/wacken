package be.wacken.planner.application.preferences.api;

import java.util.List;

/** Atomically validates live actor, current reviewed cache and local drafts before retaining all chunks. */
public interface OpinionReviewStore {
    void retain(String member,List<OpinionReviewBatch> batches);
}
