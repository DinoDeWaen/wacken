package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import org.junit.Test;

public final class OpinionReviewSyncTest {
    private OpinionReviewBatch batch(){var p=new OpinionProposal(UUID.randomUUID().toString(),"me",new CanonicalBand(UUID.randomUUID().toString(),new Band("Band")),Rating.of(3),Rating.of(4),7,8,9,"festival","Festival",UUID.randomUUID().toString(),true);return new OpinionReviewBatch(UUID.randomUUID().toString(),"me",List.of(new OpinionReviewBatch.Choice(p,OpinionReview.Decision.ACCEPT)),Instant.parse("2026-12-06T08:00:00Z"));}
    private static final class Store implements OpinionReviewSync.Store {
        final List<OpinionReviewSync.Retained> rows=new ArrayList<>();boolean publicationBlocked,switched;int publications;
        private void owner(){if(switched)throw new IllegalStateException("Account changed");}
        public List<OpinionReviewSync.Retained> active(String member){owner();return List.copyOf(rows);}
        public void attempt(String member,OpinionReviewBatch batch){owner();replace(batch,OpinionReviewSync.State.UNCERTAIN,Optional.empty());}
        public void confirm(String member,OpinionReviewBatch batch,SupabaseOpinionReviewClient.Receipt receipt){owner();replace(batch,OpinionReviewSync.State.CONFIRMED,Optional.of(receipt));}
        public void publish(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions,List<OpinionProposal> proposals){owner();if(publicationBlocked)throw new IllegalStateException("Local work retained");publications++;for(var row:List.copyOf(rows))if(row.receipt().isPresent())replace(row.batch(),OpinionReviewSync.State.REFRESHED,row.receipt());}
        public void dismiss(String member){owner();if(rows.stream().anyMatch(r->r.state()!=OpinionReviewSync.State.REFRESHED))throw new IllegalStateException("Refresh first");rows.clear();}
        void add(OpinionReviewBatch b){rows.add(new OpinionReviewSync.Retained(b,OpinionReviewSync.State.READY,Optional.empty()));}
        void replace(OpinionReviewBatch b,OpinionReviewSync.State state,Optional<SupabaseOpinionReviewClient.Receipt> receipt){for(int i=0;i<rows.size();i++)if(rows.get(i).batch().equals(b)){rows.set(i,new OpinionReviewSync.Retained(b,state,receipt));return;}throw new AssertionError("Unknown retained request");}
    }
    private static final class Remote implements OpinionReviewSync.Remote {
        final List<OpinionReviewBatch> sent=new ArrayList<>();String failOperation="";List<OpinionProposal> arriving=List.of();
        public void requireModel2(){}
        public SupabaseOpinionReviewClient.Receipt decide(OpinionReviewBatch b)throws IOException{sent.add(b);if(failOperation.equals(b.operationId()))throw new IOException("Unconfirmed network response");var c=b.choices().get(0);return new SupabaseOpinionReviewClient.Receipt(b.operationId(),List.of(new SupabaseOpinionReviewClient.Outcome(c.proposal().proposalId(),c.decision(),SupabaseOpinionReviewClient.Status.APPLIED,OptionalLong.of(8),"")));}
        public List<CanonicalBand> catalog(){return List.of();}public List<BandOpinionSnapshot> opinions(){return List.of();}public List<OpinionProposal> proposals(){return arriving;}
    }
    @Test public void refreshAndReconstructionNeverSendRetainedDecisions()throws Exception{
        var store=new Store();store.add(batch());var remote=new Remote();new OpinionReviewSync(store,remote,"me").refresh();
        assertTrue(remote.sent.isEmpty());assertEquals(OpinionReviewSync.State.READY,store.rows.get(0).state());assertEquals(1,store.publications);
        new OpinionReviewSync(store,remote,"me");assertTrue(remote.sent.isEmpty());
    }
    @Test public void partialInterruptionRetriesOnlyExactUnconfirmedChunksAndNeverIncludesArrivals()throws Exception{
        var store=new Store();var first=batch();var second=batch();store.add(first);store.add(second);var remote=new Remote();remote.failOperation=second.operationId();
        var sync=new OpinionReviewSync(store,remote,"me");try{sync.submitRetained();fail();}catch(IOException expected){}
        assertEquals(OpinionReviewSync.State.CONFIRMED,store.rows.get(0).state());assertEquals(OpinionReviewSync.State.UNCERTAIN,store.rows.get(1).state());assertEquals(0,store.publications);
        remote.failOperation="";remote.arriving=List.of(batch().choices().get(0).proposal());new OpinionReviewSync(store,remote,"me").submitRetained();
        assertEquals(List.of(first,second,second),remote.sent);assertEquals(1,store.publications);assertTrue(store.rows.stream().allMatch(r->r.state()==OpinionReviewSync.State.REFRESHED));
    }
    @Test public void confirmedReceiptSurvivesFailedPublicationAndFreshRefreshDoesNotReplayIt()throws Exception{
        var store=new Store();store.add(batch());store.publicationBlocked=true;var remote=new Remote();var sync=new OpinionReviewSync(store,remote,"me");
        try{sync.submitRetained();fail();}catch(IllegalStateException expected){}
        assertEquals(OpinionReviewSync.State.CONFIRMED,store.rows.get(0).state());assertTrue(store.rows.get(0).receipt().isPresent());
        store.publicationBlocked=false;sync.refresh();assertEquals(1,remote.sent.size());sync.dismiss();assertTrue(store.rows.isEmpty());
    }
    @Test public void accountSwitchCannotSendTheRetainedMembersReview(){
        var store=new Store();store.add(batch());store.switched=true;var remote=new Remote();
        try{new OpinionReviewSync(store,remote,"me").submitRetained();fail();}catch(Exception expected){}
        assertTrue(remote.sent.isEmpty());assertEquals(OpinionReviewSync.State.READY,store.rows.get(0).state());
    }
    @Test public void refreshesFromDifferentServiceInstancesCannotPublishInReverseOrder()throws Exception{
        var firstStarted=new java.util.concurrent.CountDownLatch(1);
        var secondPublished=new java.util.concurrent.CountDownLatch(1);
        var published=new java.util.concurrent.atomic.AtomicReference<String>("");
        var old=batch().choices().get(0).proposal();var newer=batch().choices().get(0).proposal();
        OpinionReviewSync.Store shared=new OpinionReviewSync.Store(){
            public List<OpinionReviewSync.Retained> active(String member){return List.of();}
            public void attempt(String member,OpinionReviewBatch b){throw new AssertionError();}
            public void confirm(String member,OpinionReviewBatch b,SupabaseOpinionReviewClient.Receipt r){throw new AssertionError();}
            public void publish(String member,List<CanonicalBand> c,List<BandOpinionSnapshot> o,List<OpinionProposal> p){published.set(p.get(0).proposalId());if(p.get(0).equals(newer))secondPublished.countDown();}
            public void dismiss(String member){}
        };
        java.util.function.Function<Boolean,OpinionReviewSync.Remote> remote=first->new OpinionReviewSync.Remote(){
            public void requireModel2(){}
            public SupabaseOpinionReviewClient.Receipt decide(OpinionReviewBatch b){throw new AssertionError();}
            public List<CanonicalBand> catalog(){if(first){firstStarted.countDown();try{secondPublished.await(1,java.util.concurrent.TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();throw new AssertionError(e);}}return List.of();}
            public List<BandOpinionSnapshot> opinions(){return List.of();}
            public List<OpinionProposal> proposals(){return List.of(first?old:newer);}
        };
        var pool=java.util.concurrent.Executors.newFixedThreadPool(2);
        try{
            var a=pool.submit(()->{new OpinionReviewSync(shared,remote.apply(true),"me").refresh();return null;});
            assertTrue(firstStarted.await(2,java.util.concurrent.TimeUnit.SECONDS));
            var b=pool.submit(()->{new OpinionReviewSync(shared,remote.apply(false),"me").refresh();return null;});
            a.get(5,java.util.concurrent.TimeUnit.SECONDS);b.get(5,java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(newer.proposalId(),published.get());
        }finally{pool.shutdownNow();}
    }
}
