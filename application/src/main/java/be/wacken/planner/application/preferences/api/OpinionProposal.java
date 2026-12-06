package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.*;
import java.util.*;

/** Exact reviewed archive candidate; its expected value is not a current-opinion snapshot. */
public record OpinionProposal(String proposalId,String member,CanonicalBand band,Rating expectedRating,
        Rating proposedRating,long expectedOpinionRevision,long assessmentRevision,long sourceOrder,
        String sourceFestivalId,String sourceFestivalName,String sourceEventId,boolean eligible) {
    public OpinionProposal {
        proposalId=UUID.fromString(proposalId).toString();sourceEventId=UUID.fromString(sourceEventId).toString();
        Objects.requireNonNull(band);Objects.requireNonNull(expectedRating);Objects.requireNonNull(proposedRating);
        if(member==null||member.isBlank()||sourceFestivalId==null||sourceFestivalId.isBlank()||sourceFestivalName==null
                ||expectedRating.value()==0||proposedRating.value()==0||expectedRating.equals(proposedRating)
                ||expectedOpinionRevision<0||assessmentRevision<0||sourceOrder<1)
            throw new DomainValidationException("The reviewed opinion change has invalid ownership, values or source context.");
    }
}
