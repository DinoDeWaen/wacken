package be.wacken.planner;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.FestivalPlanningRatingRepository;
import be.wacken.planner.domain.FestivalRepository;
import be.wacken.planner.domain.Rating;
import be.wacken.planner.domain.SavedFestivalPlanningRating;

final class SyncingFestivalPlanningRatingRepository implements FestivalPlanningRatingRepository {
    private final FestivalPlanningRatingSyncLocalStore cache;
    private final SupabaseFestivalPlanningRatingRemote remote;
    private final AuthSession session;
    private final FestivalRepository festivals;

    SyncingFestivalPlanningRatingRepository(FestivalPlanningRatingSyncLocalStore cache, SupabaseFestivalPlanningRatingRemote remote, AuthSession session, FestivalRepository festivals) {
        this.cache = cache;
        this.remote = remote;
        this.session = session;
        this.festivals = festivals;
    }

    @Override
    public void save(String groupId, String userName, String festivalId, Band band, Rating rating) {
        cache.save(groupId, userName, festivalId, band, rating);
    }

    @Override
    public Optional<Rating> findByUserFestivalAndBand(String userName, String festivalId, Band band) {
        return cache.findByUserFestivalAndBand(userName, festivalId, band);
    }

    @Override
    public List<SavedFestivalPlanningRating> findByFestival(String festivalId) {
        return cache.findByFestival(festivalId);
    }

    @Override
    public List<SavedFestivalPlanningRating> findAll() {
        return cache.findAll();
    }

    void syncPendingRatings() throws IOException {
        for (SavedFestivalPlanningRating rating : cache.findPending(session.groupId(), session.userId())) {
            var festival = festivals.findAll().stream()
                    .filter(candidate -> candidate.id().equals(rating.festivalId())).findFirst();
            if (festival.isEmpty()) {
                throw new MissingFestivalPlanningRatingException(rating);
            }
            // Archived edits require explicit audited correction. Keep them pending
            // while allowing the remaining active-festival ratings to sync.
            if (festival.orElseThrow().isArchived()) continue;
            remote.pushRating(session, rating);
            cache.saveSynced(rating);
        }
    }

    void pullGroupRatings() throws IOException {
        var pending = cache.findPending(session.groupId(), session.userId());
        for (SavedFestivalPlanningRating rating : remote.pullGroupRatings(session)) {
            if (pending.stream().anyMatch(local -> local.groupId().equals(rating.groupId())
                    && local.userName().equals(rating.userName())
                    && local.festivalId().equals(rating.festivalId()) && local.band().equals(rating.band()))) continue;
            cache.saveSynced(rating);
        }
    }
}
