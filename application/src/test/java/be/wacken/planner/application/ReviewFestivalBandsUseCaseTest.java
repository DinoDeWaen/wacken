package be.wacken.planner.application;

import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ReviewFestivalBandsUseCaseTest {
    private final CanonicalBand known = new CanonicalBand("band-1", new Band("Abbie Falls"));
    private final ConfirmedBandAlias alias = new ConfirmedBandAlias("AF band", known, "member", Instant.EPOCH);
    private ReviewFestivalBandsUseCase review() { return new ReviewFestivalBandsUseCase(() -> new FestivalBandCatalog.Snapshot(List.of(known),List.of(alias))); }

    @Test void uniqueCaseOnlyNamesReuseCanonicalIdentityWithoutIndividualChoices() {
        var proposals=review().review(List.of(new Band("ABBIE FALLS"),new Band("abbie falls")));
        assertEquals(2,proposals.size());
        for(var proposal:proposals)assertEquals(Optional.of(known),proposal.exactMatch());
    }
    @Test void exactSpellingWinsButAmbiguousCaseOnlyCandidatesAreNeverSelected() {
        var upper=new CanonicalBand("another-band",new Band("ABBIE FALLS"));
        var service=new ReviewFestivalBandsUseCase(()->new FestivalBandCatalog.Snapshot(List.of(known,upper),List.of()));
        var proposals=service.review(List.of(new Band("ABBIE FALLS"),new Band("abbie falls")));
        assertEquals(Optional.of(upper),proposals.get(0).exactMatch());
        assertTrue(proposals.get(1).exactMatch().isEmpty());assertEquals(2,proposals.get(1).suggestions().size());
    }
    @Test void matchingDoesNotDependOnTheDeviceLocale() {
        Locale previous=Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            var band=new CanonicalBand("insomnium",new Band("Insomnium"));
            var service=new ReviewFestivalBandsUseCase(()->new FestivalBandCatalog.Snapshot(List.of(band),List.of()));
            assertEquals(Optional.of(band),service.review(List.of(new Band("INSOMNIUM"))).get(0).exactMatch());
        } finally {Locale.setDefault(previous);}
    }
    @Test void ambiguousNonAsciiCaseMatchesAlwaysRemainAvailableForExplicitReview() {
        Locale previous=Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            for(var names:List.of(List.of("АББА","абба","Абба"),List.of("İSİM","isim","İsim"))) {
                var first=new CanonicalBand("first",new Band(names.get(0)));
                var second=new CanonicalBand("second",new Band(names.get(1)));
                var service=new ReviewFestivalBandsUseCase(()->new FestivalBandCatalog.Snapshot(List.of(first,second),List.of()));
                var proposal=service.review(List.of(new Band(names.get(2)))).get(0);
                assertTrue(proposal.exactMatch().isEmpty());
                assertEquals(Set.of(first,second),new HashSet<>(proposal.suggestions()));
            }
        } finally {Locale.setDefault(previous);}
    }

    @Test void exactNamesAreCertainButFuzzyAndRememberedAliasesRequireExplicitChoice() {
        var rows=review().review(List.of(new Band("Abbie Falls"),new Band("Abbie Fall"),new Band("AF BAND"),new Band("Unrelated")));
        assertEquals(Optional.of(known),rows.get(0).exactMatch());
        assertEquals(List.of(known),rows.get(1).suggestions());
        assertEquals(Optional.empty(),rows.get(1).exactMatch());
        assertEquals(List.of(known),rows.get(2).suggestions());
        assertEquals(Optional.empty(),rows.get(2).exactMatch());
        assertTrue(rows.get(3).suggestions().isEmpty());
    }
    @Test void reviewIsDistinctAndCancellationHasNoCreationSideEffects() {
        assertEquals(1,review().review(List.of(new Band("Abbie Fall"),new Band("Abbie Fall"))).size());
    }
    @Test void remembersOnlyAnExplicitSelectedCanonicalIdentity() {
        assertThrows(DomainValidationException.class,()->new ReviewedFestivalBand("Unknown",Optional.empty(),true));
        var choice=new ReviewedFestivalBand("AF band",Optional.of(known),true);
        assertEquals("band-1",choice.selected().orElseThrow().id());
        assertEquals("af band",ConfirmedBandAlias.key("  AF\t BAND  "));
    }
    @Test void reviewedCreationValidatesSessionAndDuplicateImportedRowsBeforeWriting() {
        AtomicInteger writes=new AtomicInteger();
        FestivalCreationGateway gateway=new FestivalCreationGateway() {
            public AddFestivalResult create(String g,String u,Festival f,List<Band> b) { fail("Legacy path must not receive reviewed choices");return null; }
            public AddFestivalResult createReviewed(String g,String u,Festival f,List<ReviewedFestivalBand> b) { writes.incrementAndGet();assertEquals("band-1",b.get(0).selected().orElseThrow().id());return AddFestivalResult.added(1,0,1); }
        };
        var useCase=new AddFestivalUseCase(gateway);
        var selected=new ReviewedFestivalBand("AF band",Optional.of(known),true);
        assertFalse(useCase.addReviewedFestival("","user","new","Next",List.of(selected)).success());
        assertFalse(useCase.addReviewedFestival("g","u","new","Next",List.of()).success());
        assertFalse(useCase.addReviewedFestival("g","u","new","Next",List.of(selected,selected)).success());
        assertTrue(useCase.addReviewedFestival("g","u","new","Next",List.of(selected)).success());
        assertEquals(1,writes.get());
    }
}
