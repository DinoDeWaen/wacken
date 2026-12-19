package be.wacken.planner;

import be.wacken.planner.application.FestivalCreationGateway;
import be.wacken.planner.application.AddFestivalResult;
import be.wacken.planner.application.ConfirmedBandLinkCommand;
import be.wacken.planner.application.ConfirmedBandLinkRepository;
import be.wacken.planner.application.ConfirmedBandLink;

import android.content.Context;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import be.wacken.planner.application.ActiveFestivalRatingRepository;
import be.wacken.planner.application.ActiveFestivalAfterRatingRepository;
import be.wacken.planner.application.DeleteFestivalUseCase;
import be.wacken.planner.application.RecoverPendingPlanningRatingUseCase;
import be.wacken.planner.domain.BandRepository;
import be.wacken.planner.domain.FestivalLineupRepository;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.domain.FestivalPlanningRatingRepository;
import be.wacken.planner.domain.FestivalAfterRatingRepository;
import be.wacken.planner.domain.PersonalBandRatingRepository;
import be.wacken.planner.domain.FestivalRepository;
import be.wacken.planner.domain.FoodOptionRepository;
import be.wacken.planner.domain.PersonalBandRatingHistoryRepository;
import be.wacken.planner.domain.PerformanceRepository;
import be.wacken.planner.domain.RatingRepository;
import be.wacken.planner.domain.RealRatingRepository;
import be.wacken.planner.domain.StageDistanceRepository;
import be.wacken.planner.domain.StageRepository;
import be.wacken.planner.domain.SavedFestivalPlanningRating;
import be.wacken.planner.infrastructure.FileBackedBandRepository;
import be.wacken.planner.infrastructure.FileBackedFoodOptionRepository;
import be.wacken.planner.infrastructure.FileBackedPerformanceRepository;
import be.wacken.planner.infrastructure.FileBackedStageDistanceRepository;
import be.wacken.planner.infrastructure.FileBackedStageRepository;
import be.wacken.planner.infrastructure.SyncedBandRepository;
import be.wacken.planner.infrastructure.SyncedFoodOptionRepository;
import be.wacken.planner.infrastructure.SyncedPerformanceRepository;
import be.wacken.planner.infrastructure.SyncedStageDistanceRepository;
import be.wacken.planner.infrastructure.SyncedStageRepository;
import be.wacken.planner.infrastructure.TsvImportTransaction;
import be.wacken.planner.persistence.RoomBandRepository;
import be.wacken.planner.persistence.RoomFestivalLineupRepository;
import be.wacken.planner.persistence.RoomFestivalDeletion;
import be.wacken.planner.persistence.RoomFestivalPlanningRatingRepository;
import be.wacken.planner.persistence.RoomFestivalRepository;
import be.wacken.planner.persistence.RoomFoodOptionRepository;
import be.wacken.planner.persistence.RoomPersonalBandRatingHistoryRepository;
import be.wacken.planner.persistence.RoomPerformanceRepository;
import be.wacken.planner.persistence.RoomRatingRepository;
import be.wacken.planner.persistence.RoomFestivalAfterRatingRepository;
import be.wacken.planner.persistence.RoomPersonalBandRatingRepository;
import be.wacken.planner.persistence.RoomScheduleLockStore;
import be.wacken.planner.persistence.RoomStageDistanceRepository;
import be.wacken.planner.persistence.RoomStageRepository;
import be.wacken.planner.persistence.WackenDatabase;

final class AppRepositories {
    private enum SourceMode {
        SUPABASE,
        TSV_FALLBACK
    }

    private final SyncedBandRepository bands;
    private final SyncedStageRepository stages;
    private final SyncedPerformanceRepository performances;
    private final SyncedStageDistanceRepository distances;
    private final SyncedFoodOptionRepository foodOptions;
    private final FestivalRepository festivals;
    private final FestivalLineupRepository festivalLineups;
    private final FestivalPlanningRatingRepository festivalPlanningRatings;
    private final PersonalBandRatingHistoryRepository personalBandRatings;
    private final RatingRepository ratings;
    private final RealRatingRepository realRatings;
    private final FestivalAfterRatingRepository afterRatings;
    private final PersonalBandRatingRepository currentBandRatings;
    private final RatingStateSync ratingStateSync;
    private final RoomFestivalAfterRatingRepository afterRatingCache;
    private final String scheduleFestivalId;
    private final SyncingFestivalRepository syncingFestivals;
    private final SyncingFestivalLineupRepository syncingFestivalLineups;
    private final SyncingFestivalPlanningRatingRepository syncingPlanningRatings;
    private final RecoverPendingPlanningRatingUseCase pendingPlanningRatingRecovery;
    private final DeleteFestivalUseCase festivalDeletion;
    private final SyncingPersonalBandRatingHistoryRepository syncingPersonalRatings;
    private final SyncingScheduleLockStore syncingScheduleLocks;
    private final ScheduleLockStore scheduleLocks;
    private final RatingSyncLocalStore ratingCache;
    private final RoomFestivalPlanningRatingRepository festivalPlanningRatingCache;
    private final RoomPersonalBandRatingHistoryRepository personalRatingCache;
    private final WackenDatabase database;
    private final SupabaseSessionManager sessionManager;
    private final AuthSession session;
    private final AuthSessionStore authSessionStore;
    private final OpinionServices opinions;
    private final Consumer<Runnable> festivalImportTransaction;
    private final FestivalCreationGateway festivalCreation;
    private final ConfirmedBandLinkRepository confirmedBandLinks;
    private final SupabaseConfirmedBandLinkRepository confirmedBandLinkCache;

    AppRepositories(Context context) {
        this(context, SourceMode.SUPABASE);
    }

    static AppRepositories tsvFallback(Context context) {
        return new AppRepositories(context, SourceMode.TSV_FALLBACK);
    }

    private AppRepositories(Context context, SourceMode sourceMode) {
        Path storageDirectory = context.getFilesDir().toPath();
        WackenDatabase database = WackenDatabase.get(context);
        this.database = database;
        this.festivalImportTransaction = sourceMode == SourceMode.TSV_FALLBACK
                ? new TsvImportTransaction(storageDirectory, database::runInTransaction)
                : null;

        RoomBandRepository bandCache = new RoomBandRepository(database);
        RoomStageRepository stageCache = new RoomStageRepository(database);
        RoomPerformanceRepository performanceCache = new RoomPerformanceRepository(database);
        RoomStageDistanceRepository distanceCache = new RoomStageDistanceRepository(database);
        RoomFoodOptionRepository foodCache = new RoomFoodOptionRepository(database);
        RoomFestivalRepository festivalCache = new RoomFestivalRepository(database);
        RoomFestivalLineupRepository lineupCache = new RoomFestivalLineupRepository(database);
        RoomFestivalPlanningRatingRepository planningRatingCache = new RoomFestivalPlanningRatingRepository(database);
        RoomPersonalBandRatingHistoryRepository personalRatingCache = new RoomPersonalBandRatingHistoryRepository(database);
        RoomRatingRepository ratingCache = new RoomRatingRepository(database);
        this.afterRatingCache = new RoomFestivalAfterRatingRepository(database);
        this.afterRatings = afterRatingCache;
        this.currentBandRatings = new RoomPersonalBandRatingRepository(database);
        AuthSessionStore authSessionStore = new AuthSessionStore(context);
        this.authSessionStore=authSessionStore;
        this.session = authSessionStore.load();
        this.ratingCache = ratingCache;
        festivalCache.seedDefaultActiveFestivalIfEmpty();
        String activeScheduleFestivalId = activeFestivalId(festivalCache);
        this.scheduleFestivalId = activeScheduleFestivalId.isEmpty()
                ? RoomFestivalRepository.DEFAULT_FESTIVAL_ID : activeScheduleFestivalId;
        RoomScheduleLockStore scheduleLockCache = new RoomScheduleLockStore(database, scheduleFestivalId);
        this.festivalPlanningRatingCache = planningRatingCache;
        this.personalRatingCache = personalRatingCache;

        BandRepository bandSource;
        StageRepository stageSource;
        PerformanceRepository performanceSource;
        StageDistanceRepository distanceSource;
        FoodOptionRepository foodSource;
        SupabaseMasterDataClient supabaseMasterDataClient = null;
        SupabaseSessionManager sessionManager = new SupabaseSessionManager(authSessionStore, new SupabaseAuthClient());
        this.sessionManager = sessionManager;
        this.opinions=session.isPresent()?new OpinionServices(database,authSessionStore,sessionManager):null;
        if (sourceMode == SourceMode.SUPABASE) {
            supabaseMasterDataClient = new SupabaseMasterDataClient(sessionManager,session.isPresent()?session.userId():null);
            bandSource = new SupabaseBandRepository(supabaseMasterDataClient);
            stageSource = new SupabaseStageRepository(supabaseMasterDataClient);
            performanceSource = new SupabasePerformanceRepository(supabaseMasterDataClient);
            distanceSource = new SupabaseStageDistanceRepository(supabaseMasterDataClient);
            foodSource = new SupabaseFoodOptionRepository(supabaseMasterDataClient);
        } else {
            bandSource = new FileBackedBandRepository(storageDirectory);
            stageSource = new FileBackedStageRepository(storageDirectory);
            performanceSource = new FileBackedPerformanceRepository(storageDirectory);
            distanceSource = new FileBackedStageDistanceRepository(storageDirectory);
            foodSource = new FileBackedFoodOptionRepository(storageDirectory);
        }

        this.bands = new SyncedBandRepository(bandCache, bandSource);
        this.stages = new SyncedStageRepository(stageCache, stageSource);
        this.performances = new SyncedPerformanceRepository(performanceCache, performanceSource);
        this.distances = new SyncedStageDistanceRepository(distanceCache, distanceSource);
        this.foodOptions = new SyncedFoodOptionRepository(foodCache, foodSource);
        if (sourceMode == SourceMode.SUPABASE && session.isPresent()) {
            this.syncingFestivals = new SyncingFestivalRepository(
                    festivalCache,
                    new SupabaseFestivalRepository(supabaseMasterDataClient)
            );
            this.festivals = syncingFestivals;
            this.syncingFestivalLineups = new SyncingFestivalLineupRepository(
                    lineupCache,
                    new SupabaseFestivalLineupRepository(supabaseMasterDataClient)
            );
            this.festivalLineups = syncingFestivalLineups;
            this.confirmedBandLinkCache = new SupabaseConfirmedBandLinkRepository(supabaseMasterDataClient,database);
            this.confirmedBandLinks = confirmedBandLinkCache;
            SupabaseScheduleLockClient scheduleLockClient = new SupabaseScheduleLockClient(sessionManager, scheduleFestivalId);
            SupabaseFestivalPlanningRatingClient planningRatingRemote = new SupabaseFestivalPlanningRatingClient(sessionManager);
            this.syncingPlanningRatings = new SyncingFestivalPlanningRatingRepository(
                    planningRatingCache,
                    planningRatingRemote,
                    session,
                    festivals
            );
            this.pendingPlanningRatingRecovery = new RecoverPendingPlanningRatingUseCase(
                    planningRatingCache,
                    (festivalId, band) -> planningRatingRemote.hasRating(session, festivalId, band),
                    festivals);
            this.festivalDeletion = new DeleteFestivalUseCase(festivals,
                    new SupabaseFestivalDeletionGateway(supabaseMasterDataClient,
                            new RoomFestivalDeletion(database)::delete));
            this.festivalPlanningRatings = syncingPlanningRatings;
            this.ratings = new ActiveFestivalRatingRepository(festivals, festivalPlanningRatings, session.groupId());
            this.syncingPersonalRatings = new SyncingPersonalBandRatingHistoryRepository(
                    personalRatingCache,
                    new SupabasePersonalBandRatingClient(sessionManager),
                    session,
                    festivals
            );
            this.personalBandRatings = syncingPersonalRatings;
            this.ratingStateSync = new RatingStateSync(afterRatingCache,
                    new SupabaseRatingStateClient(sessionManager, session.userId()), session.userId(), festivals);
            this.syncingScheduleLocks = new SyncingScheduleLockStore(scheduleLockCache, scheduleLockClient, session);
            this.scheduleLocks = syncingScheduleLocks;
        } else {
            this.festivalDeletion = null;
            this.syncingPlanningRatings = null;
            this.pendingPlanningRatingRecovery = null;
            this.syncingPersonalRatings = null;
            this.syncingFestivals = null;
            this.syncingFestivalLineups = null;
            this.confirmedBandLinkCache = null;
            this.confirmedBandLinks = new ConfirmedBandLinkRepository() {
                @Override public Optional<ConfirmedBandLinkCommand> pending(String festivalId,String sourceBandName,String targetBandName) {
                    return Optional.empty();
                }
                @Override public ConfirmedBandLink confirm(ConfirmedBandLinkCommand command) {
                    throw new IllegalStateException("Sign in before confirming an imported-band link.");
                }
                @Override public List<ConfirmedBandLink> findByFestival(String festivalId) { return List.of(); }
            };
            this.festivals = festivalCache;
            this.festivalLineups = lineupCache;
            this.festivalPlanningRatings = planningRatingCache;
            this.ratings = new ActiveFestivalRatingRepository(festivals, festivalPlanningRatings, "local");
            this.personalBandRatings = personalRatingCache;
            this.ratingStateSync = null;
            this.syncingScheduleLocks = null;
            this.scheduleLocks = new ScheduleLockStore.NoOp();
        }

        this.realRatings = new ActiveFestivalAfterRatingRepository(festivals, afterRatings);

        this.festivalCreation = sourceMode == SourceMode.SUPABASE && session.isPresent()
                ? new SupabaseFestivalCreationGateway(supabaseMasterDataClient, new RoomFestivalCreationCache(database))
                : (group, user, festival, uploaded) -> AddFestivalResult.failure("Sign in before adding a group-wide festival.");

        if (sourceMode == SourceMode.TSV_FALLBACK) {
            seedCacheFromSourceIfNeeded(bandCache, stageCache, performanceCache, distanceCache, foodCache);
        }
    }

    be.wacken.planner.application.FestivalCreationGateway festivalCreation() {
        return festivalCreation;
    }

    ConfirmedBandLinkRepository confirmedBandLinks() { return confirmedBandLinks; }

    SupabaseFestivalBandCatalog festivalBandCatalog() {
        if(!session.isPresent()) throw new SupabaseSyncException("Sign in before reviewing festival bands.",null);
        return new SupabaseFestivalBandCatalog(new SupabaseMasterDataClient(sessionManager,session.userId()),
                new be.wacken.planner.persistence.RoomBandAliasRepository(database)::replaceAll);
    }

    void requireReviewMember(String expected) {
        if(!session.isPresent()||!session.userId().equals(expected))
            throw new SupabaseSyncException("Account changed. Sign in and review the bands again.",null);
    }

    BandRepository bands() {
        return bands;
    }

    StageRepository stages() {
        return stages;
    }

    PerformanceRepository performances() {
        return performancesForFestival(activeFestivalId(festivals));
    }

    PerformanceRepository performancesForFestival(String festivalId) {
        return new FestivalScopedPerformanceRepository(performances, festivalId);
    }

    PerformanceRepository performanceImportTarget() {
        return performances;
    }

    Festival deleteFestival(String festivalId) {
        if (festivalDeletion == null) {
            throw new IllegalStateException("Sign in before deleting a festival.");
        }
        return festivalDeletion.delete(festivalId);
    }

    private static String activeFestivalId(FestivalRepository festivals) {
        return festivals.findAll().stream()
                .filter(Festival::isActive)
                .map(Festival::id)
                .findFirst()
                .orElse("");
    }

    StageDistanceRepository distances() {
        return distances;
    }

    FoodOptionRepository foodOptions() {
        return foodOptions;
    }

    Consumer<Runnable> festivalImportTransaction() {
        if (festivalImportTransaction == null) {
            throw new IllegalStateException("Festival CSV transaction requires TSV fallback repositories.");
        }
        return festivalImportTransaction;
    }

    be.wacken.planner.application.ReviewFestivalCsvUseCase reviewLocalFestivalImport() {
        return new be.wacken.planner.application.ReviewFestivalCsvUseCase(bands,stages,performances,
                distances,foodOptions,festivals,festivalLineups,festivalImportTransaction(),()->{
                    // This local store addresses bands by persisted canonical name.
                    var catalog=bands.findAll().stream().sorted(java.util.Comparator.comparing(be.wacken.planner.domain.Band::name))
                        .map(b->new be.wacken.planner.domain.CanonicalBand(b.name(),b)).toList();
                    var aliases=new be.wacken.planner.persistence.RoomBandAliasRepository(database).findAll().stream()
                        .filter(a->catalog.stream().anyMatch(b->b.band().name().equals(a.canonical().band().name())))
                        .map(a->new be.wacken.planner.domain.ConfirmedBandAlias(a.name(),
                            new be.wacken.planner.domain.CanonicalBand(a.canonical().band().name(),a.canonical().band()),a.confirmedBy(),a.confirmedAt())).toList();
                    return new be.wacken.planner.application.FestivalBandCatalog.Snapshot(catalog,aliases);
                });
    }

    be.wacken.planner.application.ReviewFestivalCsvUseCase.SharedCommit sharedCsvCommit() {
        if (!session.isPresent()) throw new SupabaseSyncException("Sign in before importing shared festival data.", null);
        return new SupabaseReviewedCsvCommit(new SupabaseMasterDataClient(sessionManager, session.userId()));
    }

    FestivalRepository festivals() {
        return festivals;
    }

    FestivalLineupRepository festivalLineups() {
        return festivalLineups;
    }

    FestivalPlanningRatingRepository festivalPlanningRatings() {
        return festivalPlanningRatings;
    }

    PersonalBandRatingHistoryRepository personalBandRatings() {
        return personalBandRatings;
    }

    be.wacken.planner.application.ViewBandRatingContextUseCase ratingContext() {
        return new be.wacken.planner.application.ViewBandRatingContextUseCase(bands,festivals,festivalLineups,
                festivalPlanningRatings,afterRatings,currentBandRatings);
    }

    RatingRepository ratings() {
        return ratings;
    }

    RealRatingRepository realRatings() {
        return realRatings;
    }

    FestivalAfterRatingRepository afterRatings() { return afterRatings; }

    PersonalBandRatingRepository currentBandRatings() { return currentBandRatings; }

    be.wacken.planner.domain.RatingCorrectionRepository ratingCorrectionHistory() {
        return new be.wacken.planner.persistence.RoomRatingCorrectionRepository(database);
    }

    be.wacken.planner.application.ArchivedRatingCorrectionUseCase archivedRatingCorrections() {
        return new be.wacken.planner.application.ArchivedRatingCorrectionUseCase(festivals,festivalLineups,correctionGateway());
    }

    private SupabaseArchivedRatingCorrectionGateway correctionGateway() {
        if (!session.isPresent() || ratingStateSync == null) {
            throw new IllegalStateException("Sign in and connect to review an archived correction.");
        }
        return new SupabaseArchivedRatingCorrectionGateway(new SupabaseMasterDataClient(sessionManager,session.userId())::request,
                session.userId(),new SupabaseRatingStateClient(sessionManager,session.userId()),
                new RoomArchivedRatingCorrectionCache(database,session.groupId(),session.userId()));
    }

    boolean hasUnresolvedLegacyRating(String bandName) { return database.ratingStates().hasUnresolvedLegacy(bandName); }

    String scheduleFestivalId() { return scheduleFestivalId; }

    ScheduleLockStore scheduleLocks() {
        return scheduleLocks;
    }

    PendingSyncSummary pendingSyncSummary() {
        if (!session.isPresent()) {
            return PendingSyncSummary.of(0, 0);
        }
        var planning = festivalPlanningRatingCache.findPending(session.groupId(), session.userId());
        var personal = personalRatingCache.findPending(session.userId());
        var after = afterRatingCache.findPending(session.userId());
        var archivedIds = festivals.findAll().stream().filter(Festival::isArchived)
                .map(Festival::id).collect(java.util.stream.Collectors.toSet());
        boolean archivedPending = planning.stream().anyMatch(r -> archivedIds.contains(r.festivalId()))
                || personal.stream().anyMatch(r -> r.festivalId().filter(archivedIds::contains).isPresent())
                || after.stream().anyMatch(r -> archivedIds.contains(r.festivalId()));
        int pendingRatings = ratingCache.findPending(session.groupId(), session.userId()).size()
                + planning.size()
                + personal.size()
                + opinions.pendingCount()
                + (int) after.stream().filter(r -> !r.requiresReview()).count();
        int pendingScheduleChoices = database.scheduleLocks().countPending(session.groupId());
        return PendingSyncSummary.of(pendingRatings, pendingScheduleChoices, archivedPending);
    }

    void syncScheduleLocks() {
        if (syncingScheduleLocks == null) {
            SupabaseDiagnostics.info("schedule_lock_sync", "skipped", "remote_repository=false");
            return;
        }
        try {
            SupabaseDiagnostics.info("schedule_lock_sync", "start", "remote_repository=true");
            for (Festival festival : festivals.findAll()) {
                new SyncingScheduleLockStore(new RoomScheduleLockStore(database, festival.id()),
                        new SupabaseScheduleLockClient(sessionManager, festival.id()), session).pullGroupLocks();
            }
            SupabaseDiagnostics.info("schedule_lock_sync", "success", "remote_repository=true");
        } catch (Exception error) {
            SupabaseDiagnostics.warn("schedule_lock_sync", "failed", "remote_repository=true", error);
            throw new SupabaseSyncException(error.getMessage(), error);
        }
    }

    be.wacken.planner.application.ArchiveActiveFestivalUseCase archiveFestivalUseCase() {
        return new be.wacken.planner.application.ArchiveActiveFestivalUseCase(festivals, festival -> {
            if (!session.isPresent() || ratingStateSync == null) {
                throw new IllegalStateException("Sign in and connect before archiving the festival.");
            }
            syncRatings();
            syncScheduleLocks();
            if (pendingSyncSummary().hasPendingChanges()) {
                throw new IllegalStateException("Sync or recover pending changes before archiving. Cached edits were retained.");
            }
            SupabaseMasterDataClient client = new SupabaseMasterDataClient(sessionManager,session.userId());
            new SupabaseFestivalArchiveGateway(client::request,
                    new SupabaseRatingStateClient(sessionManager, session.userId()),
                    new RoomFestivalArchiveCache(database, session.userId(), () -> pendingSyncSummary().hasPendingChanges()))
                    .archive(festival);
            // The archive is already confirmed; an unavailable review read must not undo that result.
            try { opinions.refreshReview(); }
            catch(Exception unavailable) {
                SupabaseDiagnostics.warn("opinion_review","refresh_failed","archive_saved=true",unavailable);
            }
        });
    }

    void syncRatings() {
        if (syncingPlanningRatings == null) {
            SupabaseDiagnostics.info("ratings_sync", "skipped", "remote_repository=false");
            return;
        }
        try {
            SupabaseDiagnostics.info("ratings_sync", "start", "remote_repository=true");
            syncingPlanningRatings.syncPendingRatings();
            syncingPlanningRatings.pullGroupRatings();
            if (syncingPersonalRatings != null) {
                syncingPersonalRatings.syncPendingEvents();
                syncingPersonalRatings.pullUserEvents();
            }
            if (ratingStateSync != null) ratingStateSync.sync();
            opinions.syncIfAvailable();
            correctionGateway().refreshAudit();
            SupabaseDiagnostics.info("ratings_sync", "success", "remote_repository=true");
        } catch (Exception error) {
            SupabaseDiagnostics.warn("ratings_sync", "failed", "remote_repository=true", error);
            throw new SupabaseSyncException(error.getMessage(), error);
        }
    }

    void recoverPendingWackenRating(SavedFestivalPlanningRating expected) throws IOException {
        if (pendingPlanningRatingRecovery == null) {
            throw new IllegalStateException("Sign in before recovering a pending rating.");
        }
        pendingPlanningRatingRecovery.moveToWacken2026(expected, session.groupId(), session.userId());
    }

    void discardPendingRating(SavedFestivalPlanningRating expected) {
        if (pendingPlanningRatingRecovery == null) {
            throw new IllegalStateException("Sign in before discarding a pending rating.");
        }
        pendingPlanningRatingRecovery.discardPending(expected, session.groupId(), session.userId());
    }

    void syncMasterDataFromSource() {
        try {
            SupabaseDiagnostics.info("master_data_sync", "start", "source=remote_or_assets");
            bands.syncSourceToCache();
            if(syncingFestivals!=null) festivalBandCatalog().refreshAliases();
            if (syncingFestivals != null) {
                syncingFestivals.syncSourceToCache();
            }
            if (syncingFestivalLineups != null) {
                syncingFestivalLineups.syncSourceToCache();
            }
            if (confirmedBandLinkCache != null) confirmedBandLinkCache.syncFromSource();
            stages.syncSourceToCache();
            performances.syncSourceToCache();
            distances.syncSourceToCache();
            foodOptions.syncSourceToCache();
            SupabaseDiagnostics.info("master_data_sync", "success", "source=remote_or_assets");
        } catch (RuntimeException error) {
            SupabaseDiagnostics.warn("master_data_sync", "failed", "source=remote_or_assets", error);
            throw error;
        }
    }

    private void seedCacheFromSourceIfNeeded(
            RoomBandRepository bandCache,
            RoomStageRepository stageCache,
            RoomPerformanceRepository performanceCache,
            RoomStageDistanceRepository distanceCache,
            RoomFoodOptionRepository foodCache
    ) {
        if (bandCache.isEmpty()) {
            bands.syncSourceToCache();
        }
        if (stageCache.isEmpty()) {
            stages.syncSourceToCache();
        }
        if (performanceCache.isEmpty()) {
            performances.syncSourceToCache();
        }
        if (distanceCache.isEmpty()) {
            distances.syncSourceToCache();
        }
        if (foodCache.isEmpty()) {
            foodOptions.syncSourceToCache();
        }
    }
}
