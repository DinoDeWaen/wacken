package be.wacken.planner.persistence;

import static org.junit.Assert.*;
import androidx.room.Room;
import androidx.sqlite.db.*;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;
import androidx.test.platform.app.InstrumentationRegistry;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.io.*;
import org.junit.*;

public final class BandOpinionDatabaseTest {
    private WackenDatabase database;
    private RoomOpinionEditingStore store;
    private final AtomicReference<String> actor=new AtomicReference<>("me");
    private final CanonicalBand band=new CanonicalBand("canonical-band",new Band("Band"));
    private final Instant time=Instant.parse("2026-12-05T20:00:00Z");
    @Before public void open(){
        database=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().getTargetContext(),WackenDatabase.class)
                .allowMainThreadQueries().build();
        store=new RoomOpinionEditingStore(database,actor::get);store.cacheCatalog("me",List.of(band));
    }
    @After public void close(){if(database!=null)database.close();}
    private BandOpinionSnapshot accepted(int value,long revision){
        return new BandOpinionSnapshot(band.id(),new PersonalBandRating("me",band.band(),Rating.of(value),
                OpinionSource.legacy("old","Archive","event"),time,revision));
    }
    private PendingOpinionOperation enqueue(int value){return store.enqueue("me",band,Rating.of(value),UUID.randomUUID().toString(),time);}
    @Test public void pullCannotEraseThePendingOwnOpinionOrChangeFestivalRatings(){
        database.festivalPlanningRatings().save(new RoomFestivalPlanningRating("g","me","active","Band",5,"PENDING"));
        new RoomFestivalAfterRatingRepository(database).save(new FestivalAfterRating(UUID.randomUUID().toString(),"me","active",band.band(),Rating.of(4),time));
        store.mergeOpinions("me",List.of(accepted(3,0)));var edit=enqueue(2);
        store.mergeOpinions("me",List.of(accepted(5,1)));
        var view=store.view("me",band);
        assertEquals(2,view.pending().orElseThrow().rating().value());assertEquals(5,view.accepted().orElseThrow().rating().value());
        assertEquals(edit.operationId(),view.pending().orElseThrow().operationId());
        assertEquals(5,database.festivalPlanningRatings().findExact("g","me","active","Band").value);
        assertEquals(4,new RoomFestivalAfterRatingRepository(database).findByUserFestivalAndBand("me","active",band.band()).orElseThrow().rating().value());
    }
    @Test public void uncertainOperationAndSuccessorKeepTheirOwnImmutableRequests(){
        store.mergeOpinions("me",List.of(accepted(3,0)));var first=enqueue(4);
        var attempted=store.nextToSend("me").orElseThrow();assertTrue(attempted.attempted());assertEquals(first.operationId(),attempted.operationId());
        var successor=enqueue(5);assertTrue(successor.expectedRevision().isEmpty());assertEquals(first.operationId(),successor.predecessorId().orElseThrow());
        assertEquals(attempted,store.nextToSend("me").orElseThrow());
        store.acknowledge("me",attempted,1);
        var latest=enqueue(2);var sending=store.nextToSend("me").orElseThrow();
        assertEquals(latest.operationId(),sending.operationId());assertEquals(1,sending.expectedRevision().getAsLong());assertEquals(2,sending.rating().value());
        store.acknowledge("me",attempted,1);
        store.mergeOpinions("me",List.of(accepted(4,1)));
        assertEquals(sending,store.nextToSend("me").orElseThrow());
        assertEquals(2,store.view("me",band).pending().orElseThrow().rating().value());
    }
    @Test public void receiptIsNotTreatedAsACurrentSnapshotAndAccountSwitchCannotSendTheQueue(){
        store.mergeOpinions("me",List.of(accepted(3,0)));enqueue(4);
        var attempted=store.nextToSend("me").orElseThrow();store.acknowledge("me",attempted,1);
        assertEquals(PendingOpinionOperation.Status.ACKNOWLEDGED,store.view("me",band).pending().orElseThrow().status());
        assertEquals(3,store.view("me",band).accepted().orElseThrow().rating().value());
        actor.set("friend");
        try{store.nextToSend("me");fail("Previous member queue was available");}catch(DomainValidationException expected){}
        try{store.view("me",band);fail("Previous member opinion leaked");}catch(DomainValidationException expected){}
        assertTrue(store.view("friend",band).pending().isEmpty());
        actor.set("me");store.mergeOpinions("me",List.of(accepted(5,2)));
        assertTrue(store.view("me",band).pending().isEmpty());assertEquals(5,store.view("me",band).accepted().orElseThrow().rating().value());
    }
    @Test public void stalePullAndAnotherCanonicalIdentityCannotOverwriteAcceptedState(){
        store.mergeOpinions("me",List.of(accepted(5,2)));
        store.mergeOpinions("me",List.of(accepted(3,1)));
        assertEquals(5,store.view("me",band).accepted().orElseThrow().rating().value());
        store.mergeOpinions("me",List.of());
        assertEquals(5,store.view("me",band).accepted().orElseThrow().rating().value());
        try{store.mergeOpinions("me",List.of(new BandOpinionSnapshot("another-id",accepted(4,3).opinion())));fail("Names merged canonical opinions");}
        catch(DomainValidationException expected){}
        assertEquals(5,store.view("me",band).accepted().orElseThrow().rating().value());
    }
    @Test public void conflictBlocksOnlyItsSuccessorsAndExplicitReconciliationKeepsTheLatestDraft(){
        var other=new CanonicalBand("other",new Band("Other"));store.cacheCatalog("me",List.of(band,other));
        store.mergeOpinions("me",List.of(accepted(3,0)));enqueue(4);var first=store.nextToSend("me").orElseThrow();enqueue(5);
        store.markConflict("me",first,"OPINION_CHANGED");
        assertEquals(5,store.view("me",band).pending().orElseThrow().rating().value());
        assertEquals(first.operationId(),store.view("me",band).conflict().orElseThrow().operationId());
        assertTrue(store.nextToSend("me").isEmpty());
        store.enqueue("me",other,Rating.of(2),UUID.randomUUID().toString(),time);
        var unrelated=store.nextToSend("me").orElseThrow();assertEquals("other",unrelated.bandId());store.acknowledge("me",unrelated,0);
        store.mergeOpinions("me",List.of(accepted(1,1)));
        String operation=UUID.randomUUID().toString();store.resolveConflict("me",band,true,operation,time.plusSeconds(60));
        var retry=store.nextToSend("me").orElseThrow();assertEquals(operation,retry.operationId());assertEquals(1,retry.expectedRevision().getAsLong());
        assertEquals(5,retry.rating().value());assertTrue(store.view("me",band).conflict().isEmpty());
        assertEquals(1,store.view("me",band).accepted().orElseThrow().rating().value());
    }
    @Test public void failedSuccessorBindingRollsBackItsPredecessorAcknowledgement(){
        store.mergeOpinions("me",List.of(accepted(3,0)));enqueue(4);var attempted=store.nextToSend("me").orElseThrow();var child=enqueue(5);
        database.getOpenHelper().getWritableDatabase().execSQL("CREATE TRIGGER fail_successor BEFORE UPDATE ON pending_opinion_operations WHEN NEW.operationId='"+child.operationId()+"' BEGIN SELECT RAISE(ABORT,'injected binding failure'); END");
        try{store.acknowledge("me",attempted,1);fail("Expected atomic binding failure");}catch(android.database.sqlite.SQLiteException expected){}
        assertEquals(attempted,store.nextToSend("me").orElseThrow());
        assertTrue(store.view("me",band).pending().orElseThrow().expectedRevision().isEmpty());
        database.getOpenHelper().getWritableDatabase().execSQL("DROP TRIGGER fail_successor");
        store.acknowledge("me",attempted,1);assertEquals(child.operationId(),store.nextToSend("me").orElseThrow().operationId());
    }
    @Test public void anotherMemberSnapshotCannotClearPendingOrAcceptedData(){
        store.mergeOpinions("me",List.of(accepted(3,0)));var edit=enqueue(4);
        var foreign=new PersonalBandRating("friend",band.band(),Rating.of(5),OpinionSource.legacy("old","Archive","event"),time,1);
        try{store.mergeOpinions("me",List.of(new BandOpinionSnapshot(band.id(),foreign)));fail("Foreign snapshot accepted");}catch(DomainValidationException expected){}
        assertEquals(3,store.view("me",band).accepted().orElseThrow().rating().value());
        assertEquals(edit.operationId(),store.view("me",band).pending().orElseThrow().operationId());
    }
    @Test public void compatibilitySnapshotKeepsTypedDirectSourceAndCannotRegressItsRevision(){
        var direct=PersonalBandRating.direct("me",band.band(),Rating.of(2),UUID.randomUUID().toString(),time,time,7);
        var cache=new RoomFestivalAfterRatingRepository(database);cache.replaceCurrent(List.of(direct),"me");
        var result=new RoomPersonalBandRatingRepository(database).findByUserAndBand("me",band.band()).orElseThrow();
        assertEquals(OpinionSource.Kind.DIRECT,result.source().kind());assertTrue(result.source().festivalId().isEmpty());assertEquals(7,result.revision());
        cache.replaceCurrent(List.of(accepted(3,1).opinion()),"me");
        assertEquals(2,new RoomPersonalBandRatingRepository(database).findByUserAndBand("me",band.band()).orElseThrow().rating().value());
    }
    @Test public void wholeRefreshRollsBackCatalogAndOpinionTogetherWhenOnePartIsInvalid(){
        store.mergeOpinions("me",List.of(accepted(3,0)));
        var foreign=new PersonalBandRating("other",band.band(),Rating.of(5),OpinionSource.legacy("old","Archive","event"),time,1);
        try{store.mergeServerSnapshot("me",List.of(new CanonicalBand("new-id",new Band("New"))),List.of(new BandOpinionSnapshot(band.id(),foreign)));
            fail("Expected a rejected whole snapshot");}catch(DomainValidationException expected){}
        assertEquals(List.of(band),store.catalog("me"));assertEquals(3,store.view("me",band).accepted().orElseThrow().rating().value());
    }
    @Test public void actualRoomTwelveUpgradePreservesAllOldWorkAndValidatesTheNewSchema() throws Exception {
        var context=InstrumentationRegistry.getInstrumentation().getTargetContext();String name="opinion-upgrade-"+UUID.randomUUID()+".db";
        SupportSQLiteOpenHelper helper=new FrameworkSQLiteOpenHelperFactory().create(SupportSQLiteOpenHelper.Configuration.builder(context).name(name)
            .callback(new SupportSQLiteOpenHelper.Callback(12){
                @Override public void onCreate(SupportSQLiteDatabase sql){
                    try(var input=InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("migrations/v12-schema.sql");
                        var reader=new BufferedReader(new InputStreamReader(input,java.nio.charset.StandardCharsets.UTF_8))){
                        String line;while((line=reader.readLine())!=null)if(!line.isBlank()&&!line.startsWith("--"))sql.execSQL(line);
                    }catch(IOException error){throw new AssertionError(error);}
                    sql.execSQL("INSERT INTO bands(name,biography) VALUES('Band','Keep biography')");
                    sql.execSQL("INSERT INTO festivals VALUES('active','Active','ACTIVE'),('old','Old','ARCHIVED')");
                    sql.execSQL("INSERT INTO festival_lineup_entries VALUES('active','Band','Uploaded spelling')");
                    sql.execSQL("INSERT INTO personal_band_ratings VALUES('me','Band',3,'old','Original snapshot','original-event','2026-08-01T12:00:00Z')");
                    sql.execSQL("INSERT INTO festival_planning_ratings VALUES('g','me','active','Band',5,'PENDING')");
                    sql.execSQL("INSERT INTO festival_after_ratings VALUES('me','active','Band','11111111-1111-4111-8111-111111111111',4,'2026-08-01T12:00:00Z','PENDING',0)");
                    sql.execSQL("INSERT INTO personal_band_rating_events VALUES('event','me','Band','active','Active',4,'2026-08-01T12:00:00Z','PENDING')");
                    sql.execSQL("INSERT INTO schedule_locks VALUES('g','active','conflict','candidate','PENDING','UPSERT')");
                    sql.execSQL("INSERT INTO real_ratings VALUES('unknown-legacy','Band',2)");
                    sql.execSQL("INSERT INTO band_aliases VALUES('upload','Upload','canonical-band','Band','me','2026-08-01T12:00:00Z')");
                }
                @Override public void onUpgrade(SupportSQLiteDatabase sql,int oldVersion,int newVersion){}
            }).build());
        WackenDatabase upgraded=null;
        try{
            helper.getWritableDatabase();helper.close();
            upgraded=Room.databaseBuilder(context,WackenDatabase.class,name)
                    .addMigrations(WackenDatabase.MIGRATION_12_13,WackenDatabase.MIGRATION_13_14)
                    .allowMainThreadQueries().build();
            var current=upgraded.ratingStates().current("me","Band");assertEquals(3,current.value);assertEquals("Original snapshot",current.sourceFestivalName);
            assertEquals("LEGACY",current.sourceKind);assertEquals(0,current.revision);assertNull(current.bandId);
            assertEquals("2026-08-01T12:00:00Z",current.establishedAt);
            assertEquals(5,upgraded.festivalPlanningRatings().findExact("g","me","active","Band").value);
            assertEquals(1,new RoomFestivalAfterRatingRepository(upgraded).findPending("me").size());
            assertEquals(1,upgraded.scheduleLocks().findPendingSelections("g","active").size());
            var sql=upgraded.getOpenHelper().getReadableDatabase();
            for(String table:List.of("personal_band_rating_events","festival_lineup_entries","real_ratings","band_aliases")){
                try(var rows=sql.query("SELECT COUNT(*) FROM "+table)){assertTrue(rows.moveToFirst());assertEquals(table,1,rows.getInt(0));}
            }
            try(var rows=sql.query("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='confirmed_band_links'")){
                assertTrue(rows.moveToFirst());assertEquals(1,rows.getInt(0));
            }
        }finally{if(upgraded!=null)upgraded.close();helper.close();context.deleteDatabase(name);}
    }
}
