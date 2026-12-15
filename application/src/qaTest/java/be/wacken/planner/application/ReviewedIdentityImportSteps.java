package be.wacken.planner.application;

import be.wacken.planner.domain.*;
import io.cucumber.java.en.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Real application review/apply operations. Provider evidence is fixture data, not a live verification claim. */
public final class ReviewedIdentityImportSteps {
    private final Band uploaded=new Band("Uploaded Act",Optional.of("Keep biography"),Optional.empty(),Optional.of("https://youtube.test/original"),Optional.empty());
    private final Band known=new Band("Known One",Optional.of("Canonical biography"),Optional.empty(),Optional.empty(),Optional.empty());
    private final List<Band> catalog=new ArrayList<>();
    private final List<Festival> festivalData=new ArrayList<>();
    private final List<FestivalLineupEntry> lineupData=new ArrayList<>();
    private final BandRepository bands=mock(BandRepository.class);
    private final FestivalRepository festivals=mock(FestivalRepository.class);
    private final FestivalLineupRepository lineups=mock(FestivalLineupRepository.class);
    private final ConfirmedBandLinkRepository confirmedLinks=new ConfirmedBandLinksFixture();
    private final PersonalBandRatingRepository opinions=mock(PersonalBandRatingRepository.class);
    private List<PersonalBandRating> accepted;
    private List<Band> originalCatalog;
    private List<FestivalLineupEntry> originalLineup;
    private List<String> candidates;
    private BandMetadataSearchResult search;
    private ImportFestivalCsvResult imported;
    private final StageRepository stages=mock(StageRepository.class);
    private final PerformanceRepository performances=mock(PerformanceRepository.class);
    private final StageDistanceRepository distances=mock(StageDistanceRepository.class);
    private final FoodOptionRepository food=mock(FoodOptionRepository.class);
    @Given("a reviewed identity fixture with a stable festival and retained opinions")
    public void fixture(){
        catalog.addAll(List.of(uploaded,known,new Band("Known Two")));
        festivalData.add(Festival.active("stable-festival","Original Festival"));
        lineupData.add(new FestivalLineupEntry("stable-festival",uploaded,"Uploaded Act"));
        accepted=List.of(new PersonalBandRating("member",known,Rating.of(3),"source","Source","event",Instant.parse("2026-07-29T20:00:00Z")));
        when(opinions.findByUser("member")).thenReturn(accepted);
        when(bands.findAll()).thenAnswer(i->List.copyOf(catalog));
        when(bands.findByName(anyString())).thenAnswer(i->catalog.stream().filter(b->b.name().equals(i.getArgument(0))).findFirst());
        doAnswer(i->{Band b=i.getArgument(0);catalog.removeIf(old->old.name().equals(b.name()));catalog.add(b);return null;}).when(bands).save(any());
        doAnswer(i->{catalog.clear();catalog.addAll(i.getArgument(0));return null;}).when(bands).replaceAll(anyList());
        when(festivals.findAll()).thenAnswer(i->List.copyOf(festivalData));
        doAnswer(i->{Festival f=i.getArgument(0);festivalData.clear();festivalData.add(f);return null;}).when(festivals).save(any());
        when(lineups.findByFestival("stable-festival")).thenAnswer(i->List.copyOf(lineupData));
        doAnswer(i->{lineupData.clear();lineupData.addAll(i.getArgument(1));return null;}).when(lineups).saveAllForFestival(anyString(),anyList());
        when(stages.findAll()).thenReturn(List.of());when(performances.findAll()).thenReturn(List.of());when(distances.findAll()).thenReturn(List.of());when(food.findAll()).thenReturn(List.of());
        originalCatalog=List.copyOf(catalog);originalLineup=List.copyOf(lineupData);
    }
    @When("^identity review searches for (.+)$")
    public void identitySearch(String term){candidates=new ReviewImportedBandLinksUseCase(festivals,lineups,bands,confirmedLinks).search("Uploaded Act","Uploaded Act",term).candidateBandNames();}
    @Then("exactly {int} candidates are visible and no identity or opinion is written")
    public void noSilent(int count){assertEquals(count,candidates.size());if(count==2)assertEquals(List.of("Known One","Known Two"),candidates);unchanged();verify(lineups,never()).saveAllForFestival(anyString(),anyList());}
    @When("^the identity reviewer chooses (.+)$")
    public void choice(String selected){assertTrue(new LinkImportedBandUseCase(festivals,lineups,bands,confirmedLinks).link("Uploaded Act","Uploaded Act",selected.equals("no-match")?"":selected).success());}
    @Then("the confirmed link names Known One and the uploaded lineup stays unchanged")
    public void linked(){assertEquals(1,lineupData.size());assertEquals(uploaded,lineupData.get(0).band());assertEquals("Uploaded Act",lineupData.get(0).uploadedDisplayName());assertEquals("Known One",confirmedLinks.findByFestival("stable-festival").get(0).targetBandName());assertEquals(known,bands.findByName("Known One").orElseThrow());}
    @Then("no confirmed link is stored and the uploaded lineup stays unchanged")
    public void noConfirmedLink(){assertEquals(1,lineupData.size());assertEquals(uploaded,lineupData.get(0).band());assertEquals("Uploaded Act",lineupData.get(0).uploadedDisplayName());assertTrue(confirmedLinks.findByFestival("stable-festival").isEmpty());}
    @Then("accepted opinions remain attached to their original identity")
    public void opinionsRetained(){assertEquals(accepted,opinions.findByUser("member"));assertEquals("Known One",accepted.get(0).band().name());assertEquals(3,accepted.get(0).rating().value());verify(opinions,never()).findByUserAndBand(anyString(),any());}
    @When("^the metadata provider returns a sourced image proposal and the reviewer chooses (accept|cancel)$")
    public void metadata(String decision){
        BandMetadataLookupProvider provider=new BandMetadataLookupProvider(){
            public String name(){return "Reviewed fixture source";}
            public boolean configured(){return true;}
            public List<BandMetadataProviderCandidate> search(String name){return List.of(new BandMetadataProviderCandidate("Uploaded Act",Optional.of("Replacement biography"),Optional.of("https://images.test/reviewed"),Optional.of("https://youtube.test/replacement"),Optional.empty(),Optional.of("https://source.test/artist"),90));}
        };
        search=new SearchBandMetadataUseCase(bands,List.of(provider)).search("Uploaded Act");
        assertEquals(originalCatalog,catalog);assertEquals(1,search.proposals().size());assertEquals(BandMetadataField.IMAGE_URL,search.proposals().get(0).field());
        if(decision.equals("accept"))assertEquals(1,new ApplyBandMetadataProposalsUseCase(bands).apply("Uploaded Act",search.proposals()).updatedFields());
        else verify(bands,never()).save(any()); // Cancel discards review; it invokes no apply.
    }
    @Then("^the image is (.+) while existing biography and music link are retained$")
    public void image(String value){var band=bands.findByName("Uploaded Act").orElseThrow();assertEquals(value.equals("none")?Optional.empty():Optional.of(value),band.imageUrl());assertEquals(uploaded.biography(),band.biography());assertEquals(uploaded.youtubeUrl(),band.youtubeUrl());}
    @Then("the proposal retains its provider source URL and candidate name")
    public void evidence(){var proposal=search.proposals().get(0);assertEquals("Reviewed fixture source",proposal.sourceName());assertEquals(Optional.of("https://source.test/artist"),proposal.sourceUrl());assertEquals("Uploaded Act",proposal.candidateName());assertEquals(90,proposal.confidence());}
    private ApplyBandMetadataProposalsResult replacement;
    @When("an existing music link receives a replacement metadata proposal")
    public void overwrite(){replacement=new ApplyBandMetadataProposalsUseCase(bands).apply("Uploaded Act",List.of(new BandMetadataProposal("Uploaded Act",BandMetadataField.YOUTUBE_URL,"https://youtube.test/replacement","Fixture",Optional.of("https://source.test/artist"),"Uploaded Act",90)));}
    @Then("the original music link is retained and the replacement is skipped")
    public void skipped(){assertEquals(0,replacement.updatedFields());assertEquals(1,replacement.skippedFields());assertEquals(uploaded.youtubeUrl(),bands.findByName("Uploaded Act").orElseThrow().youtubeUrl());}
    private ReviewFestivalCsvUseCase csv(java.util.function.Consumer<Runnable> transaction){return new ReviewFestivalCsvUseCase(bands,stages,performances,distances,food,festivals,lineups,transaction);}

    private ReviewFestivalCsvUseCase identityImport;
    private ReviewFestivalCsvUseCase.Review pendingImport;
    private String importedSpelling;
    @When("^the existing lineup is reimported with a different CSV ID and a (capitalisation|internal-spacing|confirmed-alias) spelling$")
    public void reimportSpelling(String kind) {
        importedSpelling=switch(kind){case "capitalisation"->"UPLOADED ACT";case "internal-spacing"->"Uploaded  Act";default->"Stage nickname";};
        var alias=new ConfirmedBandAlias("Stage nickname",new CanonicalBand("stable-uploaded",uploaded),"member",Instant.EPOCH);
        var catalog=new FestivalBandCatalog.Snapshot(List.of(new CanonicalBand("stable-uploaded",uploaded)),List.of(alias));
        identityImport=new ReviewFestivalCsvUseCase(bands,stages,performances,distances,food,festivals,lineups,Runnable::run,()->catalog);
        pendingImport=identityImport.review(files("band_id,name\ndifferent-generated-id,"+importedSpelling+"\n"));
        assertEquals(kind.equals("capitalisation")?0:1,pendingImport.unresolvedLinks().size());
        assertTrue(pendingImport.changes().stream().noneMatch(c->c.valid()&&c.operation().equals("REMOVE")));
        unchanged();
    }
    @Then("explicit identity confirmation produces no lineup changes or persistence writes")
    public void canonicalNoop() {
        var resolved=pendingImport.unresolvedLinks().isEmpty()?pendingImport
            :identityImport.resolve(pendingImport,importedSpelling,Optional.of("stable-uploaded"));
        assertTrue(resolved.unresolvedLinks().isEmpty());assertTrue(resolved.changes().isEmpty());
        assertTrue(identityImport.apply(resolved,Set.of()).success());
        verify(bands,never()).replaceAll(anyList());verify(lineups,never()).saveAllForFestival(anyString(),anyList());
        unchanged();
    }
    @Then("the case-only import needs no identity choices and writes nothing")
    public void caseOnlyNoop() {
        assertTrue(pendingImport.unresolvedLinks().isEmpty());canonicalNoop();
    }
    private FestivalCsvFiles files(String text){return new FestivalCsvFiles(text,"","","","");}
    @When("^local CSV identity review receives an uppercase spelling and the reviewer chooses (match|separate)$")
    public void localIdentityChoice(String choice) {
        var service=csv(Runnable::run);
        var review=service.review(files("band_id,name\nu,UPLOADED ACT!\n"));
        assertEquals(1,review.unresolvedLinks().size());
        assertFalse(service.apply(review,Set.of()).success());
        assertEquals(originalCatalog,catalog);assertEquals(originalLineup,lineupData);
        review=service.resolve(review,"UPLOADED ACT!",choice.equals("match")?Optional.of("Uploaded Act"):Optional.empty());
        assertTrue(review.unresolvedLinks().isEmpty());
        assertTrue(service.apply(review,review.changes().stream().map(ReviewFestivalCsvUseCase.Change::key)
            .collect(java.util.stream.Collectors.toSet())).success());
    }
    @Then("^the local CSV lineup uses (.+) while canonical metadata and opinions are preserved$")
    public void localIdentityResult(String name) {
        assertEquals(1,lineupData.size());assertEquals(name,lineupData.get(0).band().name());
        assertTrue(catalog.contains(uploaded));assertTrue(catalog.contains(known));opinionsRetained();
    }
    @When("CSV review adds New Act and the reviewer accepts only its addition")
    public void addition(){var service=csv(Runnable::run);var review=service.review(files("band_id,name\nn,New Act\n"));var add=review.changes().stream().filter(c->c.identity().equals("New Act")).findFirst().orElseThrow();assertEquals("ADD",add.operation());assertTrue(service.apply(review,Set.of(add.key())).success());}
    @Then("both uploaded and new bands remain in the festival with known catalog metadata retained")
    public void combined(){assertEquals(Set.of("Uploaded Act","New Act"),lineupData.stream().map(e->e.band().name()).collect(java.util.stream.Collectors.toSet()));assertTrue(catalog.contains(known));assertTrue(catalog.contains(uploaded));assertTrue(catalog.contains(new Band("New Act")));}
    @When("^CSV review receives (valid|invalid|duplicate) rows and the reviewer attempts (reject|accept)$")
    public void rejected(String kind,String action){var service=csv(Runnable::run);String text=switch(kind){case "valid"->"band_id,name\nn,New Act\n";case "invalid"->"band_id,name\nn,\n";default->"band_id,name\na,New Act\nb,New Act\n";};var review=service.review(files(text));Set<String> selected=action.equals("reject")?Set.of():review.changes().stream().map(ReviewFestivalCsvUseCase.Change::key).collect(java.util.stream.Collectors.toSet());imported=service.apply(review,selected);if(!action.equals("reject"))assertFalse(imported.success());}
    @Then("no catalog lineup or opinion data changes")
    public void unchanged(){assertEquals(originalCatalog,catalog);assertEquals(originalLineup,lineupData);opinionsRetained();}
    @When("the import transaction is unavailable before persistence")
    public void unavailable(){var service=csv(work->{throw new IllegalStateException("Fixture transaction unavailable");});var review=service.review(files("band_id,name\nn,New Act\n"));var add=review.changes().stream().filter(c->c.identity().equals("New Act")).findFirst().orElseThrow();imported=service.apply(review,Set.of(add.key()));}
    @Then("the import fails and no catalog lineup or opinion data changes")
    public void failed(){assertFalse(imported.success());unchanged();verify(bands,never()).replaceAll(anyList());}
    private FestivalRatingReference originalReference;
    private CanonicalBand canonical;
    @When("accepted metadata changes and the active festival is renamed")
    public void rename(){canonical=new CanonicalBand("stable-canonical",known);originalReference=canonical.ratingReference("member","stable-festival");assertEquals(1,new ApplyBandMetadataProposalsUseCase(bands).apply("Known One",List.of(new BandMetadataProposal("Known One",BandMetadataField.IMAGE_URL,"https://images.test/reviewed","Fixture",Optional.empty(),"Known One",90))).updatedFields());canonical=new CanonicalBand(canonical.id(),bands.findByName("Known One").orElseThrow());assertTrue(new RenameActiveFestivalUseCase(festivals).rename("Renamed Festival").success());}
    @Then("the canonical band and festival references remain stable with retained opinions")
    public void stable(){assertEquals(originalReference,canonical.ratingReference("member",festivalData.get(0).id()));assertEquals("Renamed Festival",festivalData.get(0).name());assertEquals(Optional.of("https://images.test/reviewed"),canonical.band().imageUrl());assertEquals(originalLineup,lineupData);opinionsRetained();}
    private static final String ARTIST="11111111-1111-4111-8111-111111111111";
    private static final String YOUTUBE="https://www.youtube.com/channel/UC1234567890123456789012";
    private static final String SPOTIFY="https://open.spotify.com/artist/1234567890123456789012";
    private static final String SITE="https://band.example/music";
    private FindBandMusicLinksUseCase.Review musicReview;
    private MusicLinkEvidence proof(String id){return new MusicLinkEvidence(id,"Uploaded Act","Group","Metal band",List.of(),
        "https://musicbrainz.org/artist/"+id,"https://www.wikidata.org/wiki/Q123",id,"Uploaded Act",
        List.of(SITE),List.of(SITE),List.of(YOUTUBE),List.of(SPOTIFY),List.of(new MusicLinkEvidence.Page(SITE,List.of(YOUTUBE,SPOTIFY))));}
    @When("^music discovery receives (verified|name-only|ambiguous|absent|interrupted) evidence and the reviewer chooses (accept|cancel)$")
    public void verifiedMusic(String kind,String choice){
        // Actual verification policy consumes retrieved facts; the provider never supplies a verified flag.
        bands.save(new Band("Uploaded Act",uploaded.biography(),Optional.empty(),Optional.of(YOUTUBE),Optional.empty()));
        MusicLinkEvidence nameOnly=new MusicLinkEvidence(ARTIST,"Uploaded Act","Group","Name only",List.of(),
          "https://musicbrainz.org/artist/"+ARTIST,"","","",List.of(),List.of(),List.of(YOUTUBE),List.of(SPOTIFY),List.of());
        List<MusicLinkEvidence> facts=switch(kind){case "name-only"->List.of(nameOnly);case "ambiguous"->List.of(proof(ARTIST),proof("22222222-2222-4222-8222-222222222222"));case "absent"->List.of();default->List.of(proof(ARTIST));};
        var service=new FindBandMusicLinksUseCase(bands,lineups,term->new MusicLinkLookupProvider.Lookup(facts,List.of()));
        clearInvocations(bands);
        musicReview=service.searchBand("Uploaded Act","Uploaded Act",()->kind.equals("interrupted"));
        verify(bands,never()).save(any());
        if(kind.equals("verified"))assertTrue(musicReview.candidates().get(0).verified());
        else assertTrue(musicReview.candidates().stream().noneMatch(FindBandMusicLinksUseCase.Candidate::verified));
        if(choice.equals("accept")){var result=service.approve(musicReview,0);assertEquals(kind.equals("verified"),result.success());}
        else verify(bands,never()).save(any());
    }
    @Then("^music review state is (\\w+) and the missing Spotify profile is (yes|no)$")
    public void musicResult(String state,String saved){assertEquals(state,musicReview.state().name());assertEquals(saved.equals("yes")?Optional.of(SPOTIFY):Optional.empty(),bands.findByName("Uploaded Act").orElseThrow().spotifyUrl());}
    @Then("the original biography and existing YouTube profile remain unchanged")
    public void retainedMusic(){var current=bands.findByName("Uploaded Act").orElseThrow();assertEquals(uploaded.biography(),current.biography());assertEquals(Optional.of(YOUTUBE),current.youtubeUrl());assertEquals("Uploaded Act",current.name());opinionsRetained();}
}
