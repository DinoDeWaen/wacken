package be.wacken.planner;

import static org.junit.Assert.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import org.junit.Test;

public final class OpinionReviewPresentationTest {
    private final Instant now=Instant.parse("2026-12-06T08:00:00Z");
    private OpinionProposal proposal(){return new OpinionProposal(UUID.randomUUID().toString(),"me",new CanonicalBand(UUID.randomUUID().toString(),new Band("Band")),Rating.of(3),Rating.of(4),7,8,9,"festival","Festival",UUID.randomUUID().toString(),true);}
    private OpinionEditing.State state(OpinionProposal p,int value,long revision,boolean pending){var accepted=new PersonalBandRating("me",p.band().band(),Rating.of(value),OpinionSource.legacy("festival","Festival",p.sourceEventId()),now,revision);return new OpinionEditing.State(Optional.of(accepted),pending?Optional.of(new PendingOpinionOperation(1,UUID.randomUUID().toString(),"me",p.band().id(),p.band().band().name(),Rating.of(2),now,OptionalLong.of(revision),Optional.empty(),false,PendingOpinionOperation.Status.PENDING,OptionalLong.empty())):Optional.empty(),Optional.empty());}
    @Test public void reviewedEligibilityUsesActualAcceptedOpinionAndKeepsLocalDraftSeparate(){
        var p=proposal();var eligible=OpinionReviewPresentation.present(List.of(p),List.of(),b->state(p,3,7,false));assertEquals(List.of(p),eligible.eligibleReviewed());
        var changed=OpinionReviewPresentation.present(List.of(p),List.of(),b->state(p,5,8,false));assertTrue(changed.eligibleReviewed().isEmpty());assertEquals(5,changed.rows().get(0).opinion().accepted().orElseThrow().rating().value());
        var draft=OpinionReviewPresentation.present(List.of(p),List.of(),b->state(p,3,7,true));assertTrue(draft.eligibleReviewed().isEmpty());assertEquals(2,draft.rows().get(0).opinion().pending().orElseThrow().rating().value());
    }
    @Test public void retainedSnapshotHidesUnseenArrivalsAndNeverTurnsReceiptIntoCurrentValue(){
        var p=proposal();var original=new OpinionReviewBatch(UUID.randomUUID().toString(),"me",List.of(new OpinionReviewBatch.Choice(p,OpinionReview.Decision.ACCEPT)),now);
        var receipt=new SupabaseOpinionReviewClient.Receipt(original.operationId(),List.of(new SupabaseOpinionReviewClient.Outcome(p.proposalId(),OpinionReview.Decision.ACCEPT,SupabaseOpinionReviewClient.Status.APPLIED,OptionalLong.of(8),"")));
        var confirmed=new OpinionReviewSync.Retained(original,OpinionReviewSync.State.CONFIRMED,Optional.of(receipt));
        var view=OpinionReviewPresentation.present(List.of(proposal()),List.of(confirmed),b->state(p,5,9,false));assertEquals(1,view.rows().size());assertEquals(p,view.rows().get(0).proposal());assertTrue(view.eligibleReviewed().isEmpty());assertFalse(view.dismissible());assertFalse(view.retryable());assertEquals(5,view.rows().get(0).opinion().accepted().orElseThrow().rating().value());
        var refreshed=new OpinionReviewSync.Retained(original,OpinionReviewSync.State.REFRESHED,Optional.of(receipt));assertTrue(OpinionReviewPresentation.present(List.of(),List.of(refreshed),b->state(p,5,9,false)).dismissible());
    }
    @Test public void uncertainStateOffersOnlyExplicitRetryAndSnapshotIsDefensive(){
        var p=proposal();var b=new OpinionReviewBatch(UUID.randomUUID().toString(),"me",List.of(new OpinionReviewBatch.Choice(p,OpinionReview.Decision.KEEP)),now);var rows=new ArrayList<OpinionProposal>(List.of(p));
        var view=OpinionReviewPresentation.present(rows,List.of(new OpinionReviewSync.Retained(b,OpinionReviewSync.State.UNCERTAIN,Optional.empty())),band->state(p,3,7,false));rows.clear();assertTrue(view.retryable());assertFalse(view.dismissible());assertTrue(view.retained());assertEquals(1,view.rows().size());assertThrows(UnsupportedOperationException.class,()->view.rows().clear());
    }
}
