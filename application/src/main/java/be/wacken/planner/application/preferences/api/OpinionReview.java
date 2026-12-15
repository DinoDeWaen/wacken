package be.wacken.planner.application.preferences.api;

import java.util.List;

/** Explicit review actions retain immutable batches. This interface never sends network requests. */
public interface OpinionReview {
    enum Decision { ACCEPT, KEEP }
    OpinionReviewBatch decide(String member,OpinionProposal reviewed,Decision decision);
    List<OpinionReviewBatch> acceptAll(String member,List<OpinionProposal> reviewed);
}
