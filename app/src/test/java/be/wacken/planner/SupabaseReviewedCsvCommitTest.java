package be.wacken.planner;

import be.wacken.planner.application.ReviewFestivalCsvUseCase;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public final class SupabaseReviewedCsvCommitTest {
    @Test public void sendsOnlyAcceptedChangesToTheTransactionalRpc() throws Exception {
        AtomicReference<String> body = new AtomicReference<>();
        var client = new SupabaseMasterDataClient((method, endpoint, payload, upsert) -> {
            assertEquals("POST", method);
            assertEquals("/rest/v1/rpc/apply_reviewed_festival_csv", endpoint);
            assertFalse(upsert);
            body.set(payload);
            return "{\"success\":true}";
        });
        var change = new ReviewFestivalCsvUseCase.Change("BAND:New", "BAND", "New", Map.of(), Map.of("name", "New"), List.of());
        new SupabaseReviewedCsvCommit(client).save("active", List.of(change), Map.of("New", "NEW"));
        JSONObject command = new JSONObject(body.get());
        assertEquals("active", command.getString("p_festival_id"));
        assertEquals("NEW", command.getJSONArray("p_changes").getJSONObject(0).getString("display_name"));
        assertEquals("New", command.getJSONArray("p_changes").getJSONObject(0).getJSONObject("after").getString("name"));
    }

    @Test public void failedRemoteWriteIsReported() {
        var client = new SupabaseMasterDataClient((method, endpoint, body, upsert) -> { throw new IOException("offline"); });
        var change = new ReviewFestivalCsvUseCase.Change("BAND:New", "BAND", "New", Map.of(), Map.of("name", "New"), List.of());
        assertThrows(IllegalStateException.class, () -> new SupabaseReviewedCsvCommit(client).save("active", List.of(change), Map.of()));
    }
}
