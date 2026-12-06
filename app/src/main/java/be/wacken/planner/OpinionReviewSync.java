package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.CanonicalBand;
import java.io.IOException;
import java.util.*;

/** Retained review decisions send only after an explicit action. Refresh and construction are read-only. */
final class OpinionReviewSync {
    enum State { READY, UNCERTAIN, CONFIRMED, REFRESHED }
    record Retained(OpinionReviewBatch batch,State state,Optional<SupabaseOpinionReviewClient.Receipt> receipt) {
        Retained {Objects.requireNonNull(batch);Objects.requireNonNull(state);Objects.requireNonNull(receipt);
            if((state==State.CONFIRMED||state==State.REFRESHED)!=receipt.isPresent())throw new IllegalArgumentException("Retained confirmation state and receipt disagree.");
            if(receipt.isPresent()&&!receipt.orElseThrow().operationId().equals(batch.operationId()))throw new IllegalArgumentException("The retained receipt belongs to another review.");}
    }
    interface Store {
        List<Retained> active(String member);
        void attempt(String member,OpinionReviewBatch batch);
        void confirm(String member,OpinionReviewBatch batch,SupabaseOpinionReviewClient.Receipt receipt);
        void publish(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions,List<OpinionProposal> proposals);
        void dismiss(String member);
    }
    interface Remote {
        void requireModel2()throws IOException;
        SupabaseOpinionReviewClient.Receipt decide(OpinionReviewBatch batch)throws IOException;
        List<CanonicalBand> catalog()throws IOException;
        List<BandOpinionSnapshot> opinions()throws IOException;
        List<OpinionProposal> proposals()throws IOException;
    }
    // Every assembly for a member shares one network/read/publication sequence.
    // Serializing the complete pull also orders removals and remote-device decisions,
    // for which a client-only proposal tombstone cannot establish freshness.
    private static final java.util.concurrent.ConcurrentMap<String,Object> MEMBER_IO=new java.util.concurrent.ConcurrentHashMap<>();
    private final Store store;
    private final Remote remote;
    private final String member;
    OpinionReviewSync(Store store,Remote remote,String member){this.store=Objects.requireNonNull(store);this.remote=Objects.requireNonNull(remote);if(member==null||member.isBlank())throw new IllegalArgumentException("A reviewer is required.");this.member=member;}
    void submitRetained()throws IOException {synchronized(MEMBER_IO.computeIfAbsent(member,key->new Object())){submitInside();}}
    private void submitInside()throws IOException {
        var retained=store.active(member);remote.requireModel2();
        for(var row:retained){
            var batch=row.batch();if(!member.equals(batch.member()))throw new IOException("Another member's retained review cannot be sent.");
            if(row.state()==State.CONFIRMED||row.state()==State.REFRESHED)continue;
            store.attempt(member,batch);
            var receipt=remote.decide(batch);
            if(!batch.operationId().equals(receipt.operationId())||receipt.outcomes().size()!=batch.choices().size())throw new IOException("The response did not confirm the retained review.");
            for(int i=0;i<receipt.outcomes().size();i++)if(!batch.choices().get(i).proposal().proposalId().equals(receipt.outcomes().get(i).proposalId())||batch.choices().get(i).decision()!=receipt.outcomes().get(i).decision())throw new IOException("The review result belongs to a different choice.");
            // Commit the immutable receipt before any later read/publication can fail.
            store.confirm(member,batch,receipt);
        }
        pull();
    }
    void refresh()throws IOException {synchronized(MEMBER_IO.computeIfAbsent(member,key->new Object())){store.active(member);remote.requireModel2();pull();}}
    private void pull()throws IOException {
        var catalog=remote.catalog();var opinions=remote.opinions();var proposals=remote.proposals();
        if(opinions.stream().anyMatch(r->!member.equals(r.opinion().userName()))||proposals.stream().anyMatch(r->!member.equals(r.member())))throw new IOException("Unexpected review owner; retained context was kept.");
        store.publish(member,catalog,opinions,proposals);
    }
    synchronized void dismiss(){store.dismiss(member);}
}
