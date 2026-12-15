package be.wacken.planner.application;

import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

final class BandRatingContextTest {
    private final Band band=new Band("Known",Optional.of("Canonical biography"),Optional.empty(),Optional.of("https://youtube.test/known"),Optional.empty());
    private final BandRepository bands=mock(BandRepository.class);
    private final FestivalRepository festivals=mock(FestivalRepository.class);
    private final FestivalLineupRepository lineups=mock(FestivalLineupRepository.class);
    private final FestivalPlanningRatingRepository planning=mock(FestivalPlanningRatingRepository.class);
    private final FestivalAfterRatingRepository after=mock(FestivalAfterRatingRepository.class);
    private final PersonalBandRatingRepository current=mock(PersonalBandRatingRepository.class);
    @BeforeEach void data() {
        when(bands.findByName("Known")).thenReturn(Optional.of(band));
        when(festivals.findAll()).thenReturn(List.of(Festival.active("new","Renamed Current"),Festival.archived("old","Archive")));
        when(lineups.findByFestival("new")).thenReturn(List.of(new FestivalLineupEntry("new",new Band("Known"),"Upload")));
        when(planning.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.of(Rating.of(5)));
        when(after.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.of(new FestivalAfterRating("11111111-1111-4111-8111-111111111111","member","new",band,Rating.of(3),Instant.parse("2026-10-01T12:00:00Z"))));
        when(current.findByUserAndBand("member",band)).thenReturn(Optional.of(new PersonalBandRating("member",band,Rating.of(4),"old","Archive snapshot","source",Instant.parse("2026-08-01T12:00:00Z"))));
    }
    @Test void preservesIndependentThreeFiveFourAcrossTheCombinedReadBoundary() {
        when(current.findByUserAndBand("member",band)).thenReturn(Optional.of(
                new PersonalBandRating("member",band,Rating.of(3),"old","Archive","source",
                        Instant.parse("2026-08-01T12:00:00Z"))));
        when(after.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.of(
                new FestivalAfterRating("11111111-1111-4111-8111-111111111111","member","new",band,
                        Rating.of(4),Instant.parse("2026-10-01T12:00:00Z"))));
        var result=useCase().show("member","new","Known").orElseThrow();
        assertEquals(3,result.current().orElseThrow().rating().value());
        assertEquals(5,result.planning().orElseThrow().value());
        assertEquals(4,result.after().orElseThrow().rating().value());
        assertEquals("old",result.current().orElseThrow().sourceFestivalId());
        assertEquals("new",result.after().orElseThrow().festivalId());
    }
    @Test void directOpinionIsNotLabeledAsADeletedOrInventedFestival() {
        when(current.findByUserAndBand("member",band)).thenReturn(Optional.of(PersonalBandRating.direct(
                "member",band,Rating.of(3),"99999999-9999-4999-8999-999999999999",
                Instant.parse("2026-12-05T20:00:00Z"),Instant.parse("2026-12-05T20:01:00Z"),7)));
        var result=useCase().show("member","new","Known").orElseThrow();
        assertFalse(result.sourceDeleted());
        assertTrue(String.join("\n",result.lines()).contains("Direct opinion"));
        assertFalse(String.join("\n",result.lines()).contains("deleted festival"));
        assertEquals(5,result.planning().orElseThrow().value());
    }
    private ViewBandRatingContextUseCase useCase(){return new ViewBandRatingContextUseCase(bands,festivals,lineups,planning,after,current);}
    @Test void separatesEstablishedPlanningAndAfterWithOwnerFestivalSourceAndDates() {
        var context=useCase().show("member","new","Known").orElseThrow();
        assertEquals(4,context.current().orElseThrow().rating().value());
        assertEquals(5,context.planning().orElseThrow().value());assertEquals(3,context.after().orElseThrow().rating().value());
        assertEquals(band,context.band());assertTrue(String.join("\n",context.lines()).contains("Renamed Current"));
        assertTrue(String.join("\n",context.lines()).contains("Archive snapshot"));
    }
    @Test void missingSelectedAfterNeverBorrowsAnotherFestivalOrAnotherMember() {
        when(after.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.empty());
        var context=useCase().show("member","new","Known").orElseThrow();
        assertTrue(context.after().isEmpty());assertEquals(4,context.current().orElseThrow().rating().value());
        verify(after,never()).findByUser(anyString());verify(after,never()).findByFestival(anyString());
        assertTrue(useCase().show("other","new","Known").orElseThrow().current().isEmpty());
    }
    @Test void retainedSourceSurvivesDeletionAndRemovedLineupDoesNotExposeStaleFestivalValues() {
        when(festivals.findAll()).thenReturn(List.of(Festival.active("new","Current")));
        assertTrue(String.join("\n",useCase().show("member","new","Known").orElseThrow().lines()).contains("deleted"));
        when(lineups.findByFestival("new")).thenReturn(List.of());
        var context=useCase().show("member","new","Known").orElseThrow();
        assertTrue(context.planning().isEmpty());assertTrue(context.after().isEmpty());assertTrue(context.current().isPresent());
    }
    @Test void archivedHistoryKeepsCaseDistinctCanonicalIdentities() {
        var history=mock(PersonalBandRatingHistoryRepository.class);
        when(lineups.findByFestival("old")).thenReturn(List.of(
                new FestivalLineupEntry("old",new Band("Known"),"Known"),
                new FestivalLineupEntry("old",new Band("known"),"known")));
        var result=new ViewArchivedFestivalHistoryUseCase(festivals,lineups,planning,history).show("member","old");
        assertEquals(2,result.bandNames().size());
    }
    @Test void scheduleUsesOnlyBoundFestivalPlanningRegardlessOfMetadataAndOtherRatings() {
        var performances=mock(PerformanceRepository.class);
        var time=java.time.LocalDateTime.parse("2026-08-01T18:00:00");
        when(performances.findAll()).thenReturn(List.of(new Performance(band,new Stage("Main"),time,time.plusHours(1),"new")));
        when(planning.findByFestival("new")).thenReturn(List.of(new SavedFestivalPlanningRating("group","member","new",new Band("Known"),Rating.of(5))));
        when(current.findByUserAndBand("member",band)).thenReturn(Optional.of(new PersonalBandRating("member",band,Rating.of(3),"old","Archive","source",Instant.parse("2026-08-01T12:00:00Z"))));
        when(after.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.of(new FestivalAfterRating("11111111-1111-4111-8111-111111111111","member","new",band,Rating.of(2),Instant.parse("2026-10-01T12:00:00Z"))));
        var context=useCase().show("member","new","Known").orElseThrow();
        assertEquals(3,context.current().orElseThrow().rating().value());
        assertEquals(5,context.planning().orElseThrow().value());
        assertEquals(2,context.after().orElseThrow().rating().value());
        clearInvocations(after,current);
        var view=new FestivalPlanningRatingView(festivals,lineups,planning,"group","new");
        var generator=new GenerateSharedScheduleUseCase(performances,view);
        var schedule=generator.generate();
        assertEquals(SharedScheduleStatus.GENERATED,schedule.status());
        var slot=schedule.days().get(0).slots().get(0);
        var choices=be.wacken.planner.application.assembly.ContextServices.manualChoices("new",Map.of());
        var generated=choices.view("new",slot).generated();
        choices.select("new",slot,generated);
        assertEquals(5,choices.view("new",slot).visible().rating());
        when(current.findByUserAndBand("member",band)).thenReturn(Optional.empty());
        when(after.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.empty());
        assertEquals(schedule,generator.generate());
        assertEquals(5,choices.view("new",slot).visible().rating());
        verifyNoInteractions(after,current);
    }
    @Test void canonicalMetadataCannotHidePlanningGroupVotesOrPerformanceContext() {
        RatingRepository ratings=mock(RatingRepository.class);
        when(ratings.findAll()).thenReturn(List.of(new SavedRating("member",new Band("Known"),Rating.of(5))));
        var detail=new ShowBandDetailUseCase(bands,ratings).showBand("member","Known",new MusicLinks(Optional.empty(),Optional.empty())).orElseThrow();
        assertEquals(1,detail.personRatings().size());
    }
    @Test void visibleQuestionsExplainThreeFiveFourWithoutChangingTheirValues(){
        when(current.findByUserAndBand("member",band)).thenReturn(Optional.of(new PersonalBandRating("member",band,Rating.of(3),"old","Archive","source",Instant.parse("2026-08-01T12:00:00Z"))));
        when(after.findByUserFestivalAndBand("member","new",band)).thenReturn(Optional.of(new FestivalAfterRating("11111111-1111-4111-8111-111111111111","member","new",band,Rating.of(4),Instant.parse("2026-10-01T12:00:00Z"))));
        var context=useCase().show("member","new","Known").orElseThrow();
        assertTrue(context.lines().stream().anyMatch(line->line.contains("rating: 3")&&line.contains("overall")));
        assertTrue(context.lines().stream().anyMatch(line->line.contains("rating: 5")&&line.contains("desire to attend")));
        assertTrue(context.lines().stream().anyMatch(line->line.contains("rating: 4")&&line.contains("performance quality")));
        assertEquals(3,context.current().orElseThrow().rating().value());assertEquals(5,context.planning().orElseThrow().value());assertEquals(4,context.after().orElseThrow().rating().value());
    }

}
