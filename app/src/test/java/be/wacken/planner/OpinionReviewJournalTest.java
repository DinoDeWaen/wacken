package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;
import org.junit.Test;

/** Real journal policy over a transactional in-memory storage port; Android/Room stays a thin adapter. */
public final class OpinionReviewJournalTest {
    private static final Instant NOW=Instant.parse("2026-12-06T08:00:00Z");
    private static final class Memory implements OpinionReviewJournal.Storage {
        final Map<String,OpinionReviewJournal.Row> rows=new LinkedHashMap<>();final Map<String,OpinionProposal> proposals=new LinkedHashMap<>();final Map<String,PersonalBandRating> opinions=new HashMap<>();boolean draft;int rejectSave;
        public <T>T transaction(Supplier<T> action){var oldRows=new LinkedHashMap<>(rows);var oldProposals=new LinkedHashMap<>(proposals);var oldOpinions=new HashMap<>(opinions);try{return action.get();}catch(RuntimeException error){rows.clear();rows.putAll(oldRows);proposals.clear();proposals.putAll(oldProposals);opinions.clear();opinions.putAll(oldOpinions);throw error;}}
        public List<OpinionReviewJournal.Row> rows(String member){return rows.values().stream().filter(r->r.member().equals(member)).toList();}
        public void save(OpinionReviewJournal.Row row){if(rejectSave>0&&--rejectSave==0)throw new IllegalStateException("Injected storage failure");rows.put(row.operationId(),row);}
        public List<OpinionProposal> proposals(String member){return proposals.values().stream().filter(p->p.member().equals(member)).toList();}
        public OpinionEditing.State opinion(String member,CanonicalBand band){var pending=draft?Optional.of(new PendingOpinionOperation(1,UUID.randomUUID().toString(),member,band.id(),band.band().name(),Rating.of(2),NOW,OptionalLong.of(8),Optional.empty(),false,PendingOpinionOperation.Status.PENDING,OptionalLong.empty())):Optional.<PendingOpinionOperation>empty();return new OpinionEditing.State(Optional.ofNullable(opinions.get(band.id())),pending,Optional.empty());}
        public void publish(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> current,List<OpinionProposal> changes){for(var r:current)opinions.put(r.bandId(),r.opinion());proposals.clear();for(var p:changes)proposals.put(p.proposalId(),p);}
    }
    private OpinionReviewBatch fixture(Memory memory){String id=UUID.randomUUID().toString();var p=new OpinionProposal(UUID.randomUUID().toString(),"me",new CanonicalBand(id,new Band("Band "+id)),Rating.of(3),Rating.of(4),7,8,9,"festival","Festival",UUID.randomUUID().toString(),true);memory.proposals.put(p.proposalId(),p);memory.opinions.put(id,opinion(p,3,7));return new OpinionReviewBatch(UUID.randomUUID().toString(),"me",List.of(new OpinionReviewBatch.Choice(p,OpinionReview.Decision.ACCEPT)),NOW);}
    private PersonalBandRating opinion(OpinionProposal p,int value,long revision){return new PersonalBandRating("me",p.band().band(),Rating.of(value),OpinionSource.legacy("festival","Festival",p.sourceEventId()),NOW,revision);}
    private SupabaseOpinionReviewClient.Receipt receipt(OpinionReviewBatch b){return new SupabaseOpinionReviewClient.Receipt(b.operationId(),List.of(new SupabaseOpinionReviewClient.Outcome(b.choices().get(0).proposal().proposalId(),OpinionReview.Decision.ACCEPT,SupabaseOpinionReviewClient.Status.APPLIED,OptionalLong.of(8),"")));}
    @Test public void captureIsAtomicAndRejectsCompetingLocalWorkOrUnknownReviewedContext(){
        var memory=new Memory();var a=fixture(memory);var b=fixture(memory);var journal=new OpinionReviewJournal(memory,()->"me");memory.rejectSave=2;
        try{journal.retain("me",List.of(a,b));fail();}catch(IllegalStateException expected){}assertTrue(memory.rows.isEmpty());
        memory.draft=true;try{journal.retain("me",List.of(a));fail();}catch(IllegalStateException expected){}assertTrue(memory.rows.isEmpty());
        memory.draft=false;memory.proposals.remove(a.choices().get(0).proposal().proposalId());try{journal.retain("me",List.of(a));fail();}catch(IllegalStateException expected){}assertTrue(memory.rows.isEmpty());
    }
    @Test public void immutableAttemptAndReceiptSurviveReconstructionBeforeAnyCurrentSnapshot(){
        var memory=new Memory();var b=fixture(memory);var journal=new OpinionReviewJournal(memory,()->"me");journal.retain("me",List.of(b));journal.attempt("me",b);
        assertEquals(b,new OpinionReviewJournal(memory,()->"me").active("me").get(0).batch());
        journal.confirm("me",b,receipt(b));journal.confirm("me",b,receipt(b));assertEquals(3,memory.opinions.get(b.choices().get(0).proposal().band().id()).rating().value());
        assertEquals(OpinionReviewSync.State.CONFIRMED,journal.active("me").get(0).state());
        try{journal.dismiss("me");fail();}catch(IllegalStateException expected){}
    }
    @Test public void directDraftDuringRequestRetainsConfirmationUntilFreshReconciliation(){
        var memory=new Memory();var b=fixture(memory);var p=b.choices().get(0).proposal();var journal=new OpinionReviewJournal(memory,()->"me");journal.retain("me",List.of(b));journal.attempt("me",b);memory.draft=true;journal.confirm("me",b,receipt(b));
        var current=List.of(new BandOpinionSnapshot(p.band().id(),opinion(p,4,8)));journal.publish("me",List.of(p.band()),current,List.of());
        assertEquals(OpinionReviewSync.State.CONFIRMED,journal.active("me").get(0).state());assertTrue(journal.active("me").get(0).receipt().isPresent());
        try{journal.dismiss("me");fail();}catch(IllegalStateException expected){}
        memory.draft=false;journal.publish("me",List.of(p.band()),current,List.of());assertEquals(OpinionReviewSync.State.REFRESHED,journal.active("me").get(0).state());journal.dismiss("me");assertTrue(journal.active("me").isEmpty());assertEquals(1,memory.rows.size());
    }
    @Test public void oldCurrentReadCannotDismissConfirmedReceiptAndAccountSwitchCannotAccessIt(){
        var memory=new Memory();var b=fixture(memory);var p=b.choices().get(0).proposal();var actor=new String[]{"me"};var journal=new OpinionReviewJournal(memory,()->actor[0]);journal.retain("me",List.of(b));journal.attempt("me",b);journal.confirm("me",b,receipt(b));
        journal.publish("me",List.of(p.band()),List.of(new BandOpinionSnapshot(p.band().id(),opinion(p,3,7))),List.of());assertEquals(OpinionReviewSync.State.CONFIRMED,journal.active("me").get(0).state());
        actor[0]="other";try{journal.active("me");fail();}catch(IllegalStateException expected){}try{journal.attempt("me",b);fail();}catch(IllegalStateException expected){}
        actor[0]="me";assertEquals(b,journal.active("me").get(0).batch());
    }
    @Test public void delayedOrdinaryReadCannotResurrectAnExplicitlyKeptProposal(){
        var memory=new Memory();var original=fixture(memory);var p=original.choices().get(0).proposal();
        var kept=new OpinionReviewBatch(original.operationId(),"me",List.of(new OpinionReviewBatch.Choice(p,OpinionReview.Decision.KEEP)),NOW);
        var journal=new OpinionReviewJournal(memory,()->"me");journal.retain("me",List.of(kept));journal.attempt("me",kept);
        journal.confirm("me",kept,new SupabaseOpinionReviewClient.Receipt(kept.operationId(),List.of(new SupabaseOpinionReviewClient.Outcome(p.proposalId(),OpinionReview.Decision.KEEP,SupabaseOpinionReviewClient.Status.KEPT,OptionalLong.of(7),""))));
        journal.publish("me",List.of(p.band()),List.of(new BandOpinionSnapshot(p.band().id(),opinion(p,3,7))),List.of(p));
        journal.dismiss("me");assertTrue(journal.proposals("me").isEmpty());
        journal.publish("me",List.of(p.band()),List.of(new BandOpinionSnapshot(p.band().id(),opinion(p,3,7))),List.of(p));assertTrue(journal.proposals("me").isEmpty());
    }

    @Test public void exportRetainsOwnOriginalProposalAndConfirmedStatusWithoutInventingCurrentOpinion(){
        var memory=new Memory();var b=fixture(memory);var p=b.choices().get(0).proposal();var journal=new OpinionReviewJournal(memory,()->"me");
        assertEquals(OpinionExportSource.ProposalStatus.PENDING,journal.exportProposals("me").get(0).status());
        journal.retain("me",List.of(b));var ready=journal.exportProposals("me");assertEquals(1,ready.size());assertEquals("NOT_SENT",ready.get(0).syncStatus());assertEquals(b.operationId(),ready.get(0).decisionOperationId().orElseThrow());
        journal.attempt("me",b);journal.confirm("me",b,receipt(b));var confirmed=journal.exportProposals("me");assertEquals(OpinionExportSource.ProposalStatus.ACCEPTED,confirmed.get(0).status());assertEquals(p,confirmed.get(0).proposal());assertEquals(8,confirmed.get(0).appliedOpinionRevision().orElseThrow());assertEquals(3,memory.opinions.get(p.band().id()).rating().value());
        journal.publish("me",List.of(p.band()),List.of(new BandOpinionSnapshot(p.band().id(),opinion(p,4,8))),List.of());journal.dismiss("me");assertEquals(OpinionExportSource.ProposalStatus.ACCEPTED,journal.exportProposals("me").get(0).status());
    }

    @Test public void aNewDirectDraftBlocksFirstAttemptButNotAnUncertainReplay(){
        var memory=new Memory();var batch=fixture(memory);var journal=new OpinionReviewJournal(memory,()->"me");
        journal.retain("me",List.of(batch));memory.draft=true;
        try{journal.attempt("me",batch);fail("An unsent Accept must not overtake a new direct draft");}catch(IllegalStateException expected){}
        assertEquals(OpinionReviewSync.State.READY,journal.active("me").get(0).state());
        memory.draft=false;journal.attempt("me",batch);memory.draft=true;
        journal.attempt("me",batch);assertEquals(batch,journal.active("me").get(0).batch());
        assertEquals(OpinionReviewSync.State.UNCERTAIN,journal.active("me").get(0).state());
    }
    @Test public void aRenamedCanonicalBandCanRefreshAndDismissTheOriginalReceipt(){
        var memory=new Memory();var batch=fixture(memory);var p=batch.choices().get(0).proposal();
        var journal=new OpinionReviewJournal(memory,()->"me");journal.retain("me",List.of(batch));journal.attempt("me",batch);journal.confirm("me",batch,receipt(batch));
        var renamed=new CanonicalBand(p.band().id(),new Band("Renamed band"));
        var current=new PersonalBandRating("me",renamed.band(),Rating.of(4),OpinionSource.legacy("festival","Festival",p.sourceEventId()),NOW,8);
        journal.publish("me",List.of(renamed),List.of(new BandOpinionSnapshot(renamed.id(),current)),List.of());
        assertEquals(OpinionReviewSync.State.REFRESHED,journal.active("me").get(0).state());
        journal.dismiss("me");assertTrue(journal.active("me").isEmpty());
        assertEquals(p.band().band().name(),journal.exportProposals("me").get(0).proposal().band().band().name());
    }
}
