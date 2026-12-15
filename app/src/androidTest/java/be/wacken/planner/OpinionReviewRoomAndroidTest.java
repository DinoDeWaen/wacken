package be.wacken.planner;

import static org.junit.Assert.*;
import androidx.room.Room;
import androidx.test.platform.app.InstrumentationRegistry;
import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import be.wacken.planner.persistence.*;
import java.time.*;
import java.util.*;
import org.junit.Test;

/** One narrow Room adapter smoke; review policy and recovery combinations live in JVM tests. */
public final class OpinionReviewRoomAndroidTest {
    @Test public void actualRoomRetainsOriginalReviewAndProtectsADirectDraftThroughConfirmationAndRecovery()throws Exception{
        var database=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().getTargetContext(),WackenDatabase.class).allowMainThreadQueries().build();
        try{
            var now=Instant.parse("2026-12-06T08:00:00Z");var band=new CanonicalBand("canonical",new Band("Band"));String event=UUID.randomUUID().toString();
            var proposal=new OpinionProposal(UUID.randomUUID().toString(),"me",band,Rating.of(3),Rating.of(4),7,8,9,"festival","Festival",event,true);
            database.opinions().saveReference(new RoomCanonicalBandReference(band.id(),band.band().name()));
            database.ratingStates().saveCurrent(RoomPersonalBandRating.from(new PersonalBandRating("me",band.band(),Rating.of(3),OpinionSource.legacy("festival","Festival",event),now,7),band.id()));
            var cached=new RoomCachedOpinionProposal();cached.userName="me";cached.proposalId=proposal.proposalId();cached.bandId=band.id();cached.bandName=band.band().name();cached.sourceOrder=proposal.sourceOrder();cached.payloadJson=OpinionReviewPersistence.proposal(proposal).toString();database.opinions().saveProposal(cached);
            var journal=new OpinionReviewJournal(new RoomOpinionReviewStorage(database,()->"me"),()->"me");
            var batch=ContextServices.opinionReview(journal,Clock.fixed(now,ZoneOffset.UTC)).decide("me",proposal,OpinionReview.Decision.ACCEPT);journal.attempt("me",batch);
            String request=database.opinions().batches("me").get(0).requestJson;
            journal=new OpinionReviewJournal(new RoomOpinionReviewStorage(database,()->"me"),()->"me");assertEquals(batch,journal.active("me").get(0).batch());
            var receipt=new SupabaseOpinionReviewClient.Receipt(batch.operationId(),List.of(new SupabaseOpinionReviewClient.Outcome(proposal.proposalId(),OpinionReview.Decision.ACCEPT,SupabaseOpinionReviewClient.Status.APPLIED,OptionalLong.of(8),"")));
            var sql=database.getOpenHelper().getWritableDatabase();sql.execSQL("CREATE TRIGGER reject_review_receipt BEFORE UPDATE ON opinion_review_batches WHEN NEW.responseJson IS NOT NULL BEGIN SELECT RAISE(ABORT,'Injected review receipt failure'); END");
            try{journal.confirm("me",batch,receipt);fail();}catch(RuntimeException expected){}assertEquals(OpinionReviewSync.State.UNCERTAIN,journal.active("me").get(0).state());sql.execSQL("DROP TRIGGER reject_review_receipt");
            var direct=new RoomOpinionEditingStore(database,()->"me");direct.enqueue("me",band,Rating.of(2),UUID.randomUUID().toString(),now);journal.confirm("me",batch,receipt);
            var current=List.of(new BandOpinionSnapshot(band.id(),new PersonalBandRating("me",band.band(),Rating.of(4),new OpinionSource(OpinionSource.Kind.ARCHIVE,Optional.of("festival"),Optional.of("Festival"),Optional.of(event),OptionalLong.of(8),Optional.of(batch.operationId()),Optional.of(now)),now,8)));
            journal.publish("me",List.of(band),current,List.of());assertEquals(OpinionReviewSync.State.CONFIRMED,journal.active("me").get(0).state());assertEquals(2,direct.view("me",band).pending().orElseThrow().rating().value());assertEquals(4,direct.view("me",band).accepted().orElseThrow().rating().value());
            var pending=direct.nextToSend("me").orElseThrow();direct.markConflict("me",pending,"OPINION_CHANGED");direct.resolveConflict("me",band,false,UUID.randomUUID().toString(),now);journal.publish("me",List.of(band),current,List.of());journal.dismiss("me");
            assertTrue(journal.active("me").isEmpty());var retained=database.opinions().batches("me").get(0);assertEquals("RESOLVED",retained.state);assertEquals(request,retained.requestJson);assertNotNull(retained.responseJson);
        }finally{database.close();}
    }
}
