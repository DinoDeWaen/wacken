package be.wacken.planner;

import be.wacken.planner.domain.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import org.json.*;

/** Reuses authenticated transport. Source facts are keyed by canonical server band identity. */
final class SupabaseRatingStateClient implements RatingStateSync.CanonicalRemote {
    private final SupabaseMasterDataClient.RequestExecutor requests;
    private final String user;
    SupabaseRatingStateClient(SupabaseSessionManager sessions,String user){
        this(new SupabaseMasterDataClient(sessions,user)::request,user);
    }
    SupabaseRatingStateClient(SupabaseMasterDataClient.RequestExecutor requests,String user){
        this.requests=requests;this.user=user;
    }

    @Override public void push(FestivalAfterRating rating)throws IOException{
        if(!user.equals(rating.userName()))throw new IOException("Cannot save another member's after-rating.");
        try{
            JSONArray matches=new JSONArray(requests.execute("GET","/rest/v1/bands?select=id&name=eq."+encode(rating.band().name())+"&limit=2",null,false));
            if(matches.length()!=1)throw new IOException("The canonical band could not be identified uniquely. Refresh the lineup.");
            var reference=new FestivalRatingReference(user,rating.festivalId(),text(matches.getJSONObject(0),"id"));
            save(new ReferencedFestivalRating(reference,rating));
        }catch(JSONException|IllegalArgumentException error){throw new IOException("After-rating response could not be read. Refresh or retry pending work.",error);}
        catch(IOException error){throw new IOException("After-rating remains pending. Retry sync; if the festival was archived on another device, review the retained value using archived rating correction. "+error.getMessage(),error);}
    }
    /** Canonical path; display metadata is never used to resolve this reference again. */
    @Override public void push(ReferencedFestivalRating rating)throws IOException {
        if(!user.equals(rating.reference().userName()))throw new IOException("Cannot save another member's after-rating.");
        try { save(rating); }
        catch(JSONException|IllegalArgumentException error){throw new IOException("After-rating response could not be read. Retry pending work.",error);}
        catch(IOException error){throw new IOException("After-rating remains pending. Retry sync; if the festival was archived on another device, review the retained value using archived rating correction. "+error.getMessage(),error);}
    }
    private void save(ReferencedFestivalRating referenced)throws IOException,JSONException {
        FestivalAfterRating rating=referenced.state();
        JSONObject body=new JSONObject().put("p_operation_id",rating.operationId())
                .put("p_festival_id",referenced.reference().festivalId()).put("p_band_id",referenced.reference().bandId())
                .put("p_rating",rating.rating().value()).put("p_recorded_at",rating.recordedAt().toString());
        JSONObject result=new JSONObject(requests.execute("POST","/rest/v1/rpc/save_festival_after_rating",body.toString(),false));
        if(!result.optBoolean("confirmed",false)||!rating.operationId().equals(result.optString("operation_id","")))
            throw new IOException("After-rating save could not be confirmed. Retry pending work.");
    }
    @Override public List<FestivalAfterRating> afterRatings()throws IOException {
        // Compatibility bridge for existing Room and pending-operation contracts.
        List<FestivalAfterRating> result=new ArrayList<>();
        for(ReferencedFestivalRating rating:canonicalAfterRatings())result.add(rating.state());
        return List.copyOf(result);
    }
    @Override public List<ReferencedFestivalRating> canonicalAfterRatings()throws IOException {
        List<ReferencedFestivalRating> result=new ArrayList<>();
        try{
            for(JSONObject row:rows("festival_after_ratings","band_id,user_id,festival_id,operation_id,rating,recorded_at,requires_review,band:bands(name)")){
                own(row);
                var reference=new FestivalRatingReference(user,text(row,"festival_id"),text(row,"band_id"));
                var state=new FestivalAfterRating(text(row,"operation_id"),user,reference.festivalId(),
                        new Band(text(row.getJSONObject("band"),"name")),Rating.of(row.getInt("rating")),
                        time(text(row,"recorded_at")),row.getBoolean("requires_review"));
                result.add(new ReferencedFestivalRating(reference,state));
            }
            return List.copyOf(result);
        }catch(JSONException|IllegalArgumentException|java.time.DateTimeException error){throw new IOException("Festival after-rating snapshot is invalid; cached data was kept.",error);}
    }
    @Override public List<PersonalBandRating> currentRatings()throws IOException{
        var snapshot=currentOpinions();
        return snapshot.canonical().isEmpty()?snapshot.legacy():snapshot.canonical().stream().map(be.wacken.planner.application.preferences.api.BandOpinionSnapshot::opinion).toList();
    }
    @Override public RatingStateSyncStore.CurrentOpinions currentOpinions()throws IOException{
        var opinionReader=new SupabaseBandOpinionClient(requests,user);
        int model;
        try{model=opinionReader.modelVersion();}
        catch(IOException unavailable){model=0;} // Read-only compatibility with servers predating the capability RPC.
        if(model==2)return new RatingStateSyncStore.CurrentOpinions(List.of(),opinionReader.opinions());
        if(model!=0)throw new IOException("Update the app before reading this overall opinion model.");
        List<PersonalBandRating> result=new ArrayList<>();
        try{
            for(JSONObject row:rows("personal_band_ratings","user_id,rating,source_festival_id,source_festival_name,source_event_id,established_at,band:bands(name)")){
                own(row);
                result.add(new PersonalBandRating(user,new Band(text(row.getJSONObject("band"),"name")),
                        Rating.of(row.getInt("rating")),text(row,"source_festival_id"),text(row,"source_festival_name"),
                        text(row,"source_event_id"),time(text(row,"established_at"))));
            }
            return new RatingStateSyncStore.CurrentOpinions(result,List.of());
        }catch(JSONException|IllegalArgumentException|java.time.DateTimeException error){throw new IOException("Established band-rating snapshot is invalid; cached data was kept.",error);}
    }
    private List<JSONObject> rows(String table,String select)throws IOException,JSONException{
        List<JSONObject> result=new ArrayList<>();
        for(int offset=0;;offset+=500){
            JSONArray page=new JSONArray(requests.execute("GET","/rest/v1/"+table+"?select="+select
                    +"&user_id=eq."+encode(user)+"&order=band_id.asc"
                    +(table.equals("festival_after_ratings")?",festival_id.asc":"")+"&limit=500&offset="+offset,null,false));
            for(int index=0;index<page.length();index++)result.add(page.getJSONObject(index));
            if(page.length()<500)return result;
        }
    }
    private void own(JSONObject row)throws IOException,JSONException{
        if(!user.equals(text(row,"user_id")))throw new IOException("Unexpected owner in rating snapshot; cached data was kept.");
    }
    private static String text(JSONObject object,String key)throws IOException,JSONException{
        Object value=object.opt(key);
        if(!(value instanceof String text)||text.isBlank())throw new IOException("Missing rating identity/source field: "+key);
        return text;
    }
    private static Instant time(String value){return SupabasePersonalBandRatingClient.parseCreatedAt(value);}
    private String encode(String value)throws IOException{return URLEncoder.encode(value,StandardCharsets.UTF_8.name());}
}
