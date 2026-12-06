package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.DomainValidationException;
import java.time.Instant;
import java.util.*;

/** Original reviewed context accompanies the exact immutable decision request through every retry. */
public record OpinionReviewBatch(String operationId,String member,List<Choice> choices,Instant createdAt) {
    public record Choice(OpinionProposal proposal,OpinionReview.Decision decision) {
        public Choice {Objects.requireNonNull(proposal);Objects.requireNonNull(decision);}
    }
    public OpinionReviewBatch {
        operationId=UUID.fromString(operationId).toString();choices=List.copyOf(choices);Objects.requireNonNull(createdAt);
        if(member==null||member.isBlank()||choices.isEmpty()||choices.size()>200)
            throw new DomainValidationException("An own review batch requires between1 and200 choices.");
        Set<String> ids=new HashSet<>();
        for(var choice:choices)if(!member.equals(choice.proposal().member())||!choice.proposal().eligible()||!ids.add(choice.proposal().proposalId()))
            throw new DomainValidationException("Review only your own distinct eligible changes.");
    }
}
