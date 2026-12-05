package be.wacken.planner.domain;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpinionSourceTest {
    private final Instant time=Instant.parse("2026-12-05T20:00:00Z");
    @Test void directOpinionRequiresNoFestivalAndHasRealOperationAndDate() {
        String operation=UUID.randomUUID().toString();
        var opinion=PersonalBandRating.direct("member",new Band("Slipknot"),Rating.of(3),operation,time,time,7);
        assertEquals(3,opinion.rating().value());assertEquals(7,opinion.revision());
        assertEquals(OpinionSource.Kind.DIRECT,opinion.source().kind());
        assertTrue(opinion.source().festivalId().isEmpty());assertTrue(opinion.source().eventId().isEmpty());
        assertEquals(operation,opinion.source().operationId().orElseThrow());
        assertEquals(time,opinion.source().recordedAt().orElseThrow());
        assertEquals("",opinion.sourceFestivalId());assertEquals("",opinion.sourceEventId());
    }
    @Test void legacyConstructorRetainsOriginalProvenanceAndDate() {
        var opinion=new PersonalBandRating("member",new Band("Slipknot"),Rating.of(4),"old","Old snapshot","event",time);
        assertEquals(OpinionSource.Kind.LEGACY,opinion.source().kind());
        assertEquals("old",opinion.sourceFestivalId());assertEquals("Old snapshot",opinion.sourceFestivalName());
        assertEquals("event",opinion.sourceEventId());assertEquals(time,opinion.establishedAt());
        assertTrue(opinion.source().recordedAt().isEmpty());
        assertThrows(DomainValidationException.class,()->new PersonalBandRating("member",new Band("Slipknot"),Rating.of(4),"","","",time));
    }
    @Test void directOpinionCannotUseResetOrAnInvalidRevision() {
        String operation=UUID.randomUUID().toString();
        assertThrows(DomainValidationException.class,()->PersonalBandRating.direct("member",new Band("Slipknot"),Rating.of(0),operation,time,time,0));
        assertThrows(DomainValidationException.class,()->PersonalBandRating.direct("member",new Band("Slipknot"),Rating.of(3),operation,time,time,-1));
    }
}
