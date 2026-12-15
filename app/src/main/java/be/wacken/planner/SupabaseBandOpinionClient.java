package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import org.json.*;

/** Authenticated v2 opinions. Immutable receipts are confirmations, never current snapshots. */
final class SupabaseBandOpinionClient implements OpinionSync.Remote {
    enum WriteStatus { APPLIED, CONFLICT }
    record WriteReceipt(String operationId,WriteStatus status,OptionalLong appliedRevision,String conflictReason) {}
    private final SupabaseMasterDataClient.RequestExecutor requests;
    private final String user;
    SupabaseBandOpinionClient(SupabaseSessionManager sessions,String user){this(new SupabaseMasterDataClient(sessions,user)::request,user);}
    SupabaseBandOpinionClient(SupabaseMasterDataClient.RequestExecutor requests,String user){
        this.requests=Objects.requireNonNull(requests);
        if(user==null||user.isBlank())throw new IllegalArgumentException("An authenticated member is required.");
        this.user=user;
    }
    int modelVersion()throws IOException {
        return modelVersion(requests);
    }
    private static int modelVersion(SupabaseMasterDataClient.RequestExecutor requests)throws IOException {
        try{return Math.toIntExact(integer(new JSONObject(requests.execute("POST","/rest/v1/rpc/rating_model_capabilities_v2","{}",false)),"model_version"));}
        catch(JSONException|IllegalArgumentException|ArithmeticException error){throw invalid("Backend capabilities could not be read.",error);}
    }
    @Override public void requireModel2()throws IOException {
        requireModel2(requests);
    }
    static void requireModel2(SupabaseMasterDataClient.RequestExecutor requests)throws IOException {
        if(modelVersion(requests)!=2)throw new IOException("Update the backend before editing overall band ratings or reviewing changes.");
    }
    @Override public List<CanonicalBand> catalog()throws IOException {
        List<CanonicalBand> result=new ArrayList<>();Set<String> ids=new HashSet<>();
        try{
            for(int offset=0;;offset+=500){
                var rows=new JSONArray(requests.execute("GET","/rest/v1/bands?select=id,name&order=id.asc&limit=500&offset="+offset,null,false));
                for(int index=0;index<rows.length();index++){
                    var row=rows.getJSONObject(index);String id=text(row,"id");
                    if(!ids.add(id))throw new IOException("The catalog contains duplicate canonical references; cached data was kept.");
                    result.add(new CanonicalBand(id,new Band(text(row,"name"))));
                }
                if(rows.length()<500)return List.copyOf(result);
            }
        }catch(JSONException|IllegalArgumentException error){throw invalid("The catalog snapshot is invalid; cached data was kept.",error);}
    }
    @Override public List<BandOpinionSnapshot> opinions()throws IOException {
        List<BandOpinionSnapshot> result=new ArrayList<>();Set<String> ids=new HashSet<>();
        try{
            var rows=new JSONArray(rpc("read_band_opinions_v2","{}"));
            for(int index=0;index<rows.length();index++){
                var row=rows.getJSONObject(index);own(row);String bandId=text(row,"band_id");
                if(!ids.add(bandId))throw new IOException("Duplicate opinion identity; cached data was kept.");
                var source=new OpinionSource(OpinionSource.Kind.valueOf(text(row,"source_kind")),optional(row,"source_festival_id"),
                    optional(row,"source_festival_name"),optional(row,"source_event_id"),optionalInteger(row,"source_assessment_revision"),
                    optional(row,"opinion_operation_id"),optional(row,"opinion_recorded_at").map(SupabaseBandOpinionClient::time));
                var opinion=new PersonalBandRating(user,new Band(text(row,"band_name")),Rating.of(Math.toIntExact(integer(row,"rating"))),source,
                        time(text(row,"established_at")),integer(row,"revision"));
                result.add(new BandOpinionSnapshot(bandId,opinion));
            }
            return List.copyOf(result);
        }catch(JSONException|IllegalArgumentException|java.time.DateTimeException|ArithmeticException error){throw invalid("The overall opinion snapshot is invalid; cached data was kept.",error);}
    }
    @Override public WriteReceipt push(PendingOpinionOperation operation)throws IOException {
        if(!user.equals(operation.userName()))throw new IOException("Cannot save another member's overall opinion.");
        if(!operation.attempted()||operation.expectedRevision().isEmpty())throw new IOException("The opinion request must be retained before sending.");
        requireModel2();
        try{
            var payload=new JSONObject().put("p_operation_id",operation.operationId()).put("p_band_id",operation.bandId())
                .put("p_rating",operation.rating().value()).put("p_expected_revision",operation.expectedRevision().getAsLong())
                .put("p_recorded_at",operation.recordedAt().toString());
            var result=new JSONObject(rpc("set_band_opinion_v2",payload.toString()));
            if(!result.optBoolean("confirmed",false)||!operation.operationId().equals(text(result,"operation_id")))
                throw new IOException("Overall opinion confirmation did not match the retained request.");
            WriteStatus status=WriteStatus.valueOf(text(result,"status"));
            if(status==WriteStatus.APPLIED){
                long revision=integer(result,"applied_revision");
                if(revision!=operation.expectedRevision().getAsLong()+1)throw new IOException("The opinion confirmation has an unexpected revision.");
                var observed=result.getJSONObject("observed_opinion");own(observed);
                if(!operation.bandId().equals(text(observed,"band_id"))||!operation.operationId().equals(text(observed,"opinion_operation_id"))
                    ||integer(observed,"rating")!=operation.rating().value()||integer(observed,"revision")!=revision)
                    throw new IOException("The opinion confirmation belongs to different retained data.");
                return new WriteReceipt(operation.operationId(),status,OptionalLong.of(revision),"");
            }
            if(result.has("observed_opinion")&&!result.isNull("observed_opinion")){
                var observed=result.getJSONObject("observed_opinion");own(observed);
                if(!operation.bandId().equals(text(observed,"band_id")))throw new IOException("The conflict belongs to a different band.");
            }
            return new WriteReceipt(operation.operationId(),status,OptionalLong.empty(),text(result,"conflict_reason"));
        }catch(JSONException|IllegalArgumentException error){throw invalid("The overall opinion confirmation is invalid; pending work was kept.",error);}
    }
    private String rpc(String name,String payload)throws IOException{return requests.execute("POST","/rest/v1/rpc/"+name,payload,false);}
    private void own(JSONObject row)throws IOException,JSONException{
        if(!user.equals(text(row,"user_id")))throw new IOException("Unexpected opinion owner; cached data was kept.");
    }
    private static String text(JSONObject row,String key)throws IOException,JSONException {
        Object value=row.opt(key);
        if(!(value instanceof String result)||result.isBlank())throw new IOException("Missing opinion identity/source field: "+key);
        return result;
    }
    private static Optional<String> optional(JSONObject row,String key)throws IOException,JSONException {
        if(!row.has(key)||row.isNull(key))return Optional.empty();
        Object value=row.opt(key);
        if(!(value instanceof String result))throw new IOException("Invalid opinion source field: "+key);
        return result.isBlank()?Optional.empty():Optional.of(result);
    }
    private static long integer(JSONObject row,String key)throws IOException,JSONException {
        Object value=row.opt(key);
        if(!(value instanceof Number)||!value.toString().matches("[0-9]+"))throw new IOException("Invalid opinion revision/value: "+key);
        try{return Long.parseLong(value.toString());}catch(NumberFormatException error){throw invalid("Opinion revision is out of range.",error);}
    }
    private static OptionalLong optionalInteger(JSONObject row,String key)throws IOException,JSONException {
        return !row.has(key)||row.isNull(key)?OptionalLong.empty():OptionalLong.of(integer(row,key));
    }
    private static Instant time(String value){return SupabasePersonalBandRatingClient.parseCreatedAt(value);}
    private static IOException invalid(String message,Throwable cause){return new IOException(message,cause);}
}
