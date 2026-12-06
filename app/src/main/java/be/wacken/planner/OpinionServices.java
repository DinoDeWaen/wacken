package be.wacken.planner;

import android.content.Context;
import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import be.wacken.planner.persistence.*;
import java.io.IOException;
import java.time.Clock;
import java.util.List;

/** Opinion assembly deliberately has no festival repository or default festival creation. */
final class OpinionServices {
    private final AuthSessionRepository sessions;
    private final WackenDatabase database;
    private final String member;
    private final RoomOpinionEditingStore store;
    private final OpinionEditing editing;
    private final OpinionSync sync;
    private final SupabaseBandOpinionClient remote;
    private final OpinionReviewJournal reviews;
    private final OpinionReview review;
    private final OpinionReviewSync reviewSync;
    OpinionServices(Context context) {
        this(WackenDatabase.get(context),new AuthSessionStore(context));
    }
    private OpinionServices(WackenDatabase database,AuthSessionStore sessions) {
        this(database,sessions,new SupabaseSessionManager(sessions,new SupabaseAuthClient()));
    }
    OpinionServices(WackenDatabase database,AuthSessionRepository sessions,SupabaseSessionManager manager) {
        this.database=database;this.sessions=sessions;var session=sessions.load();
        if(!session.isPresent())throw new DomainValidationException("Sign in to edit your overall band opinions.");
        member=session.userId();
        store=new RoomOpinionEditingStore(database,()->{var current=sessions.load();return current.isPresent()?current.userId():"";});
        editing=ContextServices.opinionEditing(store,Clock.systemUTC());
        remote=new SupabaseBandOpinionClient(manager,member);
        sync=new OpinionSync(store,remote,member);
        java.util.function.Supplier<String> actor=()->{var current=sessions.load();return current.isPresent()?current.userId():"";};
        reviews=new OpinionReviewJournal(new RoomOpinionReviewStorage(database,actor),actor);
        review=ContextServices.opinionReview(reviews,Clock.systemUTC());
        var reviewClient=new SupabaseOpinionReviewClient(new SupabaseMasterDataClient(manager,member)::request,member);
        reviewSync=new OpinionReviewSync(reviews,new OpinionReviewSync.Remote(){
            public void requireModel2()throws IOException{remote.requireModel2();}
            public SupabaseOpinionReviewClient.Receipt decide(OpinionReviewBatch batch)throws IOException{return reviewClient.decide(batch);}
            public List<CanonicalBand> catalog()throws IOException{return remote.catalog();}
            public List<BandOpinionSnapshot> opinions()throws IOException{return remote.opinions();}
            public List<OpinionProposal> proposals()throws IOException{return reviewClient.proposals();}
        },member);
    }
    boolean actorMatches(){var current=sessions.load();return current.isPresent()&&member.equals(current.userId());}
    String member(){return member;}
    List<CanonicalBand> catalog(){return store.catalog(member);}
    OpinionEditing.State view(CanonicalBand band){return editing.view(member,band);}
    void set(CanonicalBand band,int value){editing.set(member,band,value);}
    void sync()throws IOException{sync.sync();reviewSync.refresh();}
    void syncIfAvailable()throws IOException{
        int version;
        try{version=remote.modelVersion();}catch(IOException unavailable){if(pendingCount()>0)throw unavailable;return;}
        if(version==0&&pendingCount()==0)return;
        sync();
    }
    void refresh()throws IOException{sync.refresh();}
    void resolve(CanonicalBand band,boolean keepLocal)throws IOException{sync.resolve(band,keepLocal);}
    int pendingCount(){return store.pendingCount(member)+reviews.active(member).stream().filter(r->r.state()!=OpinionReviewSync.State.REFRESHED).mapToInt(r->r.batch().choices().size()).sum();}
    OpinionReviewPresentation.Snapshot reviewSnapshot(){return OpinionReviewPresentation.present(reviews.proposals(member),reviews.active(member),band->editing.view(member,band));}
    void retainDecision(OpinionProposal proposal,OpinionReview.Decision decision){review.decide(member,proposal,decision);}
    void retainAcceptAll(List<OpinionProposal> reviewed){review.acceptAll(member,reviewed);}
    void submitReview()throws IOException{reviewSync.submitRetained();}
    void refreshReview()throws IOException{reviewSync.refresh();}
    void dismissReview(){reviewSync.dismiss();}
    String exportCsv(){return database.runInTransaction(()->{
        if(!actorMatches())throw new DomainValidationException("Account changed. Reopen export for your current account.");
        var lifecycle=new be.wacken.planner.application.ExportRatingLifecycleCsvUseCase(new RoomBandRepository(database),new RoomFestivalRepository(database),
            new RoomFestivalLineupRepository(database),new RoomFestivalPlanningRatingRepository(database),new RoomFestivalAfterRatingRepository(database),
            new RoomPersonalBandRatingRepository(database),new RoomPersonalBandRatingHistoryRepository(database),new RoomRatingCorrectionRepository(database));
        var source=new RoomOpinionExportSource(database,()->{var current=sessions.load();return current.isPresent()?current.userId():"";});
        String csv=new be.wacken.planner.application.ExportRatingsWithProposalsCsvUseCase(lifecycle,source).export(member);
        if(!actorMatches())throw new DomainValidationException("Account changed. Export was cancelled.");return csv;
    });}
}
