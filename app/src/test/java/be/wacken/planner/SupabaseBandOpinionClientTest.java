package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import org.json.*;
import org.junit.Test;

public final class SupabaseBandOpinionClientTest {
    private final String user="11111111-1111-1111-1111-111111111111";
    private final String operation="aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1";
    private final Instant time=Instant.parse("2026-12-05T20:00:00Z");
    private JSONObject row()throws JSONException{
        return new JSONObject().put("user_id",user).put("band_id","band-id").put("band_name","Band").put("rating",3).put("revision",7)
            .put("source_kind","DIRECT").put("source_festival_id",JSONObject.NULL).put("source_festival_name",JSONObject.NULL)
            .put("source_event_id",JSONObject.NULL).put("source_assessment_revision",JSONObject.NULL).put("opinion_operation_id",operation)
            .put("opinion_recorded_at",time.toString()).put("established_at",time.plusSeconds(60).toString());
    }
    private PendingOpinionOperation pending(String member){
        return new PendingOpinionOperation(1,operation,member,"band-id","Band",Rating.of(3),time,OptionalLong.of(6),Optional.empty(),true,
            PendingOpinionOperation.Status.PENDING,OptionalLong.empty());
    }
    @Test public void typedDirectSnapshotRetainsCanonicalScopeAndNoInventedFestival()throws Exception{
        String response="["+row()+"]";var client=new SupabaseBandOpinionClient((m,p,b,u)->response,user);
        var snapshot=client.opinions().get(0);assertEquals("band-id",snapshot.bandId());
        assertEquals(OpinionSource.Kind.DIRECT,snapshot.opinion().source().kind());assertTrue(snapshot.opinion().source().festivalId().isEmpty());
        assertEquals(7,snapshot.opinion().revision());assertEquals(time,snapshot.opinion().source().recordedAt().orElseThrow());
    }
    @Test public void foreignOrMalformedSnapshotIsRejectedAsAWhole()throws Exception{
        for(JSONObject broken:List.of(row().put("user_id","other"),row().put("source_festival_id","fictional"),row().put("opinion_operation_id",JSONObject.NULL),row().put("rating",4294967299L))){
            broken.put("band_id","other-band");String response="["+row()+","+broken+"]";var client=new SupabaseBandOpinionClient((m,p,b,u)->response,user);
            try{client.opinions();fail("Invalid snapshot accepted");}catch(IOException expected){}
        }
    }
    @Test public void directWriteUsesExistingCanonicalKeyExpectedRevisionAndExactOperation()throws Exception{
        var observed=row();var paths=new ArrayList<String>();
        var client=new SupabaseBandOpinionClient((m,p,b,u)->{
            paths.add(p);if(p.endsWith("rating_model_capabilities_v2"))return "{\"model_version\":2}";
            try{
                var body=new JSONObject(b);assertEquals("band-id",body.getString("p_band_id"));assertEquals(6,body.getLong("p_expected_revision"));
                assertEquals(operation,body.getString("p_operation_id"));assertFalse(body.has("user_id"));
                return new JSONObject().put("confirmed",true).put("operation_id",operation).put("status","APPLIED").put("applied_revision",7).put("observed_opinion",observed).toString();
            }catch(JSONException error){throw new IOException(error);}
        },user);
        var result=client.push(pending(user));assertEquals(SupabaseBandOpinionClient.WriteStatus.APPLIED,result.status());
        assertEquals(7,result.appliedRevision().getAsLong());assertEquals("/rest/v1/rpc/set_band_opinion_v2",paths.get(1));
    }
    @Test public void anotherMembersWriteCannotReachTheNetwork()throws Exception{
        var client=new SupabaseBandOpinionClient((m,p,b,u)->{throw new AssertionError("Unexpected network");},user);
        try{client.push(pending("other"));fail();}catch(IOException expected){}
    }
    @Test public void unavailableModelAndWrongOperationCannotAcknowledgeTheQueue()throws Exception{
        var unavailable=new SupabaseBandOpinionClient((m,p,b,u)->{assertTrue(p.endsWith("rating_model_capabilities_v2"));return "{\"model_version\":0}";},user);
        try{unavailable.push(pending(user));fail();}catch(IOException expected){assertTrue(expected.getMessage().contains("backend"));}
        var wrong=new SupabaseBandOpinionClient((m,p,b,u)->p.endsWith("rating_model_capabilities_v2")?"{\"model_version\":2}":"{\"confirmed\":true,\"operation_id\":\"other\",\"status\":\"APPLIED\",\"applied_revision\":7}",user);
        try{wrong.push(pending(user));fail();}catch(IOException expected){}
    }
}
