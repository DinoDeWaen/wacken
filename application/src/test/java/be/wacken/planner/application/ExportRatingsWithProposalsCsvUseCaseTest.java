package be.wacken.planner.application;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

final class ExportRatingsWithProposalsCsvUseCaseTest {
    private final BandRepository bands=mock(BandRepository.class);private final FestivalRepository festivals=mock(FestivalRepository.class);private final FestivalLineupRepository lineups=mock(FestivalLineupRepository.class);private final FestivalPlanningRatingRepository planning=mock(FestivalPlanningRatingRepository.class);private final FestivalAfterRatingRepository after=mock(FestivalAfterRatingRepository.class);private final PersonalBandRatingRepository current=mock(PersonalBandRatingRepository.class);private final PersonalBandRatingHistoryRepository history=mock(PersonalBandRatingHistoryRepository.class);private final RatingCorrectionRepository corrections=mock(RatingCorrectionRepository.class);
    private final Band band=new Band("Known, \"band\"\nsecond line");private final CanonicalBand canonical=new CanonicalBand("real-canonical",band);private final Instant date=Instant.parse("2026-08-01T12:00:00Z");private final String event="aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",operation="bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb";
    private ExportRatingLifecycleCsvUseCase legacy(){return new ExportRatingLifecycleCsvUseCase(bands,festivals,lineups,planning,after,current,history,corrections);}
    private PersonalBandRating accepted(){return new PersonalBandRating("me",band,Rating.of(3),OpinionSource.legacy("old","Original festival",event),date,7);}
    private OpinionProposal proposal(){return new OpinionProposal("cccccccc-cccc-4ccc-8ccc-cccccccccccc","me",canonical,Rating.of(3),Rating.of(4),7,8,9,"old","Original festival",event,true);}
    private PendingOpinionOperation pending(String member){return new PendingOpinionOperation(1,operation,member,canonical.id(),band.name(),Rating.of(2),date,OptionalLong.of(7),Optional.empty(),false,PendingOpinionOperation.Status.PENDING,OptionalLong.empty());}
    private OpinionExportSource.Snapshot snapshot(List<OpinionExportSource.Accepted> accepted,List<PendingOpinionOperation> operations,List<OpinionExportSource.Proposal> proposals){return new OpinionExportSource.Snapshot(List.of(canonical),accepted,operations,proposals);}
    private OpinionExportSource.Proposal proposalFact(OpinionExportSource.ProposalStatus status){return new OpinionExportSource.Proposal(proposal(),status,status==OpinionExportSource.ProposalStatus.PENDING?"CACHED":"CONFIRMED",Optional.of(operation),status==OpinionExportSource.ProposalStatus.ACCEPTED?OptionalLong.of(8):OptionalLong.empty());}
    private String export(OpinionExportSource.Snapshot facts){return new ExportRatingsWithProposalsCsvUseCase(legacy(),user->facts).export("me");}
    @BeforeEach void fixture(){when(bands.findAll()).thenReturn(List.of(band));when(festivals.findAll()).thenReturn(List.of(Festival.archived("old","Renamed festival")));when(lineups.findByFestival("old")).thenReturn(List.of(new FestivalLineupEntry("old",band,band.name())));when(planning.findByUserFestivalAndBand("me","old",band)).thenReturn(Optional.of(Rating.of(5)));when(after.findByUserFestivalAndBand("me","old",band)).thenReturn(Optional.of(new FestivalAfterRating(event,"me","old",band,Rating.of(4),date)));when(current.findByUser("me")).thenReturn(List.of(accepted()));}
    @Test void threeRolesAndPendingProposalStaySeparateWithExactVersionedHeader(){
        String csv=export(snapshot(List.of(new OpinionExportSource.Accepted(accepted(),Optional.of(canonical.id()))),List.of(pending("me")),List.of(proposalFact(OpinionExportSource.ProposalStatus.PENDING))));
        assertEquals("schema_version,record_type,user_id,band_name,festival_id,festival_name,festival_status,festival_name_snapshot,rating,source_festival_id,source_festival_name,source_event_id,recorded_at,established_at,corrected_at,original_recorded_at,previous_rating,new_rating,operation_id,requires_review,youtube_url,spotify_url,canonical_band_id,source_kind,opinion_revision,assessment_revision,proposal_id,proposed_rating,proposal_status,sync_status",csv.substring(0,csv.indexOf('\n')));
        var rows=FestivalCsvReader.reviewRows("ratings-v3.csv",csv);assertEquals(5,rows.size());assertTrue(rows.stream().allMatch(r->r.value("schema_version").equals("3")&&r.value("band_name").equals(band.name())));
        assertEquals("3",row(rows,"OVERALL_BAND").value("rating"));assertEquals("5",row(rows,"FESTIVAL_INTENT").value("rating"));assertEquals("4",row(rows,"PERFORMANCE_ASSESSMENT").value("rating"));
        var proposed=row(rows,"PROPOSED_OPINION");assertEquals("",proposed.value("rating"));assertEquals("4",proposed.value("proposed_rating"));assertEquals("PENDING",proposed.value("proposal_status"));assertEquals("8",proposed.value("assessment_revision"));assertEquals("Original festival",proposed.value("source_festival_name"));assertEquals(date.toString(),proposed.value("recorded_at"));
        var direct=row(rows,"OPINION_EVENT");assertEquals("2",direct.value("rating"));assertEquals("PENDING",direct.value("sync_status"));assertEquals("DIRECT",direct.value("source_kind"));assertEquals("",direct.value("festival_id"));assertEquals("",direct.value("source_event_id"));assertEquals("",direct.value("opinion_revision"));assertEquals(operation,direct.value("operation_id"));
        assertEquals(csv,export(snapshot(List.of(new OpinionExportSource.Accepted(accepted(),Optional.of(canonical.id()))),List.of(pending("me")),List.of(proposalFact(OpinionExportSource.ProposalStatus.PENDING)))));
    }
    @Test void directAcceptedOpinionHasNoFabricatedFestivalAndKnownDirectEventIsNotDuplicated(){
        var direct=PersonalBandRating.direct("me",band,Rating.of(5),operation,date,date,8);
        var confirmed=new PendingOpinionOperation(1,operation,"me",canonical.id(),band.name(),Rating.of(5),date,OptionalLong.of(7),Optional.empty(),true,PendingOpinionOperation.Status.RESOLVED,OptionalLong.of(8));
        var rows=FestivalCsvReader.reviewRows("direct.csv",export(snapshot(List.of(new OpinionExportSource.Accepted(direct,Optional.of(canonical.id()))),List.of(confirmed),List.of())));
        var overall=row(rows,"OVERALL_BAND");assertEquals("5",overall.value("rating"));assertEquals("DIRECT",overall.value("source_kind"));assertEquals("8",overall.value("opinion_revision"));assertEquals("",overall.value("source_festival_id"));assertEquals("",overall.value("source_event_id"));assertEquals(operation,overall.value("operation_id"));assertEquals(1,rows.stream().filter(r->r.value("record_type").equals("OPINION_EVENT")).count());
    }
    @Test void declinedAndConfirmedProposalsNeverReplaceCachedAcceptedOpinionOrOriginalDates(){
        when(history.findByUser("me")).thenReturn(List.of(new PersonalBandRatingEvent(event,"me",band,Optional.of("old"),Rating.of(4),date)));
        when(corrections.findByUser("me")).thenReturn(List.of(new RatingCorrection(operation,"me","old","Original festival",band,ArchivedRatingKind.AFTER,2,4,7,Optional.of(date),date.plusSeconds(60))));
        for(var status:List.of(OpinionExportSource.ProposalStatus.KEPT,OpinionExportSource.ProposalStatus.ACCEPTED,OpinionExportSource.ProposalStatus.CONFLICT)){
            var rows=FestivalCsvReader.reviewRows("decisions.csv",export(snapshot(List.of(new OpinionExportSource.Accepted(accepted(),Optional.empty())),List.of(),List.of(proposalFact(status)))));
            assertEquals("3",row(rows,"OVERALL_BAND").value("rating"));assertEquals(status.name(),row(rows,"PROPOSED_OPINION").value("proposal_status"));assertEquals(date.toString(),row(rows,"HISTORY_AFTER").value("recorded_at"));assertEquals(date.toString(),row(rows,"CORRECTION_AFTER").value("original_recorded_at"));assertEquals(date.plusSeconds(60).toString(),row(rows,"CORRECTION_AFTER").value("corrected_at"));assertEquals("",row(rows,"OVERALL_BAND").value("canonical_band_id"));
        }
    }
    @Test void filtersEveryPrivateOpinionEventAndProposalAndKeepsMissingValuesUnknown(){
        var foreign=new PersonalBandRating("other",new Band("PRIVATE"),Rating.of(1),OpinionSource.legacy("private","PRIVATE",event),date,7);
        var privateProposal=new OpinionProposal(proposal().proposalId(),"other",new CanonicalBand("private",new Band("PRIVATE")),Rating.of(3),Rating.of(4),7,8,9,"private","PRIVATE",event,true);
        when(after.findByUserFestivalAndBand("me","old",band)).thenReturn(Optional.empty());
        var csv=export(snapshot(List.of(new OpinionExportSource.Accepted(foreign,Optional.of("private"))),List.of(pending("other")),List.of(new OpinionExportSource.Proposal(privateProposal,OpinionExportSource.ProposalStatus.PENDING,"CACHED",Optional.empty(),OptionalLong.empty()))));
        assertFalse(csv.contains("PRIVATE"));assertFalse(csv.contains(",other,"));var rows=FestivalCsvReader.reviewRows("missing.csv",csv);assertTrue(rows.stream().noneMatch(r->r.value("record_type").equals("OVERALL_BAND")));assertEquals("",row(rows,"PERFORMANCE_ASSESSMENT").value("rating"));assertFalse(csv.contains("1970-01-01"));
        assertThrows(DomainValidationException.class,()->new ExportRatingsWithProposalsCsvUseCase(legacy(),user->snapshot(List.of(),List.of(),List.of())).export(""));
    }
    @Test void identicalDisplayNamesCannotConflateDifferentCanonicalProposalAndOpinionIdentities(){
        var other=new CanonicalBand("another-real-id",band);
        var p=new OpinionProposal(proposal().proposalId(),"me",other,Rating.of(3),Rating.of(4),7,8,9,"old","Original festival",event,true);
        var facts=new OpinionExportSource.Snapshot(List.of(canonical,other),List.of(new OpinionExportSource.Accepted(accepted(),Optional.of(canonical.id()))),List.of(),List.of(new OpinionExportSource.Proposal(p,OpinionExportSource.ProposalStatus.ACCEPTED,"CONFIRMED",Optional.of(operation),OptionalLong.of(8))));
        var rows=FestivalCsvReader.reviewRows("identities.csv",export(facts));assertEquals("CACHED",row(rows,"OVERALL_BAND").value("sync_status"));assertEquals(canonical.id(),row(rows,"OVERALL_BAND").value("canonical_band_id"));assertEquals(other.id(),row(rows,"PROPOSED_OPINION").value("canonical_band_id"));assertEquals("",row(rows,"FESTIVAL_INTENT").value("canonical_band_id"));
    }
    @Test void aUniqueReusedDisplayNameCannotIdentifyHistoricalOrFestivalFacts(){
        when(history.findByUser("me")).thenReturn(List.of(new PersonalBandRatingEvent(event,"me",band,Optional.of("old"),Rating.of(4),date)));
        when(corrections.findByUser("me")).thenReturn(List.of(new RatingCorrection(operation,"me","old","Original festival",band,ArchivedRatingKind.AFTER,2,4,7,Optional.of(date),date.plusSeconds(60))));
        var reusedName=new CanonicalBand("new-unrelated-id",band);
        var facts=new OpinionExportSource.Snapshot(List.of(reusedName),List.of(),List.of(),List.of());
        var rows=FestivalCsvReader.reviewRows("reused-name.csv",export(facts));
        assertTrue(rows.stream().anyMatch(r->r.value("record_type").equals("CORRECTION_AFTER")));
        for(var row:rows)assertEquals("",row.value("canonical_band_id"),"A current name is not original identity evidence for "+row.value("record_type"));
    }
    private FestivalCsvReader.Row row(List<FestivalCsvReader.Row> rows,String kind){return rows.stream().filter(r->r.value("record_type").equals(kind)).findFirst().orElseThrow();}
}
