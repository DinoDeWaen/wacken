package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import org.junit.Test;

public final class OpinionSyncTest {
    private final String user="member";
    private final List<String> calls=new ArrayList<>();
    private final PendingOpinionOperation pending=new PendingOpinionOperation(1,"aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1",user,"band","Band",Rating.of(3),
        Instant.parse("2026-12-05T20:00:00Z"),OptionalLong.of(0),Optional.empty(),true,PendingOpinionOperation.Status.PENDING,OptionalLong.empty());
    private boolean queued=true;
    private final OpinionSyncStore store=new OpinionSyncStore(){
        public Optional<PendingOpinionOperation> nextToSend(String member){return queued?Optional.of(pending):Optional.empty();}
        public void acknowledge(String member,PendingOpinionOperation expected,long revision){assertEquals(pending,expected);calls.add("ack");queued=false;}
        public void markConflict(String member,PendingOpinionOperation expected,String reason){assertEquals(pending,expected);calls.add("conflict");queued=false;}
        public void mergeServerSnapshot(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions){calls.add("merge");}
        public void resolveConflict(String member,CanonicalBand band,boolean keep,String operation,Instant time){calls.add("resolve");}
    };
    private OpinionSync.Remote remote(boolean offline,boolean conflict,boolean wrongOperation){
        return new OpinionSync.Remote(){
            public void requireModel2(){calls.add("model");}
            public SupabaseBandOpinionClient.WriteReceipt push(PendingOpinionOperation expected)throws IOException{
                calls.add("push");if(offline)throw new IOException("offline");
                return new SupabaseBandOpinionClient.WriteReceipt(wrongOperation?"different":expected.operationId(),
                    conflict?SupabaseBandOpinionClient.WriteStatus.CONFLICT:SupabaseBandOpinionClient.WriteStatus.APPLIED,
                    conflict?OptionalLong.empty():OptionalLong.of(1),conflict?"OPINION_CHANGED":"");
            }
            public List<CanonicalBand> catalog(){calls.add("catalog");return List.of(new CanonicalBand("band",new Band("Band")));}
            public List<BandOpinionSnapshot> opinions(){calls.add("opinions");return List.of();}
        };
    }
    @Test public void uncertainWriteCannotAcknowledgeOrPullOverRetainedWork()throws Exception{
        try{new OpinionSync(store,remote(true,false,false),user).sync();fail();}catch(IOException expected){}
        assertTrue(queued);assertEquals(List.of("model","push"),calls);
    }
    @Test public void exactConfirmationPrecedesAuthoritativeRefresh()throws Exception{
        new OpinionSync(store,remote(false,false,false),user).sync();assertFalse(queued);
        assertEquals(List.of("model","push","ack","catalog","opinions","merge"),calls);
    }
    @Test public void conflictIsRetainedBeforeFreshStateIsFetched()throws Exception{
        new OpinionSync(store,remote(false,true,false),user).sync();
        assertEquals(List.of("model","push","conflict","catalog","opinions","merge"),calls);
    }
    @Test public void wrongOperationCannotConfirmOrPublishAnyPull()throws Exception{
        try{new OpinionSync(store,remote(false,false,true),user).sync();fail();}catch(IOException expected){}
        assertTrue(queued);assertEquals(List.of("model","push"),calls);
    }
}
