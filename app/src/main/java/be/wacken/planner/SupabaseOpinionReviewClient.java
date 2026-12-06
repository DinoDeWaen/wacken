package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.util.*;
import org.json.*;

/** Authenticated own proposals and exact per-row receipts; never publishes receipts as opinions. */
final class SupabaseOpinionReviewClient {
    enum Status { APPLIED, KEPT, CONFLICT }
    record Outcome(String proposalId,OpinionReview.Decision decision,Status status,OptionalLong revision,String conflictReason) {}
    record Receipt(String operationId,List<Outcome> outcomes) {Receipt{outcomes=List.copyOf(outcomes);}}
    private final SupabaseMasterDataClient.RequestExecutor requests;
    private final String member;
    SupabaseOpinionReviewClient(SupabaseMasterDataClient.RequestExecutor requests,String member){
        this.requests=Objects.requireNonNull(requests);
        if(member==null||member.isBlank())throw new IllegalArgumentException("An authenticated reviewer is required.");
        this.member=member;
    }
    List<OpinionProposal> proposals()throws IOException {
        SupabaseBandOpinionClient.requireModel2(requests);
        try{
            var rows=new JSONArray(requests.execute("POST","/rest/v1/rpc/list_band_opinion_proposals_v2","{}",false));
            var result=new ArrayList<OpinionProposal>();Set<String> ids=new HashSet<>(),bands=new HashSet<>();
            for(int index=0;index<rows.length();index++){
                var proposal=proposal(rows.getJSONObject(index),member);
                if(!ids.add(proposal.proposalId())||!bands.add(proposal.band().id()))throw new IOException("Duplicate review identity; cached context was retained.");
                result.add(proposal);
            }
            return List.copyOf(result);
        }catch(JSONException|IllegalArgumentException|ArithmeticException error){throw new IOException("Opinion changes could not be read; cached context was retained.",error);}
    }
    Receipt decide(OpinionReviewBatch batch)throws IOException {
        if(!member.equals(batch.member()))throw new IOException("Cannot decide another member's opinion changes.");
        SupabaseBandOpinionClient.requireModel2(requests);
        return receipt(batch,requests.execute("POST","/rest/v1/rpc/decide_band_opinion_proposals_v2",request(batch),false));
    }
    static String request(OpinionReviewBatch batch)throws IOException {
        try{
            var items=new JSONArray();
            for(var choice:batch.choices())items.put(new JSONObject().put("proposal_id",choice.proposal().proposalId())
                .put("expected_opinion_revision",choice.proposal().expectedOpinionRevision()).put("assessment_revision",choice.proposal().assessmentRevision())
                .put("decision",choice.decision().name()));
            return new JSONObject().put("p_operation_id",batch.operationId()).put("p_items",items).toString();
        }catch(JSONException error){throw new IOException("The reviewed request could not be retained.",error);}
    }
    static OpinionProposal proposal(JSONObject row,String member)throws IOException,JSONException {
        if(!member.equals(text(row,"user_id"))||!"PENDING".equals(text(row,"status"))||!(row.opt("eligible") instanceof Boolean eligible))
            throw new IOException("Unexpected review owner, status or eligibility.");
        return new OpinionProposal(text(row,"proposal_id"),member,new CanonicalBand(text(row,"band_id"),new Band(text(row,"band_name"))),
            Rating.of(Math.toIntExact(integer(row,"expected_rating"))),Rating.of(Math.toIntExact(integer(row,"proposed_rating"))),
            integer(row,"expected_opinion_revision"),integer(row,"assessment_revision"),integer(row,"source_order"),
            text(row,"source_festival_id"),text(row,"source_festival_name"),text(row,"source_event_id"),eligible);
    }
    static Receipt receipt(OpinionReviewBatch batch,String json)throws IOException {
        try{
            var result=new JSONObject(json);
            if(!Boolean.TRUE.equals(result.opt("confirmed"))||!batch.operationId().equals(text(result,"operation_id"))||!"COMPLETED".equals(text(result,"status")))
                throw new IOException("The review receipt does not confirm the retained operation.");
            var rows=result.getJSONArray("results");
            if(rows.length()!=batch.choices().size())throw new IOException("The review response did not confirm every original row.");
            var outcomes=new ArrayList<Outcome>();Set<String> seen=new HashSet<>();
            for(int index=0;index<rows.length();index++){
                var row=rows.getJSONObject(index);var choice=batch.choices().get(index);String id=text(row,"proposal_id");
                var decision=OpinionReview.Decision.valueOf(text(row,"decision"));var status=Status.valueOf(text(row,"status"));
                if(!id.equals(choice.proposal().proposalId())||decision!=choice.decision()||!seen.add(id))throw new IOException("The review results differ from the original reviewed choices.");
                OptionalLong revision=OptionalLong.empty();String reason="";
                if(status==Status.APPLIED){
                    if(decision!=OpinionReview.Decision.ACCEPT)throw new IOException("Keep cannot accept a proposed opinion.");
                    long applied=integer(row,"applied_revision");
                    if(choice.proposal().expectedOpinionRevision()==Long.MAX_VALUE||applied!=choice.proposal().expectedOpinionRevision()+1)throw new IOException("Unexpected accepted opinion revision.");
                    revision=OptionalLong.of(applied);
                }else if(status==Status.KEPT){
                    long kept=integer(row,"opinion_revision");
                    if(decision!=OpinionReview.Decision.KEEP||kept!=choice.proposal().expectedOpinionRevision())throw new IOException("Unexpected kept opinion revision.");
                    revision=OptionalLong.of(kept);
                }else reason=text(row,"conflict_reason");
                outcomes.add(new Outcome(id,decision,status,revision,reason));
            }
            return new Receipt(batch.operationId(),outcomes);
        }catch(JSONException|IllegalArgumentException error){throw new IOException("The review response is invalid. The original request remains available for retry.",error);}
    }
    private static String text(JSONObject row,String key)throws IOException {
        if(!(row.opt(key) instanceof String value)||value.isBlank())throw new IOException("Missing review context: "+key);
        return value;
    }
    static long integer(JSONObject row,String key)throws IOException {
        Object value=row.opt(key);
        if(!(value instanceof Number)||!value.toString().matches("[0-9]+"))throw new IOException("Invalid review revision/value: "+key);
        try{return Long.parseLong(value.toString());}catch(NumberFormatException error){throw new IOException("Review value is out of range.",error);}
    }
}
