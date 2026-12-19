package be.wacken.planner;

import java.io.IOException;
import java.util.List;

import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.FestivalRepository;
import be.wacken.planner.domain.PersonalBandRatingEvent;
import be.wacken.planner.domain.PersonalBandRatingHistoryRepository;

final class SyncingPersonalBandRatingHistoryRepository implements PersonalBandRatingHistoryRepository {
    private final PersonalBandRatingSyncLocalStore cache;
    private final SupabasePersonalBandRatingRemote remote;
    private final AuthSession session;
    private final FestivalRepository festivals;

    SyncingPersonalBandRatingHistoryRepository(PersonalBandRatingSyncLocalStore cache, SupabasePersonalBandRatingRemote remote, AuthSession session) {
        this(cache,remote,session,null);
    }

    SyncingPersonalBandRatingHistoryRepository(PersonalBandRatingSyncLocalStore cache, SupabasePersonalBandRatingRemote remote, AuthSession session, FestivalRepository festivals) {
        this.cache = cache;
        this.remote = remote;
        this.session = session;
        this.festivals = festivals;
    }

    @Override
    public void save(PersonalBandRatingEvent event) {
        cache.save(event);
    }

    @Override
    public List<PersonalBandRatingEvent> findByUser(String userName) {
        return cache.findByUser(userName);
    }

    @Override
    public List<PersonalBandRatingEvent> findByUserAndBand(String userName, Band band) {
        return cache.findByUserAndBand(userName, band);
    }

    @Override
    public List<PersonalBandRatingEvent> findByUserAndFestival(String userName, String festivalId) {
        return cache.findByUserAndFestival(userName, festivalId);
    }

    void syncPendingEvents() throws IOException {
        for (PersonalBandRatingEvent event : cache.findPending(session.userId())) {
            if (festivals != null && event.festivalId().isPresent() && festivals.findAll().stream()
                    .anyMatch(f -> f.id().equals(event.festivalId().orElseThrow()) && f.isArchived())) continue;
            remote.pushEvent(session, event);
            cache.saveSynced(event);
        }
    }

    void pullUserEvents() throws IOException {
        var pendingIds = cache.findPending(session.userId()).stream()
                .map(SupabasePersonalBandRatingClient::remoteEventId).collect(java.util.stream.Collectors.toSet());
        for (PersonalBandRatingEvent event : remote.pullUserEvents(session)) {
            if (!pendingIds.contains(event.id())) cache.saveSynced(event);
        }
    }
}
