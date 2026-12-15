package be.wacken.planner.application.preferences.internal;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.DomainValidationException;
import java.time.*;
import java.util.*;

/** Captures the explicit reviewed snapshot once; background arrivals cannot join its batches. */
public final class StoredOpinionReview implements OpinionReview {
    private final OpinionReviewStore store;
    private final Clock clock;
    public StoredOpinionReview(OpinionReviewStore store,Clock clock){this.store=Objects.requireNonNull(store);this.clock=Objects.requireNonNull(clock);}
    private void validate(String member,List<OpinionProposal> reviewed){
        if(member==null||member.isBlank())throw new DomainValidationException("Sign in to review your opinion changes.");
        Set<String> ids=new HashSet<>();
        for(var proposal:reviewed)if(proposal==null||!member.equals(proposal.member())||!ids.add(proposal.proposalId()))
            throw new DomainValidationException("Review only your own distinct opinion changes.");
    }
    @Override public OpinionReviewBatch decide(String member,OpinionProposal reviewed,Decision decision){
        validate(member,List.of(reviewed));Objects.requireNonNull(decision);
        if(!reviewed.eligible())throw new DomainValidationException("This opinion change is stale. Refresh before deciding.");
        var batch=new OpinionReviewBatch(UUID.randomUUID().toString(),member,List.of(new OpinionReviewBatch.Choice(reviewed,decision)),clock.instant());
        store.retain(member,List.of(batch));return batch;
    }
    @Override public List<OpinionReviewBatch> acceptAll(String member,List<OpinionProposal> reviewed){
        var snapshot=new ArrayList<>(Objects.requireNonNull(reviewed));validate(member,snapshot);
        var choices=snapshot.stream().filter(OpinionProposal::eligible).map(p->new OpinionReviewBatch.Choice(p,Decision.ACCEPT)).toList();
        List<OpinionReviewBatch> batches=new ArrayList<>();Instant now=clock.instant();
        for(int start=0;start<choices.size();start+=200)batches.add(new OpinionReviewBatch(UUID.randomUUID().toString(),member,
                choices.subList(start,Math.min(start+200,choices.size())),now));
        var result=List.copyOf(batches);if(!result.isEmpty())store.retain(member,result);return result;
    }
}
