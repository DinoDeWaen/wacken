package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.catalog.api.BandCatalog;
import be.wacken.planner.domain.BandRepository;
import java.util.List;

/** Source-compatible catalog entry point. Implementation is owned by Band Catalog. */
public final class ImportInitialBandListUseCase {
    private final BandCatalog catalog;

    public ImportInitialBandListUseCase(BandRepository bands) {
        catalog = ContextServices.catalog(bands);
    }

    public ImportInitialBandListResult importBands(List<String> names) {
        return catalog.importBands(names);
    }
}
