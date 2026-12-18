package be.wacken.planner;

import be.wacken.planner.application.ReviewFestivalCsvUseCase;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class SupabaseReviewedCsvCommit implements ReviewFestivalCsvUseCase.SharedCommit {
    private final SupabaseMasterDataClient client;

    SupabaseReviewedCsvCommit(SupabaseMasterDataClient client) {
        this.client = client;
    }

    @Override public void save(String festivalId, List<ReviewFestivalCsvUseCase.Change> changes,
                               Map<String, String> displayNames) {
        try {
            JSONArray rows = new JSONArray();
            for (var change : changes) {
                rows.put(new JSONObject().put("kind", change.kind()).put("identity", change.identity())
                        .put("before", new JSONObject(change.before())).put("after", new JSONObject(change.after()))
                        .put("display_name", displayNames.getOrDefault(change.identity(), change.identity())));
            }
            String command = new JSONObject().put("p_request_id", UUID.randomUUID().toString())
                    .put("p_festival_id", festivalId).put("p_changes", rows).toString();
            JSONObject response = new JSONObject(client.applyReviewedCsv(command));
            if (!response.optBoolean("success", false)) throw new IllegalStateException("Shared import was not confirmed.");
        } catch (IOException | JSONException failure) {
            throw new IllegalStateException("Shared import failed. Check your connection and permissions, then review again.", failure);
        }
    }
}
