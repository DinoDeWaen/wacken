package be.wacken.planner;

import be.wacken.planner.domain.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

/** Push pending explicit operations before applying complete owner-scoped server snapshots. */
final class RatingStateSync {
    interface Remote {
        void push(FestivalAfterRating rating) throws IOException;
        List<FestivalAfterRating> afterRatings() throws IOException;
        List<PersonalBandRating> currentRatings() throws IOException;
        default RatingStateSyncStore.CurrentOpinions currentOpinions()throws IOException{return new RatingStateSyncStore.CurrentOpinions(currentRatings(),List.of());}
    }
    interface CanonicalRemote extends Remote {
        void push(ReferencedFestivalRating rating) throws IOException;
        List<ReferencedFestivalRating> canonicalAfterRatings() throws IOException;
    }
    // Session-only bridge: Room/pending payloads remain readable by older clients.
    private record LocalKey(String festivalId, String bandName) {}
    private final Map<LocalKey,FestivalRatingReference> references=new HashMap<>();
    private final RatingStateSyncStore cache;
    private final Remote remote;
    private final String user;
    private final FestivalRepository festivals;
    RatingStateSync(RatingStateSyncStore cache, Remote remote, String user) {
        this(cache,remote,user,null);
    }
    RatingStateSync(RatingStateSyncStore cache, Remote remote, String user, FestivalRepository festivals) {
        this.cache=cache;this.remote=remote;this.user=user;this.festivals=festivals;
    }
    void sync() throws IOException {
        for(FestivalAfterRating pending:cache.findPending(user)){
            // A recovered legacy event is evidence to review, not explicit confirmation of a final value.
            if(pending.requiresReview())continue;
            if(!user.equals(pending.userName()))throw new IOException("Cannot sync another member's pending rating.");
            // Keep archived changes for the explicit correction flow.
            if(festivals!=null&&festivals.findAll().stream()
                    .anyMatch(f->f.id().equals(pending.festivalId())&&f.isArchived()))continue;
            FestivalRatingReference reference=references.get(new LocalKey(pending.festivalId(),pending.band().name()));
            if(remote instanceof CanonicalRemote canonical && reference!=null)
                canonical.push(new ReferencedFestivalRating(reference,pending));
            else remote.push(pending); // Unresolved persisted work retains the unique exact-name bridge.
            cache.acknowledge(pending);
        }
        Map<LocalKey,FestivalRatingReference> pulledReferences=new HashMap<>();
        List<FestivalAfterRating> after;
        if(remote instanceof CanonicalRemote canonical){
            after=new ArrayList<>();
            for(ReferencedFestivalRating rating:canonical.canonicalAfterRatings()){
                if(!user.equals(rating.reference().userName()))throw new IOException("Unexpected owner in canonical rating snapshot.");
                var key=new LocalKey(rating.reference().festivalId(),rating.state().band().name());
                FestivalRatingReference previous=pulledReferences.put(key,rating.reference());
                if(previous!=null&&!previous.equals(rating.reference()))throw new IOException("Ambiguous canonical rating snapshot; cached data was kept.");
                after.add(rating.state());
            }
        }else after=remote.afterRatings();
        var current=remote.currentOpinions();
        cache.publishSnapshots(after,current,user);
        references.clear();
        references.putAll(pulledReferences);
    }
}

