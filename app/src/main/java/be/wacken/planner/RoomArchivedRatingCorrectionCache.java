package be.wacken.planner;

import be.wacken.planner.domain.*;
import be.wacken.planner.persistence.*;
import java.util.*;

/** Correction acknowledgement, explicit pending recovery and audit publish together. */
final class RoomArchivedRatingCorrectionCache implements SupabaseArchivedRatingCorrectionGateway.Cache {
    private final WackenDatabase database;
    private final String group,user;
    RoomArchivedRatingCorrectionCache(WackenDatabase database,String group,String user){
        this.database=database;this.group=group;this.user=user;
    }
    @Override public SupabaseArchivedRatingCorrectionGateway.Pending capture(ArchivedRatingReview expected){
        var references=database.opinions().referencesNamed(expected.band().name());
        if(references.size()!=1)throw new IllegalStateException("Refresh the canonical correction target before saving.");
        return capture(expected,references.get(0).bandId);
    }
    @Override public SupabaseArchivedRatingCorrectionGateway.Pending capture(ArchivedRatingReview expected,String canonical){
        if(canonical==null||canonical.isBlank())throw new IllegalStateException("A canonical correction target is required.");
        return database.runInTransaction(()->pending(expected,canonical));
    }
    static void guard(ArchivedRatingKind kind,String bandId,String name,List<RoomPendingOpinionOperation> operations){
        if(kind==ArchivedRatingKind.AFTER&&operations.stream().anyMatch(row->row.bandId.equals(bandId)&&!row.state.equals("RESOLVED")))
            throw new IllegalStateException("Sync or resolve the pending overall opinion before correcting this band's performance. Local work was retained.");
    }
    private SupabaseArchivedRatingCorrectionGateway.Pending pending(ArchivedRatingReview target,String canonical){
        guard(target.kind(),canonical,target.band().name(),database.opinions().operations(user));
        var after=database.ratingStates().after(user,target.festivalId(),target.band().name());
        var planning=database.festivalPlanningRatings().findExact(group,user,target.festivalId(),target.band().name());
        return new SupabaseArchivedRatingCorrectionGateway.Pending(
                after!=null&&"PENDING".equals(after.syncStatus)?after.operationId:null,
                planning!=null&&"PENDING".equals(planning.syncStatus)?planning.value:null,canonical);
    }
    @Override public void apply(SupabaseArchivedRatingCorrectionGateway.Snapshot snapshot){
        ArchivedRatingReview current=snapshot.current();
        RatingCorrection audit=snapshot.receipt();
        if(!user.equals(current.userName())||!user.equals(audit.userName())
                ||!current.festivalId().equals(audit.festivalId())||!current.band().name().equals(audit.band().name())
                ||current.kind()!=audit.kind())throw new IllegalStateException("Correction snapshot belongs to another target.");
        database.runInTransaction(()->{
            String canonical=snapshot.pending().bandId();
            if(canonical==null){var refs=database.opinions().referencesNamed(current.band().name());if(refs.size()==1)canonical=refs.get(0).bandId;}
            if(canonical==null&&current.kind()==ArchivedRatingKind.AFTER)throw new IllegalStateException("Refresh the canonical correction target before recovery.");
            var now=pending(current,canonical);
            if(current.kind()==ArchivedRatingKind.AFTER){
                if(!Objects.equals(now.afterOperation(),snapshot.pending().afterOperation()))
                    throw new IllegalStateException("A newer after-rating remains pending. Review it before retrying.");
                if(now.afterOperation()!=null){
                    database.ratingStates().acknowledge(user,current.festivalId(),current.band().name(),now.afterOperation());
                    // Keep the original offline fact/date; explicit correction resolves its upload.
                    database.personalBandRatingEvents().resolveReviewedPending(user,current.festivalId(),current.band().name(),now.afterOperation());
                }
            }else{
                if(!Objects.equals(now.planningValue(),snapshot.pending().planningValue()))
                    throw new IllegalStateException("A newer planning rating remains pending. Review it before retrying.");
                new RoomFestivalPlanningRatingRepository(database).saveSynced(new SavedFestivalPlanningRating(
                        group,user,current.festivalId(),current.band(),Rating.of(current.value())));
            }
            var ratings=new RoomFestivalAfterRatingRepository(database);
            ratings.mergeRemote(snapshot.after(),user);
            ratings.replaceOpinions(snapshot.opinions(),user);
            if(current.kind()==ArchivedRatingKind.AFTER){
                snapshot.after().stream().filter(a->a.userName().equals(user)
                        &&a.festivalId().equals(current.festivalId())&&a.band().name().equals(current.band().name()))
                    .filter(a->a.rating().value()>0).findFirst().ifPresent(a->
                        new RoomPersonalBandRatingHistoryRepository(database).saveSynced(new PersonalBandRatingEvent(
                            a.operationId(),user,a.band(),Optional.of(a.festivalId()),a.rating(),a.recordedAt(),Optional.of(audit.festivalName()))));
            }
            new RoomRatingCorrectionRepository(database).append(audit);
        });
    }
    @Override public void appendAudits(List<RatingCorrection> audits){
        if(audits.stream().anyMatch(a->!user.equals(a.userName())))throw new IllegalStateException("Audit belongs to another member.");
        database.runInTransaction(()->{
            var repository=new RoomRatingCorrectionRepository(database);
            audits.forEach(repository::append);
        });
    }
}
