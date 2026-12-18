package be.wacken.planner.infrastructure;

import be.wacken.planner.application.FestivalCsvFiles;
import be.wacken.planner.application.ReviewFestivalCsvUseCase;
import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.domain.FestivalLineupEntry;
import be.wacken.planner.domain.FestivalLineupRepository;
import be.wacken.planner.domain.FestivalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvImportMasterSyncRegressionTest {
    @TempDir Path directory;

    @Test
    void importedBandRemainsVisibleAfterMasterDataSync() {
        var cache = new InMemoryBandRepository();
        var master = new InMemoryBandRepository();
        var known = new Band("Known");
        master.save(known);
        var visibleBands = new SyncedBandRepository(cache, master);
        visibleBands.syncSourceToCache();

        // Review reads the local cache. Shared commits must update the master source.
        var importBands = new SyncedBandRepository(cache, new FileBackedBandRepository(directory));
        var festivals = new FestivalRepository() {
            public List<Festival> findAll() { return List.of(Festival.active("active", "Summer breeze")); }
            public void save(Festival festival) { throw new UnsupportedOperationException(); }
        };
        var lineups = new FestivalLineupRepository() {
            private final Map<String, List<FestivalLineupEntry>> entries = new HashMap<>();
            public void saveAllForFestival(String id, List<FestivalLineupEntry> rows) { entries.put(id, List.copyOf(rows)); }
            public List<FestivalLineupEntry> findByFestival(String id) { return entries.getOrDefault(id, List.of()); }
        };
        var importer = new ReviewFestivalCsvUseCase(importBands, new InMemoryStageRepository(),
                new InMemoryPerformanceRepository(), new InMemoryStageDistanceRepository(),
                new InMemoryFoodOptionRepository(), festivals, lineups, Runnable::run);
        var review = importer.review(new FestivalCsvFiles("band_id,name\nn,New band\n", "", "", "", ""));
        assertTrue(importer.applyShared(review, Set.of("BAND:New band"), (festival, changes, names) -> {
            for (var change : changes) {
                if (change.kind().equals("BAND")) master.save(new Band(change.after().get("name")));
            }
        }).success());

        visibleBands.syncSourceToCache();

        assertTrue(visibleBands.findByName("New band").isPresent(),
                "Imported band must remain visible after master data sync");
    }
}
