package be.wacken.planner;

import be.wacken.planner.domain.*;
import java.util.List;

public interface RatingStateSyncStore extends FestivalAfterRatingRepository {
    record CurrentOpinions(List<PersonalBandRating> legacy,List<be.wacken.planner.application.preferences.api.BandOpinionSnapshot> canonical){
        public CurrentOpinions {legacy=List.copyOf(legacy);canonical=List.copyOf(canonical);if(!legacy.isEmpty()&&!canonical.isEmpty())throw new IllegalArgumentException("Opinion sources must not be mixed.");}
    }
    List<FestivalAfterRating> findPending(String user);
    void acknowledge(FestivalAfterRating expected);
    void mergeRemote(List<FestivalAfterRating> ratings,String user);
    void replaceCurrent(List<PersonalBandRating> ratings,String user);
    default void publishSnapshots(List<FestivalAfterRating> after,CurrentOpinions current,String user){mergeRemote(after,user);replaceOpinions(current,user);}
    default void replaceOpinions(CurrentOpinions snapshot,String user){
        if(!snapshot.canonical().isEmpty())throw new IllegalStateException("Canonical opinion publication is required.");
        replaceCurrent(snapshot.legacy(),user);
    }
}
