package be.wacken.planner.application;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import io.cucumber.java.en.*;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Executable cached reporting examples through public use cases, with controlled read ports. */
public final class RatingExportSteps {
    private final Band band=new Band("Slipknot");
    private final BandRepository bands=mock(BandRepository.class);private final FestivalRepository festivals=mock(FestivalRepository.class);private final FestivalLineupRepository lineups=mock(FestivalLineupRepository.class);private final FestivalPlanningRatingRepository planning=mock(FestivalPlanningRatingRepository.class);private final FestivalAfterRatingRepository after=mock(FestivalAfterRatingRepository.class);private final PersonalBandRatingRepository current=mock(PersonalBandRatingRepository.class);private final PersonalBandRatingHistoryRepository history=mock(PersonalBandRatingHistoryRepository.class);private final RatingCorrectionRepository audit=mock(RatingCorrectionRepository.class);
    private final Instant original=Instant.parse("2026-08-01T12:00:00Z"),corrected=Instant.parse("2026-09-01T12:00:00Z");
    private final String event="aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",operation="bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb";
    private PersonalBandRating own;private FestivalAfterRating performance;private String csv,beforeLegacy;private List<FestivalCsvReader.Row> rows;
    private ExportRatingLifecycleCsvUseCase legacy(){return new ExportRatingLifecycleCsvUseCase(bands,festivals,lineups,planning,after,current,history,audit);}
    @Given("an own cached export with overall {int} festival intent {int} and performance {int}")
    public void cached(int overall,int intent,int quality){
        own=new PersonalBandRating("member",band,Rating.of(overall),OpinionSource.legacy("old","Original festival",event),original,7);
        performance=new FestivalAfterRating(event,"member","old",band,Rating.of(quality),original);
        when(bands.findAll()).thenReturn(List.of(band));when(festivals.findAll()).thenReturn(List.of(Festival.archived("old","Renamed festival")));when(lineups.findByFestival("old")).thenReturn(List.of(new FestivalLineupEntry("old",band,band.name())));
        when(planning.findByUserFestivalAndBand("member","old",band)).thenReturn(Optional.of(Rating.of(intent)));when(after.findByUserFestivalAndBand("member","old",band)).thenAnswer(i->Optional.ofNullable(performance));
        when(current.findByUser("member")).thenAnswer(i->own==null?List.of():List.of(own));
        when(history.findByUser("member")).thenReturn(List.of(new PersonalBandRatingEvent(event,"member",band,Optional.of("old"),Rating.of(4),original),new PersonalBandRatingEvent("private","friend",new Band("PRIVATE"),Optional.empty(),Rating.of(1),original)));
        when(audit.findByUser("member")).thenReturn(List.of(new RatingCorrection(operation,"member","old","Original festival",band,ArchivedRatingKind.AFTER,2,4,7,Optional.of(original),corrected)));
    }
    @Given("the cached overall opinion and performance assessment are missing")
    public void missing(){own=null;performance=null;}
    @When("the member exports schema 3 with a {word} proposal outcome")
    public void export(String outcome){
        beforeLegacy=legacy().export("member");var canonical=new CanonicalBand("real-band",band);List<OpinionExportSource.Proposal> proposals=List.of();
        if(!outcome.equals("none")){
            var p=new OpinionProposal("cccccccc-cccc-4ccc-8ccc-cccccccccccc","member",canonical,Rating.of(3),Rating.of(4),7,8,9,"old","Original festival",event,true);
            var status=OpinionExportSource.ProposalStatus.valueOf(outcome.toUpperCase(Locale.ROOT));
            proposals=List.of(new OpinionExportSource.Proposal(p,status,"CACHED",Optional.of(operation),status==OpinionExportSource.ProposalStatus.ACCEPTED?OptionalLong.of(8):OptionalLong.empty()));
        }
        var pending=new PendingOpinionOperation(1,"dddddddd-dddd-4ddd-8ddd-dddddddddddd","member",canonical.id(),band.name(),Rating.of(2),original,OptionalLong.of(7),Optional.empty(),false,PendingOpinionOperation.Status.PENDING,OptionalLong.empty());
        var snapshot=new OpinionExportSource.Snapshot(List.of(canonical),own==null?List.of():List.of(new OpinionExportSource.Accepted(own,Optional.of(canonical.id()))),List.of(pending),proposals);
        csv=new ExportRatingsWithProposalsCsvUseCase(legacy(),user->snapshot).export("member");rows=FestivalCsvReader.reviewRows("ratings-v3.csv",csv);
    }
    @Then("the export separates accepted 3 intent 5 quality 4 proposed 4 and pending 2")
    public void roles(){assertEquals("3",row("OVERALL_BAND").value("rating"));assertEquals("5",row("FESTIVAL_INTENT").value("rating"));assertEquals("4",row("PERFORMANCE_ASSESSMENT").value("rating"));assertEquals("4",row("PROPOSED_OPINION").value("proposed_rating"));assertEquals("2",row("OPINION_EVENT").value("rating"));assertEquals("PENDING",row("OPINION_EVENT").value("sync_status"));}
    @Then("the proposal row is {word} and contains no accepted rating")
    public void proposal(String status){assertEquals(status.toUpperCase(Locale.ROOT),row("PROPOSED_OPINION").value("proposal_status"));assertEquals("",row("PROPOSED_OPINION").value("rating"));}
    @Then("own original dates and correction audit remain and private rows are absent")
    public void dates(){assertEquals(original.toString(),row("HISTORY_AFTER").value("recorded_at"));assertEquals(original.toString(),row("CORRECTION_AFTER").value("original_recorded_at"));assertEquals(corrected.toString(),row("CORRECTION_AFTER").value("corrected_at"));assertFalse(csv.contains("PRIVATE"));assertTrue(rows.stream().allMatch(r->r.value("user_id").equals("member")));}
    @Then("lifecycle schema 2 still has its exact 22-column contract")
    public void compatibility(){String retained=legacy().export("member");assertEquals(beforeLegacy,retained);assertEquals("schema_version,record_type,user_id,band_name,festival_id,festival_name,festival_status,festival_name_snapshot,rating,source_festival_id,source_festival_name,source_event_id,recorded_at,established_at,corrected_at,original_recorded_at,previous_rating,new_rating,operation_id,requires_review,youtube_url,spotify_url",retained.substring(0,retained.indexOf('\n')));assertTrue(FestivalCsvReader.reviewRows("lifecycle-v2.csv",retained).stream().allMatch(r->r.value("schema_version").equals("2")));}
    @Then("no accepted or proposed opinion is invented and performance stays blank")
    public void absent(){assertTrue(rows.stream().noneMatch(r->Set.of("OVERALL_BAND","PROPOSED_OPINION").contains(r.value("record_type"))));assertEquals("",row("PERFORMANCE_ASSESSMENT").value("rating"));assertFalse(csv.contains("1970-01-01"));}
    private FestivalCsvReader.Row row(String kind){return rows.stream().filter(r->r.value("record_type").equals(kind)).findFirst().orElseThrow();}
}
