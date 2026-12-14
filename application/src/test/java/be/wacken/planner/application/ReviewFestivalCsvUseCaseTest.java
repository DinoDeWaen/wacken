package be.wacken.planner.application;

import be.wacken.planner.domain.*;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

final class ReviewFestivalCsvUseCaseTest {
    private final BandRepository bands=mock(BandRepository.class);
    private final StageRepository stages=mock(StageRepository.class);
    private final PerformanceRepository performances=mock(PerformanceRepository.class);
    private final StageDistanceRepository distances=mock(StageDistanceRepository.class);
    private final FoodOptionRepository food=mock(FoodOptionRepository.class);
    private final FestivalRepository festivals=mock(FestivalRepository.class);
    private final FestivalLineupRepository lineups=mock(FestivalLineupRepository.class);
    private final Band known=new Band("Known",Optional.of("Golden"),Optional.empty(),Optional.of("https://youtube.test/known"),Optional.empty());
    private ReviewFestivalCsvUseCase useCase;
    @BeforeEach void baseline() {
        when(bands.findAll()).thenReturn(List.of(known,new Band("Other festival")));
        when(stages.findAll()).thenReturn(List.of(new Stage("Main")));
        when(performances.findAll()).thenReturn(List.of());when(distances.findAll()).thenReturn(List.of());when(food.findAll()).thenReturn(List.of());
        when(festivals.findAll()).thenReturn(List.of(Festival.active("active","Active")));
        when(lineups.findByFestival("active")).thenReturn(List.of(new FestivalLineupEntry("active",known,"Known upload")));
        useCase=new ReviewFestivalCsvUseCase(bands,stages,performances,distances,food,festivals,lineups,Runnable::run);
    }
    private FestivalCsvFiles files(String csv) {return new FestivalCsvFiles(csv,"","","","");}
    private Set<String> validKeys(ReviewFestivalCsvUseCase.Review review) {
        return review.changes().stream().filter(ReviewFestivalCsvUseCase.Change::valid).map(ReviewFestivalCsvUseCase.Change::key).collect(java.util.stream.Collectors.toSet());
    }
    @Test void nonexactMatchNeedsExplicitChoiceBeforeAnyImportAndThenProducesNoFalseChanges() {
        var review=useCase.review(files("band_id,name\nx,KNOWN\n"));
        assertEquals(1,review.unresolvedLinks().size());
        assertTrue(review.changes().isEmpty());
        assertFalse(useCase.apply(review,Set.of()).success());
        var resolved=useCase.resolve(review,"KNOWN",Optional.of("Known"));
        assertTrue(resolved.unresolvedLinks().isEmpty());
        assertTrue(resolved.changes().isEmpty());
        assertTrue(useCase.apply(resolved,Set.of()).success());
        verify(bands,never()).replaceAll(anyList());
    }
    @Test void explicitSeparateCreatesAnAdditionWithoutMergingOrDeletingTheOriginal() {
        var review=useCase.resolve(useCase.review(files("band_id,name\nx,KNOWN\n")),"KNOWN",Optional.empty());
        assertTrue(review.unresolvedLinks().isEmpty());
        assertEquals(Set.of("BAND:KNOWN","BAND:Known"),validKeys(review));
        assertTrue(useCase.apply(review,Set.of("BAND:KNOWN")).success());
        verify(bands).replaceAll(argThat(rows->rows.contains(known)&&rows.contains(new Band("KNOWN"))));
        verify(lineups).saveAllForFestival(eq("active"),argThat(rows->rows.size()==2));
    }
    @Test void selectedCanonicalIdentityAlsoResolvesCompanionPerformanceReferences() {
        var review=useCase.review(new FestivalCsvFiles("band_id,name\nk,KNOWN\n","",
            "performance_id,band_id,stage_id,start_at,end_at\np,k,Main,2027-08-01T18:00:00,2027-08-01T19:00:00\n","",""));
        review=useCase.resolve(review,"KNOWN",Optional.of("Known"));
        assertEquals(1,review.changes().size());assertEquals("PERFORMANCE",review.changes().get(0).kind());
        assertTrue(useCase.apply(review,validKeys(review)).success());
        verify(performances).replaceAll(argThat(rows->rows.size()==1&&rows.get(0).band().name().equals("Known")));
    }
    @Test void aliasSuggestionsRequireApprovalAndChangedAliasesRejectSaving() {
        var canonical=new CanonicalBand("stable-known-id",known);
        var alias=new ConfirmedBandAlias("Unrelated spelling",canonical,"member",java.time.Instant.EPOCH);
        var snapshot=new java.util.concurrent.atomic.AtomicReference<>(new FestivalBandCatalog.Snapshot(List.of(canonical),List.of(alias)));
        var service=new ReviewFestivalCsvUseCase(bands,stages,performances,distances,food,festivals,lineups,Runnable::run,snapshot::get);
        var review=service.review(files("band_id,name\na,Unrelated spelling\nn,New\n"));
        assertEquals(1,review.unresolvedLinks().size());
        assertThrows(DomainValidationException.class,()->service.resolve(review,"Unrelated spelling",Optional.of("forged")));
        var resolved=service.resolve(review,"Unrelated spelling",Optional.of("stable-known-id"));
        assertEquals(Set.of("BAND:New"),validKeys(resolved));
        snapshot.set(new FestivalBandCatalog.Snapshot(List.of(canonical),List.of()));
        assertFalse(service.apply(resolved,Set.of("BAND:New")).success());
        verify(bands,never()).replaceAll(anyList());
    }
    @Test void twoExplicitSpellingsForOneCanonicalBandDoNotCreateDuplicates() {
        var review=useCase.review(files("band_id,name\na,KNOWN\nb,known\n"));
        review=useCase.resolve(review,"KNOWN",Optional.of("Known"));
        review=useCase.resolve(review,"known",Optional.of("Known"));
        assertTrue(review.unresolvedLinks().isEmpty());assertTrue(review.changes().isEmpty());
    }
    @Test void linkingAnAdditionRetainsUploadedLabelAndCanonicalMetadata() {
        Band other=new Band("Other festival",Optional.of("Canonical biography"),Optional.empty(),Optional.of("https://youtube.test/original"),Optional.empty());
        when(bands.findAll()).thenReturn(List.of(known,other));
        var review=useCase.resolve(useCase.review(files("band_id,name\na,OTHER FESTIVAL\n")),"OTHER FESTIVAL",Optional.of("Other festival"));
        assertTrue(useCase.apply(review,Set.of("BAND:Other festival")).success());
        verify(lineups).saveAllForFestival(eq("active"),argThat(rows->rows.size()==2&&rows.stream().anyMatch(
            row->row.band().equals(other)&&row.uploadedDisplayName().equals("OTHER FESTIVAL"))));
        verify(bands).replaceAll(argThat(rows->rows.contains(other)&&rows.contains(known)&&rows.size()==2));
    }
    @Test void reportedFullCsvHas29RealAdditionsOneRemovalAndNoChangesOnRepeat() throws Exception {
        String oldCsv=java.nio.file.Files.readString(java.nio.file.Path.of("../data/summer-breeze-2027/bands.csv"));
        var catalog=FestivalCsvReader.bandNames(oldCsv).stream().map(Band::new).toList();
        when(bands.findAll()).thenReturn(catalog);
        when(lineups.findByFestival("active")).thenReturn(catalog.stream().map(b->new FestivalLineupEntry("active",b,b.name())).toList());
        String csv;
        try(var fixture=getClass().getResourceAsStream("/summer_breeze_2027_import.csv")) {
            csv=new String(Objects.requireNonNull(fixture).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        }
        var review=useCase.review(files(csv));
        for(var proposal:review.links()) {
            Optional<String> selected=catalog.stream().map(Band::name).filter(n->n.equalsIgnoreCase(proposal.uploadedName())).findFirst();
            if(proposal.uploadedName().equals("FLESHGOD APOCALPYSE"))selected=Optional.of("Fleshgod Apocalypse");
            review=useCase.resolve(review,proposal.uploadedName(),selected);
        }
        assertTrue(review.unresolvedLinks().isEmpty());assertTrue(review.changes().stream().allMatch(ReviewFestivalCsvUseCase.Change::valid));
        assertEquals(29,review.changes().stream().filter(c->c.operation().equals("ADD")).count());
        assertEquals(List.of("Regarde Les Hommes Tomber"),review.changes().stream().filter(c->c.operation().equals("REMOVE")).map(ReviewFestivalCsvUseCase.Change::identity).toList());
        assertTrue(review.changes().stream().noneMatch(c->c.identity().equalsIgnoreCase("Abbie Falls")));
        var decisions=review.decisions();
        doAnswer(i->{when(bands.findAll()).thenReturn(i.getArgument(0));return null;}).when(bands).replaceAll(anyList());
        doAnswer(i->{when(lineups.findByFestival("active")).thenReturn(i.getArgument(1));return null;}).when(lineups).saveAllForFestival(anyString(),anyList());
        assertTrue(useCase.apply(review,validKeys(review)).success());
        var repeated=useCase.review(files(csv));
        for(var proposal:repeated.links())repeated=useCase.resolve(repeated,proposal.uploadedName(),decisions.get(proposal.uploadedName()));
        assertTrue(repeated.changes().isEmpty());assertTrue(useCase.apply(repeated,Set.of()).success());
    }
    @Test void summerBreezeCapitalisationMustNotProposeRemovingAndReaddingAbbieFalls() throws Exception {
        Band abbie=new Band("Abbie Falls",Optional.of("Canonical biography"),Optional.empty(),
            Optional.of("https://youtube.test/abbie"),Optional.empty());
        when(bands.findAll()).thenReturn(List.of(abbie));
        when(lineups.findByFestival("active")).thenReturn(List.of(
            new FestivalLineupEntry("active",abbie,"Abbie Falls")));
        String csv;
        try(var fixture=getClass().getResourceAsStream("/summer_breeze_2027_import.csv")) {
            assertNotNull(fixture);
            csv=new String(fixture.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        }
        var review=useCase.review(files(csv));
        assertFalse(review.changes().stream().anyMatch(change->change.valid()
            && (change.identity().equals("Abbie Falls")||change.identity().equals("ABBIE FALLS"))),
            "Case-only canonical matches must not propose lineup replacements");
        assertTrue(review.pendingIdentities().stream().noneMatch(p->p.uploadedName().equals("ABBIE FALLS")));
        verify(bands,never()).replaceAll(anyList());
        verify(lineups,never()).saveAllForFestival(anyString(),anyList());
    }

    @Test void exactNameWithDifferentCsvIdAndSurroundingWhitespaceIsAlreadyUnchanged() {
        var review=useCase.review(files("band_id,name\nnew-generated-id,  Known  \n"));
        assertTrue(review.changes().isEmpty());
        assertTrue(useCase.apply(review,Set.of()).success());
        verify(bands,never()).replaceAll(anyList());
        verify(lineups,never()).saveAllForFestival(anyString(),anyList());
        verify(stages,never()).replaceAll(anyList());
        verify(performances,never()).replaceAll(anyList());
        verify(distances,never()).replaceAll(anyList());
        verify(food,never()).replaceAll(anyList());
    }

    @Test void automaticCaseMatchKeepsCanonicalIdentityMetadataAndPerformanceReferences() {
        var files=new FestivalCsvFiles("band_id,name\ngenerated,KNOWN\n","",
            "performance_id,band_id,stage_id,start_at,end_at\np,generated,Main,2027-08-01T18:00:00,2027-08-01T19:00:00\n","","");
        var resolved=useCase.review(files);
        assertTrue(resolved.pendingIdentities().isEmpty());
        assertEquals(1,resolved.changes().size());
        assertEquals("Known",resolved.changes().get(0).after().get("band"));
        assertTrue(useCase.apply(resolved,validKeys(resolved)).success());
        verify(bands).replaceAll(List.of(known,new Band("Other festival")));
        verify(lineups).saveAllForFestival("active",List.of(new FestivalLineupEntry("active",known,"Known upload")));
    }

    @Test void confirmedAliasAndCaseVariantCanSelectOneCanonicalLineupWithoutDuplicates() {
        var alias=new ConfirmedBandAlias("Unrelated alias",new CanonicalBand("canonical-id",known),"member",java.time.Instant.EPOCH);
        useCase=new ReviewFestivalCsvUseCase(bands,stages,performances,distances,food,festivals,lineups,Runnable::run,()->List.of(alias));
        var pending=useCase.review(files("band_id,name\na,KNOWN\nb,Unrelated alias\n"));
        assertEquals(List.of("Unrelated alias"),pending.pendingIdentities().stream().map(ReviewFestivalBandsUseCase.Proposal::uploadedName).toList());
        var resolved=useCase.resolveIdentities(pending,Map.of("Unrelated alias","Known"));
        assertTrue(resolved.changes().isEmpty(),"Two explicit choices of one canonical band must not create duplicate/invalid lineup changes");
        assertTrue(useCase.apply(resolved,Set.of()).success());
        verify(bands,never()).replaceAll(anyList());
        verify(lineups,never()).saveAllForFestival(anyString(),anyList());
    }

    @Test void ambiguousChoicesAreNeverSelectedAndForgedOrStaleChoicesAreRejected() {
        when(bands.findAll()).thenReturn(List.of(known,new Band("KNOWN")));
        var pending=useCase.review(files("band_id,name\nx,KNOWn\n"));
        assertEquals(2,pending.pendingIdentities().get(0).suggestions().size());
        assertTrue(pending.changes().stream().noneMatch(c->c.valid()&&c.operation().equals("REMOVE")));
        assertThrows(DomainValidationException.class,()->useCase.resolveIdentities(pending,Map.of()));
        assertThrows(DomainValidationException.class,()->useCase.resolveIdentities(pending,Map.of("KNOWn","Forged")));
        var separate=useCase.resolveIdentities(pending,Map.of("KNOWn",""));
        assertTrue(separate.changes().stream().anyMatch(c->c.identity().equals("KNOWn")&&c.operation().equals("ADD")));
        when(bands.findAll()).thenReturn(List.of(known));
        assertThrows(DomainValidationException.class,()->useCase.resolveIdentities(pending,Map.of("KNOWn","Known")));
        verify(bands,never()).replaceAll(anyList());
    }

    @Test void actualSummerBreezeUpdateHasOnly29AdditionsAndOneRemovalAfterExplicitReview() throws Exception {
        String oldCsv=java.nio.file.Files.readString(java.nio.file.Path.of("../data/summer-breeze-2027/bands.csv"));
        var catalog=FestivalCsvReader.bandNames(oldCsv).stream().map(Band::new).toList();
        when(bands.findAll()).thenReturn(catalog);
        when(lineups.findByFestival("active")).thenReturn(catalog.stream().map(b->new FestivalLineupEntry("active",b,b.name())).toList());
        String csv;
        try(var fixture=getClass().getResourceAsStream("/summer_breeze_2027_import.csv")) {
            csv=new String(Objects.requireNonNull(fixture).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        }
        var pending=useCase.review(files(csv));
        assertTrue(pending.pendingIdentities().stream().noneMatch(p->catalog.stream().anyMatch(b->b.name().equalsIgnoreCase(p.uploadedName()))),
            "All 61 case-only matches must be skipped without individual choices");
        Map<String,String> choices=new LinkedHashMap<>();
        for(var proposal:pending.pendingIdentities()) {
            String chosen=catalog.stream().map(Band::name).filter(n->n.equalsIgnoreCase(proposal.uploadedName())).findFirst().orElse("");
            if(proposal.uploadedName().equals("FLESHGOD APOCALPYSE"))chosen="Fleshgod Apocalypse";
            choices.put(proposal.uploadedName(),chosen);
        }
        var resolved=useCase.resolveIdentities(pending,choices);
        assertTrue(resolved.changes().stream().allMatch(ReviewFestivalCsvUseCase.Change::valid));
        assertEquals(29,resolved.changes().stream().filter(c->c.operation().equals("ADD")).count());
        assertEquals(List.of("Regarde Les Hommes Tomber"),resolved.changes().stream().filter(c->c.operation().equals("REMOVE")).map(ReviewFestivalCsvUseCase.Change::identity).toList());
        assertTrue(resolved.changes().stream().noneMatch(c->c.identity().equalsIgnoreCase("Abbie Falls")));
        doAnswer(invocation->{when(bands.findAll()).thenReturn(invocation.getArgument(0));return null;}).when(bands).replaceAll(anyList());
        doAnswer(invocation->{when(lineups.findByFestival("active")).thenReturn(invocation.getArgument(1));return null;}).when(lineups).saveAllForFestival(anyString(),anyList());
        assertTrue(useCase.apply(resolved,validKeys(resolved)).success());
        var repeated=useCase.review(files(csv));
        assertTrue(repeated.pendingIdentities().stream().noneMatch(p->catalog.stream().anyMatch(b->b.name().equalsIgnoreCase(p.uploadedName()))));
        Map<String,String> repeatChoices=new LinkedHashMap<>();
        for(var proposal:repeated.pendingIdentities())repeatChoices.put(proposal.uploadedName(),choices.get(proposal.uploadedName()));
        assertTrue(useCase.resolveIdentities(repeated,repeatChoices).changes().isEmpty());
    }

    @Test void existingCatalogMatchOutsideLineupAddsOnlyTheCanonicalLineupEntry() {
        when(lineups.findByFestival("active")).thenReturn(List.of());
        var review=useCase.review(files("band_id,name\nforeign-csv-id,KNOWN\n"));
        assertTrue(review.pendingIdentities().isEmpty());assertEquals(1,review.changes().size());
        assertEquals("Known",review.changes().get(0).identity());assertEquals("ADD",review.changes().get(0).operation());
        assertTrue(useCase.apply(review,validKeys(review)).success());
        verify(bands).replaceAll(List.of(known,new Band("Other festival")));
        verify(lineups).saveAllForFestival("active",List.of(new FestivalLineupEntry("active",known,"Known")));
    }
    @Test void ambiguousNonAsciiCaseCollisionRequiresReviewInsteadOfProposingANewBand() {
        Band first=new Band("АББА"),second=new Band("абба");
        when(bands.findAll()).thenReturn(List.of(first,second));
        when(lineups.findByFestival("active")).thenReturn(List.of(new FestivalLineupEntry("active",first,first.name())));
        var review=useCase.review(files("band_id,name\nx,Абба\n"));
        assertEquals(1,review.pendingIdentities().size());
        assertEquals(2,review.pendingIdentities().get(0).suggestions().size());
        assertTrue(review.changes().stream().noneMatch(ReviewFestivalCsvUseCase.Change::valid));
        verify(bands,never()).replaceAll(anyList());
    }
    @Test void reviewShowsNewRemovedAndInvalidRowsWithoutWriting() {
        var review=useCase.review(files("band_id,name\nnew,New\nbad,\n"));
        assertTrue(review.changes().stream().anyMatch(r->r.identity().equals("New")&&r.operation().equals("ADD")&&r.valid()));
        assertTrue(review.changes().stream().anyMatch(r->!r.valid()));
        assertFalse(review.changes().stream().anyMatch(r->r.operation().equals("REMOVE")),"Invalid rows must not imply removals");
        verify(bands,never()).replaceAll(anyList());verify(lineups,never()).saveAllForFestival(anyString(),anyList());
    }
    @Test void acceptingOneNewBandKeepsRejectedLineupRemovalAndAllCanonicalMetadata() {
        var review=useCase.review(files("band_id,name\nnew,New\n"));
        var addition=review.changes().stream().filter(r->r.identity().equals("New")).findFirst().orElseThrow();
        assertTrue(useCase.apply(review,Set.of(addition.key())).success());
        verify(bands).replaceAll(argThat(rows->rows.contains(known)&&rows.contains(new Band("Other festival"))&&rows.contains(new Band("New"))));
        verify(lineups).saveAllForFestival(eq("active"),argThat(rows->rows.size()==2&&rows.stream().anyMatch(r->r.uploadedDisplayName().equals("Known upload"))));
    }
    @Test void acceptedLineupRemovalNeverDeletesTheCanonicalBand() {
        var review=useCase.review(files("band_id,name\n"));
        assertEquals(1,review.changes().size());var removal=review.changes().get(0);assertEquals("REMOVE",removal.operation());
        assertTrue(useCase.apply(review,Set.of(removal.key())).success());
        verify(bands).replaceAll(List.of(known,new Band("Other festival")));
        verify(lineups).saveAllForFestival("active",List.of());
    }
    @Test void rejectedOrInvalidRowsNeverWriteAndStaleBaselineRequiresFreshReview() {
        var review=useCase.review(files("band_id,name\nx,New\n"));
        assertFalse(useCase.apply(review,Set.of("forged")).success());
        when(stages.findAll()).thenReturn(List.of(new Stage("Changed")));
        assertFalse(useCase.apply(review,Set.of(review.changes().get(0).key())).success());
        verify(bands,never()).replaceAll(anyList());
        var invalid=useCase.review(files("wrong,title\nx,New\n"));
        assertTrue(invalid.changes().stream().noneMatch(ReviewFestivalCsvUseCase.Change::valid));
        assertFalse(useCase.apply(invalid,Set.of(invalid.changes().get(0).key())).success());
    }
    @Test void emptyCompanionSelectionRetainsDataAndSelectedDependencyConflictsBlockAllWrites() {
        var csv=new FestivalCsvFiles("band_id,name\nk,Known\nn,New\n","stage_id,name\ns,Main\n",
            "performance_id,band_id,stage_id,start_at,end_at\np,n,s,2027-08-01T18:00:00,2027-08-01T19:00:00\n","","");
        var review=useCase.review(csv);
        var performance=review.changes().stream().filter(r->r.kind().equals("PERFORMANCE")).findFirst().orElseThrow();
        assertFalse(useCase.apply(review,Set.of(performance.key())).success(),"Rejected band addition leaves a missing reference");
        verify(bands,never()).replaceAll(anyList());
    }

    @Test void acceptedMissingMetadataEnrichmentCannotEraseOrReplaceCanonicalLinks() {
        var review=useCase.review(files("band_id,name,biography,youtube_url,image_url\nk,Known,Overwrite,https://bad.test/replacement,https://images.test/new\n"));
        var change=review.changes().get(0);assertEquals("CHANGE",change.operation());
        assertEquals("Golden",change.after().get("biography"));assertEquals("https://youtube.test/known",change.after().get("youtube"));
        assertTrue(useCase.apply(review,validKeys(review)).success());
        verify(bands).replaceAll(argThat(rows->rows.stream().anyMatch(b->b.name().equals("Known")&&b.biography().equals(known.biography())
            &&b.youtubeUrl().equals(known.youtubeUrl())&&b.imageUrl().equals(Optional.of("https://images.test/new")))));
    }

    @Test void allFiveTypesCanBeReviewedAndOtherFestivalPerformancesArePreserved() {
        var archive=new Performance(new Band("Other festival"),new Stage("Main"),java.time.LocalDateTime.parse("2026-08-01T18:00:00"),java.time.LocalDateTime.parse("2026-08-01T19:00:00"),"archive");
        when(performances.findAll()).thenReturn(List.of(archive));
        var review=useCase.review(new FestivalCsvFiles("band_id,name\nk,Known\n","stage_id,name\ns,Main\nt,Side\n",
            "performance_id,band_id,stage_id,start_at,end_at\np,k,s,2027-08-01T18:00:00,2027-08-01T19:00:00\n",
            "from_stage_id,to_stage_id,walking_minutes\ns,t,7\n","food_id,name,near_stage_id\nf,Pizza,t\n"));
        assertTrue(review.changes().stream().allMatch(ReviewFestivalCsvUseCase.Change::valid));
        assertTrue(useCase.apply(review,validKeys(review)).success());
        verify(performances).replaceAll(argThat(rows->rows.size()==2&&rows.contains(archive)&&rows.stream().anyMatch(p->p.festivalId().equals("active"))));
        verify(distances).replaceAll(List.of(StageDistance.between(new Stage("Main"),new Stage("Side"),7)));
        verify(food).replaceAll(List.of(new FoodOption("Pizza")));
    }

    @Test void invalidDatesNumbersAmbiguousIdsAndDuplicateIdentitiesAreRowsThatCannotBeAccepted() {
        var review=useCase.review(new FestivalCsvFiles("band_id,name\nKnown,First\nKnown,Second\n",
            "stage_id,name\ns,Main\n","performance_id,band_id,stage_id,start_at,end_at\np,Known,s,invalid,also-invalid\n",
            "from_stage_id,to_stage_id,walking_minutes\ns,s,no-number\n","food_id,name,near_stage_id\nf,Pizza,unknown\n"));
        assertTrue(review.changes().stream().anyMatch(c->c.errors().stream().anyMatch(e->e.contains("ambiguous"))));
        assertTrue(review.changes().stream().noneMatch(ReviewFestivalCsvUseCase.Change::valid));
        var badDate=useCase.review(new FestivalCsvFiles("band_id,name\nk,Known\n","",
            "performance_id,band_id,stage_id,start_at,end_at\np,k,Main,invalid,2027-08-01T19:00:00\n","",""));
        assertFalse(badDate.changes().get(0).valid());
        var duplicate=useCase.review(files("band_id,name\na,Known\nb,Known\n"));
        assertEquals(2,duplicate.changes().size());assertTrue(duplicate.changes().stream().noneMatch(ReviewFestivalCsvUseCase.Change::valid));
    }

    @Test void selectedOverlapFailsBeforeWritesButRejectingOneShowAllowsTheOther() {
        var review=useCase.review(new FestivalCsvFiles("band_id,name\nk,Known\n","",
            "performance_id,band_id,stage_id,start_at,end_at\np,k,Main,2027-08-01T18:00:00,2027-08-01T19:00:00\nq,k,Main,2027-08-01T18:30:00,2027-08-01T19:30:00\n","",""));
        assertFalse(useCase.apply(review,validKeys(review)).success());verify(bands,never()).replaceAll(anyList());
        assertTrue(useCase.apply(review,Set.of(review.changes().get(0).key())).success());
    }

    @Test void malformedFileDoesNotInferRemovalWhileIndependentValidStageCanBeAccepted() {
        var review=useCase.review(new FestivalCsvFiles("band_id,name\nx,\"unterminated","stage_id,name\ns,Main\nt,Side\n","","",""));
        assertTrue(review.changes().stream().anyMatch(c->!c.valid()));
        assertTrue(useCase.apply(review,validKeys(review)).success());
        verify(bands).replaceAll(List.of(known,new Band("Other festival")));
        verify(stages).replaceAll(List.of(new Stage("Main"),new Stage("Side")));
    }

    @Test void extraOrMissingCsvCellsCannotBeSilentlyAccepted() {
        for(String csv:List.of("band_id,name\nx,New,unexpected\n","band_id,name\nx\n")) {
            var review=useCase.review(files(csv));
            assertTrue(review.changes().stream().noneMatch(ReviewFestivalCsvUseCase.Change::valid));
            assertTrue(review.changes().stream().noneMatch(r->r.operation().equals("REMOVE")));
        }
    }

    @Test void stageNamesContainingArrowSeparatorsCannotCollapseUnchangedDistances() {
        var first=StageDistance.between(new Stage("A → B"),new Stage("C"),7);
        var second=StageDistance.between(new Stage("A"),new Stage("B → C"),9);
        when(stages.findAll()).thenReturn(List.of(new Stage("A → B"),new Stage("C"),new Stage("A"),new Stage("B → C")));
        when(distances.findAll()).thenReturn(List.of(first,second));
        var review=useCase.review(files("band_id,name\nk,Known\nn,New\n"));
        assertTrue(useCase.apply(review,validKeys(review)).success());
        verify(distances).replaceAll(argThat(rows->rows.size()==2&&rows.containsAll(List.of(first,second))));
    }

    @Test void acceptedNewBandRetainsQuotedNameAndNormalizedMusicMetadata() {
        var review=useCase.review(files("band_id,name,biography,image_url,youtube_url,spotify_artist_id\n"
            +"new,\"AC, DC\",\"<p>A \"\"loud\"\" &amp; heavy band.</p>\",https://images.test/new,https://youtube.test/new,artist-new\n"));
        assertTrue(useCase.apply(review,validKeys(review)).success());
        var expected=new Band("AC, DC",Optional.of("A \"loud\" & heavy band."),
            Optional.of("https://images.test/new"),Optional.of("https://youtube.test/new"),
            Optional.of("https://open.spotify.com/artist/artist-new"));
        verify(bands).replaceAll(argThat(rows->rows.contains(expected)&&rows.contains(known)));
    }
}
