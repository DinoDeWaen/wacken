package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import org.json.*;
import org.junit.Test;

public final class SupabaseOpinionReviewClientTest {
    private final String proposal="aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",operation="bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb";
    private OpinionReviewBatch batch(){var row=new OpinionProposal(proposal,"me",new CanonicalBand("canonical",new Band("Band")),Rating.of(3),Rating.of(4),7,8,9,"festival","Festival","cccccccc-cccc-4ccc-8ccc-cccccccccccc",true);return new OpinionReviewBatch(operation,"me",List.of(new OpinionReviewBatch.Choice(row,OpinionReview.Decision.ACCEPT)),Instant.parse("2026-12-06T08:00:00Z"));}
    private String row(String member,String eligible){return "{\"proposal_id\":\""+proposal+"\",\"user_id\":\""+member+"\",\"band_id\":\"canonical\",\"band_name\":\"Band\",\"expected_rating\":3,\"proposed_rating\":4,\"expected_opinion_revision\":7,\"assessment_revision\":8,\"source_order\":9,\"source_festival_id\":\"festival\",\"source_festival_name\":\"Festival\",\"source_event_id\":\"cccccccc-cccc-4ccc-8ccc-cccccccccccc\",\"eligible\":"+eligible+",\"status\":\"PENDING\"}";}
    private String response(String results){return "{\"confirmed\":true,\"status\":\"COMPLETED\",\"operation_id\":\""+operation+"\",\"results\":"+results+"}";}
    private String applied(){return "{\"proposal_id\":\""+proposal+"\",\"decision\":\"ACCEPT\",\"status\":\"APPLIED\",\"applied_revision\":8}";}
    @Test public void decodesOnlyOwnCompletePendingProposalContext()throws Exception{
        var client=new SupabaseOpinionReviewClient((m,p,b,u)->p.endsWith("rating_model_capabilities_v2")?"{\"model_version\":2}":"["+row("me","true")+"]","me");
        assertEquals(batch().choices().get(0).proposal(),client.proposals().get(0));
        for(String invalid:List.of(row("other","true"),row("me","\"true\""),row("me","true").replace("\"expected_rating\":3","\"expected_rating\":4294967299"))){
            var bad=new SupabaseOpinionReviewClient((m,p,b,u)->p.endsWith("rating_model_capabilities_v2")?"{\"model_version\":2}":"["+invalid+"]","me");
            try{bad.proposals();fail();}catch(IOException expected){}
        }
    }
    @Test public void sendsOnlyTheOriginalReviewedDecisionAndValidatesItsExactReceipt()throws Exception{
        var client=new SupabaseOpinionReviewClient((method,path,body,upsert)->{
            if(path.endsWith("rating_model_capabilities_v2"))return "{\"model_version\":2}";
            assertTrue(path.endsWith("decide_band_opinion_proposals_v2"));
            try{var command=new JSONObject(body);assertFalse(command.has("user_id"));assertEquals(operation,command.getString("p_operation_id"));var items=command.getJSONArray("p_items");assertEquals(1,items.length());assertEquals(4,items.getJSONObject(0).length());assertEquals(7,items.getJSONObject(0).getLong("expected_opinion_revision"));assertEquals(8,items.getJSONObject(0).getLong("assessment_revision"));assertEquals("ACCEPT",items.getJSONObject(0).getString("decision"));}catch(JSONException error){throw new IOException(error);}
            return response("["+applied()+"]");
        },"me");
        var receipt=client.decide(batch());assertEquals(operation,receipt.operationId());assertEquals("APPLIED",receipt.outcomes().get(0).status().name());assertEquals(8,receipt.outcomes().get(0).revision().orElseThrow());
    }
    @Test public void partialDuplicateWrongDecisionOrChangedOperationReceiptsRemainUnconfirmed()throws Exception{
        for(String invalid:List.of(response("[]"),response("["+applied()+","+applied()+"]"),response("["+applied().replace("ACCEPT","KEEP")+"]"),response("["+applied().replace("\"applied_revision\":8","\"applied_revision\":9")+"]"),response("["+applied()+"]").replace(operation,UUID.randomUUID().toString()))){
            var client=new SupabaseOpinionReviewClient((m,p,b,u)->p.endsWith("rating_model_capabilities_v2")?"{\"model_version\":2}":invalid,"me");
            try{client.decide(batch());fail();}catch(IOException expected){}
        }
    }
    @Test public void keepAndConflictAreExplicitPerRowOutcomesRatherThanAcceptedOpinions()throws Exception{
        var original=batch();var kept=new OpinionReviewBatch(operation,"me",List.of(new OpinionReviewBatch.Choice(original.choices().get(0).proposal(),OpinionReview.Decision.KEEP)),original.createdAt());
        var keepClient=new SupabaseOpinionReviewClient((m,p,b,u)->p.endsWith("rating_model_capabilities_v2")?"{\"model_version\":2}":response("[{\"proposal_id\":\""+proposal+"\",\"decision\":\"KEEP\",\"status\":\"KEPT\",\"opinion_revision\":7}]"),"me");
        assertEquals("KEPT",keepClient.decide(kept).outcomes().get(0).status().name());
        var conflictClient=new SupabaseOpinionReviewClient((m,p,b,u)->p.endsWith("rating_model_capabilities_v2")?"{\"model_version\":2}":response("[{\"proposal_id\":\""+proposal+"\",\"decision\":\"ACCEPT\",\"status\":\"CONFLICT\",\"conflict_reason\":\"OPINION_CHANGED\"}]"),"me");
        assertTrue(conflictClient.decide(original).outcomes().get(0).revision().isEmpty());
    }
}
