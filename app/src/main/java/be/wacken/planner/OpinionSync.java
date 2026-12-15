package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.CanonicalBand;
import java.io.IOException;
import java.time.Clock;
import java.util.*;

/** Push immutable direct edits before atomically publishing a complete current read. */
final class OpinionSync {
    interface Remote {
        void requireModel2()throws IOException;
        SupabaseBandOpinionClient.WriteReceipt push(PendingOpinionOperation operation)throws IOException;
        List<CanonicalBand> catalog()throws IOException;
        List<BandOpinionSnapshot> opinions()throws IOException;
    }
    private final OpinionSyncStore store;
    private final Remote remote;
    private final String member;
    private final Clock clock;
    OpinionSync(OpinionSyncStore store,Remote remote,String member){this(store,remote,member,Clock.systemUTC());}
    OpinionSync(OpinionSyncStore store,Remote remote,String member,Clock clock){
        this.store=Objects.requireNonNull(store);this.remote=Objects.requireNonNull(remote);this.member=Objects.requireNonNull(member);this.clock=Objects.requireNonNull(clock);
    }
    synchronized void sync()throws IOException {
        remote.requireModel2();
        for(Optional<PendingOpinionOperation> next=store.nextToSend(member);next.isPresent();next=store.nextToSend(member)){
            var operation=next.orElseThrow();
            if(!member.equals(operation.userName()))throw new IOException("Another member's opinion operation cannot be sent.");
            var receipt=remote.push(operation);
            if(!operation.operationId().equals(receipt.operationId()))throw new IOException("The opinion response did not confirm the retained operation.");
            if(receipt.status()==SupabaseBandOpinionClient.WriteStatus.APPLIED){
                if(receipt.appliedRevision().isEmpty())throw new IOException("The opinion confirmation did not include its revision.");
                store.acknowledge(member,operation,receipt.appliedRevision().getAsLong());
            }else store.markConflict(member,operation,receipt.conflictReason());
        }
        pull();
    }
    synchronized void refresh()throws IOException {remote.requireModel2();pull();}
    private void pull()throws IOException {
        var catalog=remote.catalog();var opinions=remote.opinions();
        if(opinions.stream().anyMatch(r->!member.equals(r.opinion().userName())))throw new IOException("Unexpected opinion owner; cached work was retained.");
        store.mergeServerSnapshot(member,catalog,opinions);
    }
    synchronized void resolve(CanonicalBand band,boolean keepLocal)throws IOException {
        remote.requireModel2();pull();
        store.resolveConflict(member,band,keepLocal,UUID.randomUUID().toString(),clock.instant());
        if(keepLocal)sync();
    }
}
