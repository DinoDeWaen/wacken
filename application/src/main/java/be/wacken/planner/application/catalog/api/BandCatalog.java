package be.wacken.planner.application.catalog.api;

import be.wacken.planner.application.FestivalBandCatalog;
import be.wacken.planner.application.ImportInitialBandListResult;
import java.util.List;

/** Published catalog operations; no member opinion or festival write access. */
public interface BandCatalog {
    ImportInitialBandListResult importBands(List<String> names);
    /** Narrow read capability used by identity review without granting catalog writes. */
    @FunctionalInterface interface Snapshots { FestivalBandCatalog.Snapshot load(); }
}
