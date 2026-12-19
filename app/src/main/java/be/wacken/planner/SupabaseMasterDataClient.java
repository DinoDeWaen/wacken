package be.wacken.planner;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import be.wacken.planner.domain.Band;
import be.wacken.planner.application.ConfirmedBandLink;
import be.wacken.planner.application.ConfirmedBandLinkCommand;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.domain.FestivalLineupEntry;
import be.wacken.planner.domain.FestivalStatus;
import be.wacken.planner.domain.FoodOption;
import be.wacken.planner.domain.Performance;
import be.wacken.planner.domain.Stage;
import be.wacken.planner.domain.StageDistance;

final class SupabaseMasterDataClient {
    private final RequestExecutor requests;

    SupabaseMasterDataClient(SupabaseSessionManager sessionManager) {
        this(sessionManager, null);
    }

    SupabaseMasterDataClient(SupabaseSessionManager sessionManager, String expectedUser) {
        SupabaseAuthenticatedRequest authenticatedRequest = new SupabaseAuthenticatedRequest(sessionManager, "Supabase sync failed");
        this.requests = (method, endpoint, body, upsert) -> {
            SupabaseAuthenticatedRequest.Request request=session -> send(method, endpoint, body, session, upsert);
            return expectedUser == null ? authenticatedRequest.execute(request)
                    : authenticatedRequest.executeForUser(expectedUser, request);
        };
    }

    SupabaseMasterDataClient(RequestExecutor requests) {
        this.requests = requests;
    }

    List<Band> bands() throws IOException {
        JSONArray rows = requestArray("/rest/v1/bands?select=id,name,biography_html,image_url,youtube_url,spotify_artist_id&active=eq.true&order=name.asc");
        List<Band> bands = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                bands.add(toBand(rows.getJSONObject(index)));
            } catch (JSONException error) {
                throw new IOException("Supabase band row could not be read.", error);
            }
        }
        return bands;
    }

    List<Stage> stages() throws IOException {
        JSONArray rows = requestArray("/rest/v1/stages?select=id,name&order=name.asc");
        List<Stage> stages = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                stages.add(new Stage(rows.getJSONObject(index).getString("name")));
            } catch (JSONException error) {
                throw new IOException("Supabase stage row could not be read.", error);
            }
        }
        return stages;
    }

    List<Performance> performances() throws IOException {
        Map<String, String> bandNamesById = namesById("/rest/v1/bands?select=id,name");
        Map<String, String> stageNamesById = namesById("/rest/v1/stages?select=id,name");
        JSONArray rows = requestArray("/rest/v1/performances?select=band_id,stage_id,start_at,end_at,festival_id&order=start_at.asc");
        List<Performance> performances = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                JSONObject row = rows.getJSONObject(index);
                String bandName = bandNamesById.get(row.getString("band_id"));
                String stageName = stageNamesById.get(row.getString("stage_id"));
                if (bandName != null && stageName != null) {
                    performances.add(new Performance(
                            new Band(bandName),
                            new Stage(stageName),
                            toLocalDateTime(row.getString("start_at")),
                            toLocalDateTime(row.getString("end_at")),
                            row.getString("festival_id")
                    ));
                }
            } catch (JSONException error) {
                throw new IOException("Supabase performance row could not be read.", error);
            }
        }
        return performances;
    }

    List<StageDistance> stageDistances() throws IOException {
        Map<String, String> stageNamesById = namesById("/rest/v1/stages?select=id,name");
        JSONArray rows = requestArray("/rest/v1/stage_distances?select=from_stage_id,to_stage_id,walking_minutes");
        List<StageDistance> distances = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                JSONObject row = rows.getJSONObject(index);
                String fromStageName = stageNamesById.get(row.getString("from_stage_id"));
                String toStageName = stageNamesById.get(row.getString("to_stage_id"));
                if (fromStageName != null && toStageName != null) {
                    distances.add(StageDistance.between(
                            new Stage(fromStageName),
                            new Stage(toStageName),
                            row.getInt("walking_minutes")
                    ));
                }
            } catch (JSONException error) {
                throw new IOException("Supabase stage distance row could not be read.", error);
            }
        }
        return distances;
    }

    List<FoodOption> foodOptions() throws IOException {
        JSONArray rows = requestArray("/rest/v1/food_options?select=id,name&order=name.asc");
        List<FoodOption> foodOptions = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                foodOptions.add(new FoodOption(rows.getJSONObject(index).getString("name")));
            } catch (JSONException error) {
                throw new IOException("Supabase food option row could not be read.", error);
            }
        }
        return foodOptions;
    }

    List<Festival> festivals() throws IOException {
        JSONArray rows = requestArray("/rest/v1/festivals?select=id,name,status&order=status.asc,name.asc");
        List<Festival> festivals = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                festivals.add(toFestival(rows.getJSONObject(index)));
            } catch (JSONException error) {
                throw new IOException("Supabase festival row could not be read.", error);
            }
        }
        return festivals;
    }

    String createFestival(String command) throws IOException {
        return request("POST", "/rest/v1/rpc/create_festival_from_bands", command, false);
    }

    String applyReviewedCsv(String command) throws IOException {
        return request("POST", "/rest/v1/rpc/apply_reviewed_festival_csv", command, false);
    }

    ConfirmedBandLink confirmFestivalBandLink(ConfirmedBandLinkCommand command) throws IOException {
        try {
            JSONObject payload=new JSONObject().put("p_operation_id",command.operationId().toString())
                    .put("p_festival_id",command.festivalId())
                    .put("p_source_band_name",command.sourceBandName())
                    .put("p_uploaded_display_name",command.uploadedDisplayName())
                    .put("p_target_band_name",command.targetBandName());
            JSONObject result=new JSONObject(request("POST","/rest/v1/rpc/confirm_festival_band_link",payload.toString(),false));
            if(!"CONFIRMED".equals(result.optString("status")))throw new IOException("Supabase did not confirm the band link.");
            return new ConfirmedBandLink(java.util.UUID.fromString(result.getString("operation_id")),
                    result.getString("festival_id"),result.getString("source_band_name"),
                    result.getString("uploaded_display_name"),result.getString("target_band_name"),
                    Instant.parse(result.getString("confirmed_at")));
        } catch(JSONException|IllegalArgumentException error) {
            throw new IOException("Supabase band link confirmation was invalid.",error);
        }
    }

    List<ConfirmedBandLink> confirmedBandLinks() throws IOException {
        Map<String,String> namesById=namesById("/rest/v1/bands?select=id,name");
        JSONArray rows=requestArray("/rest/v1/confirmed_band_link_operations?select=operation_id,festival_id,source_band_id,target_band_id,uploaded_display_name,confirmed_at&order=festival_id.asc,uploaded_display_name.asc");
        List<ConfirmedBandLink> confirmed=new ArrayList<>();
        try {
            for(int index=0;index<rows.length();index++) {
                JSONObject row=rows.getJSONObject(index);
                String source=namesById.get(row.getString("source_band_id"));
                String target=namesById.get(row.getString("target_band_id"));
                if(source==null||target==null)throw new IOException("A confirmed band link references an unavailable band.");
                confirmed.add(new ConfirmedBandLink(java.util.UUID.fromString(row.getString("operation_id")),
                        row.getString("festival_id"),source,row.getString("uploaded_display_name"),target,
                        Instant.parse(row.getString("confirmed_at"))));
            }
            return List.copyOf(confirmed);
        } catch(JSONException|IllegalArgumentException error) {
            throw new IOException("Supabase confirmed band links could not be read.",error);
        }
    }

    void saveFestival(Festival festival) throws IOException {
        try {
            JSONArray existing = requestArray("/rest/v1/festivals?select=id&id=eq." + encode(festival.id()) + "&limit=1");
            JSONObject body = new JSONObject()
                    .put("id", festival.id())
                    .put("name", festival.name())
                    .put("status", festival.status().name())
                    .put("archived_at", festival.isArchived() ? OffsetDateTime.now().toString() : JSONObject.NULL);
            if (existing.length() > 0) {
                request("PATCH", "/rest/v1/festivals?id=eq." + encode(festival.id()), body.toString(), false);
            } else {
                request("POST", "/rest/v1/festivals", body.toString(), false);
            }
        } catch (JSONException error) {
            throw new IOException("Supabase festival request could not be created.", error);
        }
    }

    void deleteFestival(String festivalId) throws IOException {
        request("DELETE", "/rest/v1/festivals?id=eq." + encode(festivalId), null, false);
        if (requestArray("/rest/v1/festivals?select=id&id=eq." + encode(festivalId) + "&limit=1").length() != 0) {
            throw new IOException("Supabase did not delete the festival. Check group permissions and retry.");
        }
    }

    List<FestivalLineupEntry> festivalLineupEntries() throws IOException {
        return festivalLineupEntriesFromEndpoint("/rest/v1/festival_lineup_entries?select=festival_id,band_id,uploaded_display_name&order=festival_id.asc,uploaded_display_name.asc");
    }

    List<FestivalLineupEntry> festivalLineupEntries(String festivalId) throws IOException {
        return festivalLineupEntriesFromEndpoint("/rest/v1/festival_lineup_entries?select=festival_id,band_id,uploaded_display_name&festival_id=eq."
                + encode(festivalId) + "&order=uploaded_display_name.asc");
    }

    void saveFestivalLineup(String festivalId, List<FestivalLineupEntry> entries) throws IOException {
        request("DELETE", "/rest/v1/festival_lineup_entries?festival_id=eq." + encode(festivalId), null, false);
        if (entries.isEmpty()) {
            return;
        }
        try {
            JSONArray rows = new JSONArray();
            for (FestivalLineupEntry entry : entries) {
                Optional<String> existingBandId = findBandIdByName(entry.band().name());
                String bandId;
                if (existingBandId.isPresent()) {
                    bandId = existingBandId.get();
                } else {
                    saveBand(entry.band());
                    bandId = bandIdFor(entry.band());
                }
                rows.put(new JSONObject()
                        .put("festival_id", festivalId)
                        .put("band_id", bandId)
                        .put("uploaded_display_name", entry.uploadedDisplayName()));
            }
            request("POST", "/rest/v1/festival_lineup_entries", rows.toString(), false);
        } catch (JSONException error) {
            throw new IOException("Supabase festival lineup request could not be created.", error);
        }
    }

    void saveBand(Band band) throws IOException {
        try {
            Optional<JSONObject> existing = findBandRowByName(band.name());
            if (existing.isPresent()) {
                JSONObject body = missingMetadataPatch(existing.get(), band);
                if (!existing.get().optBoolean("active", true)) {
                    body.put("active", true);
                }
                if (body.length() > 0) {
                    request("PATCH", "/rest/v1/bands?id=eq." + encode(existing.get().getString("id")), body.toString(), false);
                }
                return;
            }
            request("POST", "/rest/v1/bands", newBandBody(band).toString(), false);
        } catch (JSONException error) {
            throw new IOException("Supabase band request could not be created.", error);
        }
    }

    static Band toBand(JSONObject row) throws JSONException {
        return new Band(
                row.getString("name"),
                optional(textOrEmpty(row, "biography_html")),
                optional(textOrEmpty(row, "image_url")),
                optional(textOrEmpty(row, "youtube_url")),
                spotifyUrl(textOrEmpty(row, "spotify_artist_id"))
        );
    }

    static Festival toFestival(JSONObject row) throws JSONException {
        return new Festival(
                row.getString("id"),
                row.getString("name"),
                FestivalStatus.valueOf(row.getString("status"))
        );
    }

    static List<FestivalLineupEntry> parseFestivalLineupEntries(JSONArray rows, Map<String, String> bandNamesById) throws JSONException {
        List<FestivalLineupEntry> entries = new ArrayList<>();
        for (int index = 0; index < rows.length(); index++) {
            JSONObject row = rows.getJSONObject(index);
            String bandName = bandNamesById.get(row.getString("band_id"));
            if (bandName != null) {
                entries.add(new FestivalLineupEntry(
                        row.getString("festival_id"),
                        new Band(bandName),
                        row.getString("uploaded_display_name")
                ));
            }
        }
        return entries;
    }

    static String bandIdFor(Band band) {
        return "band-" + java.util.UUID.nameUUIDFromBytes(band.name().getBytes(StandardCharsets.UTF_8));
    }

    static Optional<String> spotifyArtistId(Optional<String> spotifyUrl) {
        return spotifyUrl
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(value -> {
                    int artistMarker = value.indexOf("/artist/");
                    if (artistMarker < 0) {
                        return value;
                    }
                    String id = value.substring(artistMarker + "/artist/".length());
                    int queryIndex = id.indexOf('?');
                    if (queryIndex >= 0) {
                        id = id.substring(0, queryIndex);
                    }
                    int slashIndex = id.indexOf('/');
                    if (slashIndex >= 0) {
                        id = id.substring(0, slashIndex);
                    }
                    return id;
                })
                .filter(value -> !value.isBlank());
    }

    static LocalDateTime toLocalDateTime(String value) {
        if (value.endsWith("Z") || value.contains("+")) {
            return OffsetDateTime.parse(value).toLocalDateTime();
        }
        return LocalDateTime.parse(value);
    }

    private Map<String, String> namesById(String endpoint) throws IOException {
        JSONArray rows = requestArray(endpoint);
        Map<String, String> namesById = new HashMap<>();
        for (int index = 0; index < rows.length(); index++) {
            try {
                JSONObject row = rows.getJSONObject(index);
                namesById.put(row.getString("id"), row.getString("name"));
            } catch (JSONException error) {
                throw new IOException("Supabase lookup row could not be read.", error);
            }
        }
        return namesById;
    }

    private List<FestivalLineupEntry> festivalLineupEntriesFromEndpoint(String endpoint) throws IOException {
        Map<String, String> bandNamesById = namesById("/rest/v1/bands?select=id,name");
        JSONArray rows = requestArray(endpoint);
        try {
            return parseFestivalLineupEntries(rows, bandNamesById);
        } catch (JSONException error) {
            throw new IOException("Supabase festival lineup row could not be read.", error);
        }
    }

    private JSONArray requestArray(String endpoint) throws IOException {
        String response = request(endpoint);
        try {
            return new JSONArray(response);
        } catch (JSONException error) {
            throw new IOException("Supabase response was not a valid JSON array.", error);
        }
    }

    private String request(String endpoint) throws IOException {
        return request("GET", endpoint, null, false);
    }

    String request(String method, String endpoint, String body, boolean upsert) throws IOException {
        return requests.execute(method, endpoint, body, upsert);
    }

    interface RequestExecutor {
        String execute(String method, String endpoint, String body, boolean upsert) throws IOException;
    }

    private SupabaseAuthenticatedRequest.Response send(String method, String endpoint, String body, AuthSession session, boolean upsert) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(SupabaseConfig.url() + endpoint).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setRequestMethod(method);
        connection.setRequestProperty("apikey", SupabaseConfig.anonKey());
        connection.setRequestProperty("Authorization", "Bearer " + session.accessToken());
        connection.setRequestProperty("Content-Type", "application/json");
        if (upsert) {
            connection.setRequestProperty("Prefer", "resolution=merge-duplicates");
        }
        if (body != null) {
            connection.setDoOutput(true);
            try (OutputStream stream = connection.getOutputStream()) {
                stream.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        int status = connection.getResponseCode();
        String response = read(status >= 400 ? connection.getErrorStream() : connection.getInputStream());
        return new SupabaseAuthenticatedRequest.Response(status, response);
    }

    private String read(InputStream input) throws IOException {
        if (input == null) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line);
            }
        }
        return text.toString();
    }

    private static String textOrEmpty(JSONObject row, String field) {
        // Android optString converts JSONObject.NULL to the nonempty string "null".
        return row.isNull(field) ? "" : row.optString(field, "");
    }

    private static Optional<String> optional(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(value);
    }

    private static Optional<String> spotifyUrl(String artistId) {
        if (artistId == null || artistId.isBlank()) {
            return Optional.empty();
        }
        return Optional.of("https://open.spotify.com/artist/" + artistId.trim());
    }

    private Optional<String> findBandIdByName(String name) throws IOException {
        Optional<JSONObject> row = findBandRowByName(name);
        try {
            return row.map(value -> value.optString("id", "")).filter(value -> !value.isBlank());
        } catch (RuntimeException error) {
            throw new IOException("Supabase band lookup response could not be read.", error);
        }
    }

    private Optional<JSONObject> findBandRowByName(String name) throws IOException {
        JSONArray rows = requestArray("/rest/v1/bands?select=id,name,active,biography_html,image_url,youtube_url,spotify_artist_id&name=eq." + encode(name) + "&limit=1");
        try {
            if (rows.length() == 0) {
                return Optional.empty();
            }
            return Optional.of(rows.getJSONObject(0));
        } catch (JSONException error) {
            throw new IOException("Supabase band lookup response could not be read.", error);
        }
    }

    private static Object valueOrNull(Optional<String> value) {
        return value.<Object>map(text -> text).orElse(JSONObject.NULL);
    }

    private static JSONObject newBandBody(Band band) throws JSONException {
        return new JSONObject()
                .put("id", bandIdFor(band))
                .put("name", band.name())
                .put("slug", slug(band.name()))
                .put("biography_html", valueOrNull(band.biography()))
                .put("image_url", valueOrNull(band.imageUrl()))
                .put("youtube_url", valueOrNull(band.youtubeUrl()))
                .put("spotify_artist_id", valueOrNull(spotifyArtistId(band.spotifyUrl())))
                .put("active", true);
    }

    static JSONObject missingMetadataPatch(JSONObject existing, Band band) throws JSONException {
        JSONObject patch = new JSONObject();
        putIfMissing(patch, existing, "biography_html", band.biography());
        putIfMissing(patch, existing, "image_url", band.imageUrl());
        putIfMissing(patch, existing, "youtube_url", band.youtubeUrl());
        putIfMissing(patch, existing, "spotify_artist_id", spotifyArtistId(band.spotifyUrl()));
        return patch;
    }

    private static void putIfMissing(JSONObject patch, JSONObject existing, String field, Optional<String> candidate) throws JSONException {
        if (candidate.isPresent() && textOrEmpty(existing, field).isBlank()) {
            patch.put(field, candidate.get());
        }
    }

    private static String slug(String value) {
        String slug = value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (slug.isBlank()) {
            return "band-" + Integer.toUnsignedString(value.hashCode());
        }
        return slug;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
