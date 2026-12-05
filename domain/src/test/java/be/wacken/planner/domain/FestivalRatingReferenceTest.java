package be.wacken.planner.domain;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FestivalRatingReferenceTest {
    @Test void metadataChangesKeepTheSameScopedReferenceWithoutEquatingReviewSnapshots() {
        var before = new CanonicalBand("band-1", new Band("Slipknot"));
        var enriched = new CanonicalBand("band-1", new Band("Slipknot", Optional.of("Biography"),
                Optional.of("image"), Optional.of("youtube"), Optional.of("spotify")));
        assertEquals(before.ratingReference("member", "festival"), enriched.ratingReference("member", "festival"));
        assertNotEquals(before, enriched); // A reviewed metadata snapshot still detects changes.
        assertEquals("band-1", enriched.ratingReference("member", "festival").bandId());
        assertNotEquals(before.ratingReference("member", "festival"),
                new CanonicalBand("other-band", before.band()).ratingReference("member", "festival"));
    }

    @Test void membersAndFestivalsCannotShareARatingReference() {
        var band = new CanonicalBand("band-1", new Band("Slipknot"));
        var reference = band.ratingReference("member", "festival");
        assertNotEquals(reference, band.ratingReference("other", "festival"));
        assertNotEquals(reference, band.ratingReference("member", "other-festival"));
    }

    @Test void aReferencedAssessmentRejectsAnotherMemberOrFestival() {
        var reference = new CanonicalBand("band-1", new Band("Slipknot")).ratingReference("member", "festival");
        var assessment = assessment("member", "festival");
        assertEquals(reference, new ReferencedFestivalRating(reference, assessment).reference());
        assertThrows(DomainValidationException.class,
                () -> new ReferencedFestivalRating(reference, assessment("other", "festival")));
        assertThrows(DomainValidationException.class,
                () -> new ReferencedFestivalRating(reference, assessment("member", "other")));
    }

    private FestivalAfterRating assessment(String member, String festival) {
        return new FestivalAfterRating("44444444-4444-4444-8444-444444444444", member, festival,
                new Band("Slipknot"), Rating.of(4), Instant.parse("2026-08-01T18:00:00Z"));
    }
}
