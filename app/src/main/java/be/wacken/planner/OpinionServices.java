package be.wacken.planner;

import android.content.Context;
import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.preferences.api.OpinionEditing;
import be.wacken.planner.domain.*;
import be.wacken.planner.persistence.*;
import java.io.IOException;
import java.time.Clock;
import java.util.List;

/** Opinion assembly deliberately has no festival repository or default festival creation. */
final class OpinionServices {
    private final AuthSessionRepository sessions;
    private final String member;
    private final RoomOpinionEditingStore store;
    private final OpinionEditing editing;
    private final OpinionSync sync;
    private final SupabaseBandOpinionClient remote;
    OpinionServices(Context context) {
        this(WackenDatabase.get(context),new AuthSessionStore(context));
    }
    private OpinionServices(WackenDatabase database,AuthSessionStore sessions) {
        this(database,sessions,new SupabaseSessionManager(sessions,new SupabaseAuthClient()));
    }
    OpinionServices(WackenDatabase database,AuthSessionRepository sessions,SupabaseSessionManager manager) {
        this.sessions=sessions;var session=sessions.load();
        if(!session.isPresent())throw new DomainValidationException("Sign in to edit your overall band opinions.");
        member=session.userId();
        store=new RoomOpinionEditingStore(database,()->{var current=sessions.load();return current.isPresent()?current.userId():"";});
        editing=ContextServices.opinionEditing(store,Clock.systemUTC());
        remote=new SupabaseBandOpinionClient(manager,member);
        sync=new OpinionSync(store,remote,member);
    }
    boolean actorMatches(){var current=sessions.load();return current.isPresent()&&member.equals(current.userId());}
    String member(){return member;}
    List<CanonicalBand> catalog(){return store.catalog(member);}
    OpinionEditing.State view(CanonicalBand band){return editing.view(member,band);}
    void set(CanonicalBand band,int value){editing.set(member,band,value);}
    void sync()throws IOException{sync.sync();}
    void syncIfAvailable()throws IOException{
        int version;
        try{version=remote.modelVersion();}catch(IOException unavailable){if(pendingCount()>0)throw unavailable;return;}
        if(version==0&&pendingCount()==0)return;
        sync();
    }
    void refresh()throws IOException{sync.refresh();}
    void resolve(CanonicalBand band,boolean keepLocal)throws IOException{sync.resolve(band,keepLocal);}
    int pendingCount(){return store.pendingCount(member);}
}
