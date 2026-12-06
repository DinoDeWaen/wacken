package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpinionReviewTest {
    private final List<OpinionReviewBatch> retained=new ArrayList<>();
    private final OpinionReview review=ContextServices.opinionReview((member,batches)->retained.addAll(batches),Clock.fixed(Instant.parse("2026-12-06T08:00:00Z"),ZoneOffset.UTC));
    private OpinionProposal proposal(String member,boolean eligible){return new OpinionProposal(UUID.randomUUID().toString(),member,new CanonicalBand(UUID.randomUUID().toString(),new Band("Band")),Rating.of(3),Rating.of(4),7,8,9,"festival","Festival",UUID.randomUUID().toString(),eligible);}
    @Test void explicitAcceptAndKeepRetainTheirOwnReviewedContextWithoutChangingAnyOpinion(){
        var first=proposal("me",true);var batch=review.decide("me",first,OpinionReview.Decision.KEEP);
        assertEquals(1,retained.size());assertEquals(first,batch.choices().get(0).proposal());
        assertEquals(OpinionReview.Decision.KEEP,batch.choices().get(0).decision());assertEquals("me",batch.member());
        assertDoesNotThrow(()->UUID.fromString(batch.operationId()));assertEquals(Instant.parse("2026-12-06T08:00:00Z"),batch.createdAt());
        var accepted=review.decide("me",proposal("me",true),OpinionReview.Decision.ACCEPT);
        assertNotEquals(batch.operationId(),accepted.operationId());
    }
    @Test void acceptAllCapturesOnlyReviewedEligibleRowsAndSplitsAtTwoHundred(){
        var rows=new ArrayList<OpinionProposal>();for(int i=0;i<201;i++)rows.add(proposal("me",true));rows.add(proposal("me",false));
        var batches=review.acceptAll("me",rows);assertEquals(2,batches.size());assertEquals(200,batches.get(0).choices().size());assertEquals(1,batches.get(1).choices().size());
        var original=rows.get(0);rows.clear();assertEquals(original,batches.get(0).choices().get(0).proposal());
        assertTrue(batches.stream().flatMap(b->b.choices().stream()).allMatch(c->c.decision()==OpinionReview.Decision.ACCEPT));
        assertThrows(UnsupportedOperationException.class,()->batches.get(0).choices().clear());
    }
    @Test void invalidReviewedSnapshotHasNoPartialRetention(){
        var own=proposal("me",true);
        assertThrows(DomainValidationException.class,()->review.acceptAll("me",List.of(own,proposal("other",true))));
        assertThrows(DomainValidationException.class,()->review.acceptAll("me",List.of(own,own)));
        assertThrows(DomainValidationException.class,()->review.decide("me",proposal("me",false),OpinionReview.Decision.ACCEPT));
        assertTrue(retained.isEmpty());assertTrue(review.acceptAll("me",List.of(proposal("me",false))).isEmpty());assertTrue(retained.isEmpty());
    }
}
