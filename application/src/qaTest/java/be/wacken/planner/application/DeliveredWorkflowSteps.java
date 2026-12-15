package be.wacken.planner.application;

import be.wacken.planner.domain.*;
import io.cucumber.java.en.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Real application use cases, controlled ports; not a database or device test. */
public final class DeliveredWorkflowSteps {
    private final Band uploaded = new Band("Any Given Day", Optional.of("Keep biography"), Optional.empty(), Optional.empty(), Optional.empty());
    private final Band canonical = new Band("Any given Day", Optional.of("Catalog biography"), Optional.empty(), Optional.of("https://youtube.test/catalog"), Optional.of("https://open.spotify.com/artist/catalog"));
    private final List<Festival> festivalData = new ArrayList<>(List.of(Festival.active("new", "New festival"), Festival.archived("old", "Old festival")));
    private final List<Band> catalog = new ArrayList<>(List.of(uploaded, canonical));
    private final Map<String, List<FestivalLineupEntry>> lineupData = new HashMap<>();
    private final Map<String, FestivalAfterRating> afterData = new HashMap<>();
    private final Map<String, Rating> planningData = new HashMap<>();
    private final FestivalRepository festivals = mock(FestivalRepository.class);
    private final FestivalLineupRepository lineups = mock(FestivalLineupRepository.class);
    private final BandRepository bands = mock(BandRepository.class);
    private final ConfirmedBandLinkRepository confirmedLinks = new ConfirmedBandLinksFixture();
    private final FestivalAfterRatingRepository after = mock(FestivalAfterRatingRepository.class);
    private final FestivalPlanningRatingRepository planning = mock(FestivalPlanningRatingRepository.class);
    private final PersonalBandRatingRepository established = mock(PersonalBandRatingRepository.class);
    private final PersonalBandRatingHistoryRepository history = mock(PersonalBandRatingHistoryRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-10-17T14:00:00Z"), ZoneOffset.UTC);
    private RateBandResult ratingResult;
    private String firstOperation;
    private Exception failure;
    private int gatewayCalls;
    private AddFestivalResult creation;
    private Festival createdFestival;
    private List<Band> createdBands;
    private BandLinkResult linkResult;
    private ViewArchivedFestivalHistoryUseCase.ArchivedFestivalHistory archive;
    private ReviewFestivalCsvUseCase csv;
    private ReviewFestivalCsvUseCase.Review review;
    private ImportFestivalCsvResult importResult;
    private final StageRepository stages = mock(StageRepository.class);
    private final PerformanceRepository performances = mock(PerformanceRepository.class);
    private final StageDistanceRepository distances = mock(StageDistanceRepository.class);
    private final FoodOptionRepository food = mock(FoodOptionRepository.class);
    private final ArchivedRatingCorrectionGateway corrections = mock(ArchivedRatingCorrectionGateway.class);
    private String exported;
    private List<BandListItem> visibleBands;
    private BandDetailItem detail;

    @Given("a delivered festival fixture with an active and an archived festival")
    public void fixture() {
        when(festivals.findAll()).thenAnswer(i -> List.copyOf(festivalData));
        for (String id : List.of("new", "old")) lineupData.put(id, List.of(new FestivalLineupEntry(id, uploaded, uploaded.name())));
        when(lineups.findByFestival(anyString())).thenAnswer(i -> lineupData.getOrDefault(i.getArgument(0), List.of()));
        doAnswer(i -> { lineupData.put(i.getArgument(0), List.copyOf(i.getArgument(1))); return null; }).when(lineups).saveAllForFestival(anyString(), anyList());
        when(bands.findAll()).thenAnswer(i -> List.copyOf(catalog));
        when(bands.findByName(anyString())).thenAnswer(i -> catalog.stream().filter(b -> b.name().equals(i.getArgument(0))).findFirst());
        doAnswer(i -> { Band b=i.getArgument(0); catalog.removeIf(old -> old.name().equals(b.name())); catalog.add(b); return null; }).when(bands).save(any());
        doAnswer(i -> { catalog.clear(); catalog.addAll(i.getArgument(0)); return null; }).when(bands).replaceAll(anyList());
        afterData.put("member|old", afterRating("member", "old", 4));
        afterData.put("friend|new", afterRating("friend", "new", 5));
        when(after.findByUserFestivalAndBand(anyString(), anyString(), any())).thenAnswer(i -> Optional.ofNullable(afterData.get(i.getArgument(0)+"|"+i.getArgument(1))));
        doAnswer(i -> { FestivalAfterRating r=i.getArgument(0); afterData.put(r.userName()+"|"+r.festivalId(), r); return null; }).when(after).save(any());
        planningData.put("member|old", Rating.of(2));
        when(planning.findByUserFestivalAndBand(anyString(), anyString(), any())).thenAnswer(i -> Optional.ofNullable(planningData.get(i.getArgument(0)+"|"+i.getArgument(1))));
        when(planning.findByFestival(anyString())).thenAnswer(i -> planningData.entrySet().stream().filter(e -> e.getKey().endsWith("|"+i.getArgument(0))).map(e -> new SavedFestivalPlanningRating("group", e.getKey().split("\\|")[0], i.getArgument(0), uploaded, e.getValue())).toList());
        doAnswer(i -> { planningData.put(i.getArgument(1)+"|"+i.getArgument(2), i.getArgument(4)); return null; }).when(planning).save(anyString(), anyString(), anyString(), any(), any());
        PersonalBandRating current = new PersonalBandRating("member", uploaded, Rating.of(4), "old", "Old festival", "event", Instant.parse("2026-08-02T12:00:00Z"));
        when(established.findByUser("member")).thenReturn(List.of(current));
        csv = new ReviewFestivalCsvUseCase(bands, stages, performances, distances, food, festivals, lineups, Runnable::run);
        assertEquals(2, festivalData.size());
    }

    private RecordFestivalAfterRatingUseCase afterUseCase() { return new RecordFestivalAfterRatingUseCase(festivals, lineups, after, clock); }
    private FestivalAfterRating afterRating(String user, String festival, int value) { return new FestivalAfterRating(UUID.randomUUID().toString(), user, festival, uploaded, Rating.of(value), clock.instant()); }

    @When("the member opens the delivered band list without scheduled performances")
    public void listBands() { visibleBands=new ListBandsUseCase(bands,performances,new ActiveFestivalRatingRepository(festivals,planning,"group"),"member").listBands(); }
    @Then("the uploaded band is visible with unrated 0 and not-scheduled context")
    public void unscheduled() { var row=visibleBands.stream().filter(b->b.bandName().equals(uploaded.name())).findFirst().orElseThrow(); assertEquals(0,row.rating()); assertTrue(row.defaultRating()); assertEquals("Not scheduled yet",row.stageName()); assertEquals("TBA",row.startTime()); }
    @When("the member opens the uploaded band's detail without fallback links")
    public void detail() { detail=new ShowBandDetailUseCase(bands,new ActiveFestivalRatingRepository(festivals,planning,"group")).showBand("member",uploaded.name(),MusicLinks.none()).orElseThrow(); }
    @Then("both music links are absent and the original biography is readable")
    public void noInventedLinks() { assertEquals(Optional.empty(),detail.youtubeUrl()); assertEquals(Optional.empty(),detail.spotifyUrl()); assertEquals(uploaded.biography(),detail.biography()); }
    @When("the member saves planning rating 5 and reopens list and detail")
    public void reopen() { planningEdit(); listBands(); detail(); }
    @Then("both views show explicit planning rating 5")
    public void sameRating() { assertEquals(5,detail.rating()); assertFalse(detail.defaultRating()); var row=visibleBands.stream().filter(b->b.bandName().equals(uploaded.name())).findFirst().orElseThrow(); assertEquals(5,row.rating()); assertFalse(row.defaultRating()); }

    @When("the member records an after-rating of {int} for the active festival")
    public void recordAfter(int value) { ratingResult=afterUseCase().rateBand("member", "new", uploaded, value); }
    @Then("the active after-rating is 3 while the old festival stays 4 and the friend stays 5")
    public void isolated() {
        assertTrue(ratingResult.success()); assertEquals(3, afterData.get("member|new").rating().value());
        assertEquals(4, afterData.get("member|old").rating().value()); assertEquals(5, afterData.get("friend|new").rating().value());
        assertEquals(3, afterData.size());
    }
    @When("the member records an after-rating of 3 and then resets it")
    public void reset() { recordAfter(3); firstOperation=afterData.get("member|new").operationId(); recordAfter(0); }
    @Then("the reset has value 0 with a new operation and the controlled timestamp")
    public void resetStored() { assertTrue(ratingResult.success()); var r=afterData.get("member|new"); assertEquals(0,r.rating().value()); assertNotEquals(firstOperation,r.operationId()); assertEquals(clock.instant(),r.recordedAt()); }
    @When("the member attempts a normal after-rating edit in the archived festival")
    public void archivedEdit() { ratingResult=afterUseCase().rateBand("member","old",uploaded,3); }
    @When("the member rates a band outside the active lineup")
    public void outside() { ratingResult=afterUseCase().rateBand("member","new",new Band("Outside"),3); }
    @Then("the rating is rejected and all stored after-ratings are unchanged")
    public void unchangedAfter() { assertFalse(ratingResult.success()); assertEquals(2,afterData.size()); assertEquals(4,afterData.get("member|old").rating().value()); assertEquals(5,afterData.get("friend|new").rating().value()); verify(after,never()).save(any()); }
    @When("the member saves planning rating 5 in the active festival")
    public void planningEdit() { recordAfter(3); ratingResult=new RateBandUseCase(new ActiveFestivalRatingRepository(festivals,planning,"group")).rateBand("member",uploaded,5); }
    @Then("planning is 5 only in that festival while established is 4 and after is 3")
    public void independent() { assertTrue(ratingResult.success()); assertEquals(Rating.of(5),planningData.get("member|new")); assertEquals(Rating.of(2),planningData.get("member|old")); assertEquals(4,established.findByUser("member").get(0).rating().value()); assertEquals(3,afterData.get("member|new").rating().value()); }

    @When("the archive gateway fails before acknowledgement")
    public void archiveFails() { failure=assertThrows(IllegalStateException.class,()->new ArchiveActiveFestivalUseCase(festivals,f->{gatewayCalls++; throw new IllegalStateException("Transaction failed");}).archiveActiveFestival()); }
    @Then("the failure is surfaced and the festival remains active")
    public void activeAfterFailure() { assertEquals("Transaction failed",failure.getMessage()); assertTrue(festivalData.get(0).isActive()); assertEquals(1,gatewayCalls); verify(festivals,never()).save(any()); }
    @When("the owner archives after all festivals are already archived")
    public void noActive() { festivalData.replaceAll(Festival::archive); failure=assertThrows(DomainValidationException.class,()->new ArchiveActiveFestivalUseCase(festivals,f->gatewayCalls++).archiveActiveFestival()); }
    @Then("the request is rejected before the archive gateway")
    public void noArchiveCall() { assertNotNull(failure); assertEquals(0,gatewayCalls); }

    private AddFestivalUseCase creationGateway(boolean conflict) { return new AddFestivalUseCase((g,u,f,b)->{ gatewayCalls++; createdFestival=f; createdBands=b; return conflict ? AddFestivalResult.failure("Archive the active festival before adding the next one.") : AddFestivalResult.added(1,1,1); }); }
    @When("the member submits a blank new festival name")
    public void blankName() { creation=creationGateway(false).addFestival("group","member","next","  ",List.of(uploaded)); }
    @Then("creation is rejected without calling the gateway")
    public void invalidCreation() { assertFalse(creation.success()); assertEquals(0,gatewayCalls); }
    @When("creation receives duplicated exact names and a case-different name")
    public void exactNames() { creation=creationGateway(false).addFestival("group","member","next"," Next festival ",List.of(uploaded,uploaded,canonical)); }
    @Then("one gateway request contains two exact distinct names and the trimmed festival name")
    public void distinctNames() { assertTrue(creation.success()); assertEquals(1,gatewayCalls); assertEquals(List.of(uploaded,canonical),createdBands); assertEquals(Festival.active("next","Next festival"),createdFestival); assertEquals(1,creation.prefilledRatings()); }
    @When("creation persistence reports an existing active festival")
    public void conflict() { creation=creationGateway(true).addFestival("group","member","next","Next",List.of(uploaded)); }
    @Then("the returned creation result retains the conflict")
    public void conflictShown() { assertFalse(creation.success()); assertEquals("Archive the active festival before adding the next one.",creation.message()); assertEquals(1,gatewayCalls); }
    @When("the member opens archived festival history")
    public void history() { archive=new ViewArchivedFestivalHistoryUseCase(festivals,lineups,planning,history).show("member","old"); }
    @Then("the archive is read-only and shows the retained planning rating and festival name")
    public void readOnlyHistory() { assertTrue(archive.readOnly()); assertEquals("Old festival",archive.festivalName()); assertEquals(List.of(new ViewArchivedFestivalHistoryUseCase.ArchivedPlanningRatingItem(uploaded.name(),"member",2)),archive.planningRatings()); assertEquals(List.of(uploaded.name()),archive.bandNames()); verify(festivals,never()).save(any()); }

    @When("the member confirms no matching band")
    public void noMatch() { linkResult=new LinkImportedBandUseCase(festivals,lineups,bands,confirmedLinks).link(uploaded.name(),uploaded.name(),""); }
    @Then("the uploaded lineup identity and metadata stay unchanged")
    public void linkUnchanged() { assertTrue(linkResult.success()); assertEquals(uploaded,lineupData.get("new").get(0).band()); assertEquals(2,catalog.size()); }
    @When("the member explicitly links the uploaded band to the catalog candidate")
    public void link() { linkResult=new LinkImportedBandUseCase(festivals,lineups,bands,confirmedLinks).link(uploaded.name(),uploaded.name(),canonical.name()); }
    @Then("the confirmed link names the existing catalog band and leaves the uploaded lineup unchanged")
    public void linked() { assertTrue(linkResult.success()); assertEquals(canonical.name(),confirmedLinks.findByFestival("new").get(0).targetBandName()); assertEquals(uploaded,lineupData.get("new").get(0).band()); assertEquals(uploaded.name(),lineupData.get("new").get(0).uploadedDisplayName()); assertEquals(uploaded,lineupData.get("old").get(0).band()); }
    @When("the member enriches missing metadata from the local catalog")
    public void enrich() { assertEquals(1,new EnrichBandMetadataFromCatalogUseCase(bands).enrichMissingMetadata().updatedBands()); }
    @Then("the original biography remains and missing music links are filled")
    public void enriched() { Band result=bands.findByName(uploaded.name()).orElseThrow(); assertEquals(uploaded.biography(),result.biography()); assertEquals(canonical.youtubeUrl(),result.youtubeUrl()); assertEquals(canonical.spotifyUrl(),result.spotifyUrl()); }

    private FestivalCsvFiles csvFiles(String body) { return new FestivalCsvFiles(body,"","","",""); }
    @When("the member reviews a CSV with an invalid band row")
    public void invalidCsv() { review=csv.review(csvFiles("band_id,name\nbad,\n")); }
    @Then("no removal is proposed and no master data has been written")
    public void invalidUnchanged() { assertTrue(review.changes().stream().anyMatch(c->!c.valid())); assertFalse(review.changes().stream().anyMatch(c->c.operation().equals("REMOVE"))); verify(bands,never()).replaceAll(anyList()); verify(lineups,never()).saveAllForFestival(anyString(),anyList()); }
    @When("master data changes after a valid CSV review")
    public void staleCsv() { review=csv.review(csvFiles("band_id,name\nn,New act\n")); when(stages.findAll()).thenReturn(List.of(new Stage("Changed stage"))); importResult=csv.apply(review,Set.of(review.changes().get(0).key())); }
    @Then("applying the earlier review is rejected without replacing bands")
    public void staleRejected() { assertFalse(importResult.success()); verify(bands,never()).replaceAll(anyList()); assertEquals(List.of(uploaded,canonical),catalog); }
    @When("the member accepts only the new-band proposal")
    public void selectNew() { review=csv.review(csvFiles("band_id,name\nn,New act\n")); String key=review.changes().stream().filter(c->c.identity().equals("New act")).findFirst().orElseThrow().key(); importResult=csv.apply(review,Set.of(key)); }
    @Then("both uploaded and catalog bands remain with their existing metadata")
    public void selective() { assertTrue(importResult.success()); assertTrue(catalog.containsAll(List.of(uploaded,canonical,new Band("New act")))); assertEquals(2,lineupData.get("new").size()); assertEquals(uploaded,lineupData.get("new").stream().filter(e->e.band().equals(uploaded)).findFirst().orElseThrow().band()); }

    @When("the member exports established 4 planning 5 and after 3")
    public void export() { planningEdit(); exported=new ExportRatingLifecycleCsvUseCase(bands,festivals,lineups,planning,after,established,history,mock(RatingCorrectionRepository.class)).export("member"); }
    @Then("the CSV has separate typed rows with exact values and member scope")
    public void exportValues() { var rows=FestivalCsvReader.reviewRows("lifecycle.csv",exported); for(var expected:Map.of("ESTABLISHED_BAND","4","FESTIVAL_PLANNING","5","FESTIVAL_AFTER","3").entrySet()) assertTrue(rows.stream().anyMatch(r->r.value("record_type").equals(expected.getKey())&&r.value("rating").equals(expected.getValue())&&r.value("band_name").equals(uploaded.name())&&r.value("user_id").equals("member")),expected.toString()); assertTrue(rows.stream().noneMatch(r->r.value("user_id").equals("friend"))); }
    private ArchivedRatingCorrectionUseCase correction() { return new ArchivedRatingCorrectionUseCase(festivals,lineups,corrections); }
    @When("the member submits an archived correction reviewed for someone else")
    public void otherCorrection() { var reviewed=new ArchivedRatingReview("friend","old",uploaded,ArchivedRatingKind.AFTER,3,7,Optional.empty()); failure=assertThrows(DomainValidationException.class,()->correction().correct("member",UUID.randomUUID().toString(),reviewed,2)); }
    @When("the member requests archived correction review for the active festival")
    public void activeCorrection() { failure=assertThrows(DomainValidationException.class,()->correction().review("member","new",uploaded,ArchivedRatingKind.AFTER)); }
    @Then("the correction is rejected before the correction gateway")
    public void correctionRejected() { assertNotNull(failure); verifyNoInteractions(corrections); }
}
