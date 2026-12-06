package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import org.json.*;
import org.junit.Test;

public final class OpinionReviewPersistenceTest {
    private OpinionReviewBatch batch(){var proposal=new OpinionProposal("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa","me",new CanonicalBand("canonical",new Band("Band")),Rating.of(3),Rating.of(4),7,8,9,"festival","Original festival","cccccccc-cccc-4ccc-8ccc-cccccccccccc",true);return new OpinionReviewBatch("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb","me",List.of(new OpinionReviewBatch.Choice(proposal,OpinionReview.Decision.ACCEPT)),Instant.parse("2026-12-06T08:00:00Z"));}
    @Test public void restoresTheExactRequestAndOriginalSourceContextAcrossReconstruction()throws Exception{
        var original=batch();String request=SupabaseOpinionReviewClient.request(original);String snapshot=OpinionReviewPersistence.snapshot(original);
        var restored=OpinionReviewPersistence.restore(original.operationId(),"me",request,snapshot,original.createdAt().toString());
        assertEquals(original,restored);assertEquals(request,SupabaseOpinionReviewClient.request(restored));
        assertEquals("Original festival",restored.choices().get(0).proposal().sourceFestivalName());
    }
    @Test public void changedOwnerRevisionDecisionShapeOrSnapshotCannotBeRestoredAsTheOriginalRequest()throws Exception{
        var original=batch();String request=SupabaseOpinionReviewClient.request(original),snapshot=OpinionReviewPersistence.snapshot(original);
        for(String invalid:List.of(request.replace("\"expected_opinion_revision\":7","\"expected_opinion_revision\":9"),request.replace("\"assessment_revision\":8","\"assessment_revision\":\"8\""),request.replace("\"decision\":\"ACCEPT\"","\"decision\":null"),request.replace("\"p_items\":[","\"unexpected\":true,\"p_items\":["))){
            try{OpinionReviewPersistence.restore(original.operationId(),"me",invalid,snapshot,original.createdAt().toString());fail();}catch(IOException expected){}
        }
        try{OpinionReviewPersistence.restore(original.operationId(),"other",request,snapshot,original.createdAt().toString());fail();}catch(IOException expected){}
        try{OpinionReviewPersistence.restore(original.operationId(),"me",request,"[]",original.createdAt().toString());fail();}catch(IOException expected){}
    }
    @Test public void retainedConfirmedOutcomesRoundTripWithoutPretendingToBeCurrentOpinions()throws Exception{
        var original=batch();var c=original.choices().get(0);var receipt=new SupabaseOpinionReviewClient.Receipt(original.operationId(),List.of(new SupabaseOpinionReviewClient.Outcome(c.proposal().proposalId(),c.decision(),SupabaseOpinionReviewClient.Status.APPLIED,OptionalLong.of(8),"")));
        assertEquals(receipt,SupabaseOpinionReviewClient.receipt(original,OpinionReviewPersistence.receipt(receipt)));
    }
}
