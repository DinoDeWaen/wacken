package be.wacken.planner;

import be.wacken.planner.application.FestivalCsvFiles;
import be.wacken.planner.application.ReviewFestivalCsvUseCase;
import be.wacken.planner.domain.*;
import be.wacken.planner.infrastructure.*;
import org.junit.Assume;
import org.junit.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.Assert.*;

/** Requires the disposable PostgreSQL/PostgREST fixture from verify-reviewed-csv-import.sh. */
public final class ReviewedCsvPostgrestIntegrationTest {
    @Test public void importedBandSurvivesRealMasterSync() throws Exception {
        String api=System.getenv("WACKEN_REVIEWED_CSV_API");
        Assume.assumeTrue("Run scripts/verify-reviewed-csv-import.sh",api!=null);
        assertTrue("Only a loopback fixture is permitted",api.startsWith("http://127.0.0.1:"));
        String token=Objects.requireNonNull(System.getenv("WACKEN_REVIEWED_CSV_TOKEN"));
        var client=new SupabaseMasterDataClient((method,endpoint,body,upsert)->{
            var connection=(HttpURLConnection)new URL(api+endpoint.replaceFirst("^/rest/v1", "")).openConnection();
            connection.setRequestMethod(method);
            connection.setRequestProperty("Authorization","Bearer "+token);
            connection.setRequestProperty("Content-Type","application/json");
            connection.setConnectTimeout(10000);connection.setReadTimeout(10000);
            try {
                if(body!=null) {
                    connection.setDoOutput(true);
                    try(var output=connection.getOutputStream()){output.write(body.getBytes(StandardCharsets.UTF_8));}
                }
                int status=connection.getResponseCode();
                try(var input=status>=400?connection.getErrorStream():connection.getInputStream()) {
                    String response=input==null?"":new String(input.readAllBytes(),StandardCharsets.UTF_8);
                    if(status>=400)throw new IOException("Fixture HTTP "+status+": "+response);
                    return response;
                }
            } finally {connection.disconnect();}
        });
        var visible=new SyncedBandRepository(new InMemoryBandRepository(),new SupabaseBandRepository(client));
        visible.syncSourceToCache();
        var festivals=new FestivalRepository() {
            public List<Festival> findAll(){return List.of(Festival.active("wacken-2026","Wacken Open Air 2026"));}
            public void save(Festival festival){throw new UnsupportedOperationException();}
        };
        var lineups=new FestivalLineupRepository() {
            public List<FestivalLineupEntry> findByFestival(String id){return List.of();}
            public void saveAllForFestival(String id,List<FestivalLineupEntry> rows){throw new AssertionError("Unexpected local write");}
        };
        var importer=new ReviewFestivalCsvUseCase(visible,new InMemoryStageRepository(),new InMemoryPerformanceRepository(),
                new InMemoryStageDistanceRepository(),new InMemoryFoodOptionRepository(),festivals,lineups,Runnable::run);
        var review=importer.review(new FestivalCsvFiles("band_id,name\nn,CSV Integration New\n","","","",""));
        var result=importer.applyShared(review,Set.of("BAND:CSV Integration New"),new SupabaseReviewedCsvCommit(client));
        assertTrue(result.errors().toString(),result.success());
        visible.syncSourceToCache();
        assertTrue(visible.findByName("CSV Integration New").isPresent());
        assertTrue(client.festivalLineupEntries("wacken-2026").stream().anyMatch(e->e.band().name().equals("CSV Integration New")));
    }
}
