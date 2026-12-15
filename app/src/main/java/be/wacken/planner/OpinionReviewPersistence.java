package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import org.json.*;

/** Validated durable review encoding. Request identity and original source context must agree. */
final class OpinionReviewPersistence {
    private OpinionReviewPersistence(){}
    static JSONObject proposal(OpinionProposal p)throws JSONException {
        return new JSONObject().put("proposal_id",p.proposalId()).put("user_id",p.member()).put("band_id",p.band().id()).put("band_name",p.band().band().name())
            .put("expected_rating",p.expectedRating().value()).put("proposed_rating",p.proposedRating().value()).put("expected_opinion_revision",p.expectedOpinionRevision())
            .put("assessment_revision",p.assessmentRevision()).put("source_order",p.sourceOrder()).put("source_festival_id",p.sourceFestivalId())
            .put("source_festival_name",p.sourceFestivalName()).put("source_event_id",p.sourceEventId()).put("eligible",p.eligible()).put("status","PENDING");
    }
    static String snapshot(OpinionReviewBatch batch)throws IOException {
        try{var rows=new JSONArray();for(var choice:batch.choices())rows.put(proposal(choice.proposal()));return rows.toString();}
        catch(JSONException error){throw new IOException("The original reviewed context could not be retained.",error);}
    }
    static OpinionReviewBatch restore(String operation,String member,String request,String snapshot,String createdAt)throws IOException {
        try{
            var command=new JSONObject(request);var rows=new JSONArray(snapshot);var items=command.getJSONArray("p_items");
            if(command.length()!=2||!operation.equals(command.getString("p_operation_id"))||rows.length()!=items.length()||items.length()<1||items.length()>200)
                throw new IOException("The retained review request and context disagree.");
            var choices=new ArrayList<OpinionReviewBatch.Choice>();
            for(int index=0;index<items.length();index++){
                var item=items.getJSONObject(index);var proposal=SupabaseOpinionReviewClient.proposal(rows.getJSONObject(index),member);
                if(item.length()!=4||!proposal.proposalId().equals(item.getString("proposal_id"))
                    ||proposal.expectedOpinionRevision()!=SupabaseOpinionReviewClient.integer(item,"expected_opinion_revision")
                    ||proposal.assessmentRevision()!=SupabaseOpinionReviewClient.integer(item,"assessment_revision"))throw new IOException("The retained reviewed row changed.");
                Object decision=item.opt("decision");if(!(decision instanceof String value))throw new IOException("The retained decision is invalid.");
                choices.add(new OpinionReviewBatch.Choice(proposal,OpinionReview.Decision.valueOf(value)));
            }
            return new OpinionReviewBatch(operation,member,choices,Instant.parse(createdAt));
        }catch(JSONException|IllegalArgumentException|java.time.DateTimeException|ArithmeticException error){throw new IOException("Retained review context is invalid; it was not sent.",error);}
    }
    static String receipt(SupabaseOpinionReviewClient.Receipt receipt)throws IOException {
        try{
            var rows=new JSONArray();
            for(var outcome:receipt.outcomes()){
                var row=new JSONObject().put("proposal_id",outcome.proposalId()).put("decision",outcome.decision().name()).put("status",outcome.status().name());
                switch(outcome.status()){
                    case APPLIED->row.put("applied_revision",outcome.revision().orElseThrow());
                    case KEPT->row.put("opinion_revision",outcome.revision().orElseThrow());
                    case CONFLICT->row.put("conflict_reason",outcome.conflictReason());
                }
                rows.put(row);
            }
            return new JSONObject().put("confirmed",true).put("status","COMPLETED").put("operation_id",receipt.operationId()).put("results",rows).toString();
        }catch(JSONException|NoSuchElementException error){throw new IOException("The confirmed review receipt could not be retained.",error);}
    }
}
