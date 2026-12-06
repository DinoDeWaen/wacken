package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.planning.api.*;
import be.wacken.planner.domain.*;
import io.cucumber.java.en.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Published planning policies execute unchanged; ports only retain fixture facts. */
public final class GroupPlanningSteps {
    private final List<Performance> acts=new ArrayList<>();
    private final List<SavedRating> intents=new ArrayList<>();
    private final PerformanceRepository performances=mock(PerformanceRepository.class);
    private final FestivalRepository festivals=mock(FestivalRepository.class);
    private final FestivalPlanningRatingRepository festivalIntents=mock(FestivalPlanningRatingRepository.class);
    private final RatingRepository ratings=new ActiveFestivalRatingRepository(festivals,festivalIntents,"group");
    private final StageDistanceRepository distances=mock(StageDistanceRepository.class);
    private final GroupPlanning planning;
    private SharedSchedule schedule;
    private ManualScheduleChoices choices;
    private TimelineSlot generated;
    public GroupPlanningSteps() {
        when(performances.findAll()).thenAnswer(i->List.copyOf(acts));
        when(festivals.findAll()).thenReturn(List.of(Festival.active("festival-a","Festival A")));
        when(festivalIntents.findByFestival("festival-a")).thenAnswer(i->intents.stream().map(r->new SavedFestivalPlanningRating("group",r.userName(),"festival-a",r.band(),r.rating())).toList());
        when(distances.findBetween(any(),any())).thenReturn(Optional.empty());
        planning=ContextServices.planning(performances,ratings,distances);
    }
    private Performance act(String name,String stage,String start,String end) {
        return new Performance(new Band(name),new Stage(stage),LocalDateTime.parse("2026-07-30T"+start),LocalDateTime.parse("2026-07-30T"+end));
    }
    private void preferences(String name,String values) {
        intents.removeIf(r->r.band().name().equals(name));
        String[] parts=values.split(",");
        for(int i=0;i<parts.length;i++)intents.add(new SavedRating("member"+i,new Band(name),Rating.of(Integer.parseInt(parts[i]))));
    }
    @Given("^one planning performance at (\\d\\d:\\d\\d) with member intents ([0-5,]+)$")
    public void single(String time,String values) {
        acts.add(act("Alpha","Harder",time,LocalTime.parse(time).plusHours(1).toString()));preferences("Alpha",values);
    }
    @Given("overlapping planning acts Alpha at 18:00-19:00 and Beta at 18:20-19:20")
    public void overlap() {acts.add(act("Alpha","Harder","18:00","19:00"));acts.add(act("Beta","Louder","18:20","19:20"));}
    @Given("^Alpha has intents ([0-5,]+) and Beta has intents ([0-5,]+)$")
    public void both(String a,String b){preferences("Alpha",a);preferences("Beta",b);}
    @When("the public group schedule is generated")
    public void generate(){schedule=planning.generate();}
    private List<TimelineSlot> slots(){return schedule.days().stream().flatMap(d->d.slots().stream()).toList();}
    @Then("^the planned decision is (\\w+) and selected count is (\\d+)$")
    public void decision(String decision,int count){assertEquals(count,slots().size());if(count>0)assertEquals(decision,slots().get(0).decisionStatus().name());else assertEquals(SharedScheduleStatus.NO_SELECTIONS,schedule.status());}
    @Then("^Alpha is selected with Beta alternative status (.+) and decision (\\w+)$")
    public void alternative(String status,String decision){assertEquals(1,slots().size());var slot=slots().get(0);assertEquals("Alpha",slot.bandName());assertEquals(Optional.of("Beta"),slot.lostAlternativeBandName());assertEquals(status,slot.candidates().get(1).status());assertEquals(decision,slot.decisionStatus().name());}
    @Given("^consecutive selected planning acts on Harder and (.+) with stored distance (none|\\d+)$")
    public void walking(String stage,String stored){acts.add(act("Alpha","Harder","18:00","19:00"));acts.add(act("Beta",stage,"20:00","21:00"));both("5","5");if(!stored.equals("none"))when(distances.findBetween(new Stage("Harder"),new Stage(stage))).thenReturn(Optional.of(StageDistance.between(new Stage("Harder"),new Stage(stage),Integer.parseInt(stored))));}
    @Then("their walking context is {int} minutes")
    public void minutes(int minutes){assertEquals(List.of("Alpha","Beta"),slots().stream().map(TimelineSlot::bandName).toList());assertEquals(OptionalInt.of(minutes),slots().get(0).walkingMinutesToNext());assertTrue(slots().get(1).walkingMinutesToNext().isEmpty());}
    @Then("^the selected festival day is (.+)$")
    public void day(String date){assertEquals(List.of(LocalDate.parse(date)),schedule.days().stream().map(ScheduleDay::date).toList());}
    @When("Beta is manually selected and the choice map is reopened offline")
    public void select(){generated=slots().get(0);choices=ContextServices.manualChoices("festival-a",Map.of());choices.select("festival-a",generated,generated.candidates().get(1));var saved=choices.locks("festival-a");assertEquals(Map.of("Alpha|Harder|2026-07-30T18:00|2026-07-30T19:00||Beta|Louder|2026-07-30T18:20|2026-07-30T19:20","Beta|Louder|2026-07-30T18:20|2026-07-30T19:20"),saved);choices=ContextServices.manualChoices("festival-a",saved);}
    @Then("Beta remains selected for the same festival and foreign festival access is rejected")
    public void recovered(){assertTrue(choices.view("festival-a",generated).manual());assertEquals("Beta",choices.view("festival-a",generated).visible().bandName());var before=choices.locks("festival-a");assertThrows(DomainValidationException.class,()->choices.view("festival-b",generated));assertThrows(DomainValidationException.class,()->choices.select("festival-b",generated,generated.candidates().get(0)));assertThrows(DomainValidationException.class,()->choices.clear("festival-b",generated));assertEquals(before,choices.locks("festival-a"));}
    @When("the manual planning choice is cleared")
    public void clear(){choices.clear("festival-a",generated);}
    @Then("Alpha is visible and the persisted choice map is empty")
    public void cleared(){assertFalse(choices.view("festival-a",generated).manual());assertEquals("Alpha",choices.view("festival-a",generated).visible().bandName());assertTrue(choices.locks("festival-a").isEmpty());}
    private final List<PersonalBandRating> accepted=new ArrayList<>();
    private final List<FestivalAfterRating> assessments=new ArrayList<>();
    private be.wacken.planner.application.preferences.api.BandOpinions opinions;
    @When("overall opinion and performance quality are changed independently")
    public void independent(){
        var repository=mock(PersonalBandRatingRepository.class);
        when(repository.findByUser("member0")).thenAnswer(i->List.copyOf(accepted));
        opinions=ContextServices.opinions(repository);
        var after=mock(FestivalAfterRatingRepository.class);
        doAnswer(i->{assessments.clear();assessments.add(i.getArgument(0));return null;}).when(after).save(any());
        var lineup=mock(FestivalLineupRepository.class);
        when(lineup.findByFestival("festival-a")).thenReturn(List.of(new FestivalLineupEntry("festival-a",new Band("Alpha"),"Alpha")));
        var recording=new RecordFestivalAfterRatingUseCase(festivals,lineup,after,Clock.fixed(Instant.parse("2026-07-30T20:00:00Z"),ZoneOffset.UTC));
        for(int[] values:List.of(new int[]{3,4},new int[]{1,5})){
            accepted.clear();accepted.add(new PersonalBandRating("member0",new Band("Alpha"),Rating.of(values[0]),"source","Source","event",Instant.parse("2026-07-29T20:00:00Z")));
            assertTrue(recording.rateBand("member0","festival-a",new Band("Alpha"),values[1]).success());
            assertEquals(values[0],opinions.findByUser("member0").get(0).rating().value());
            assertEquals(values[1],assessments.get(0).rating().value());
            assertEquals(schedule,planning.generate());
        }
    }
    @Then("the complete group schedule remains identical")
    public void same(){assertEquals(1,opinions.findByUser("member0").get(0).rating().value());assertEquals(5,assessments.get(0).rating().value());assertEquals(schedule,planning.generate());}
    @When("that festival planning intent changes to 1")
    public void veto(){preferences("Alpha","1");}
    @Then("the public group schedule has no selections")
    public void none(){assertEquals(SharedScheduleStatus.NO_SELECTIONS,planning.generate().status());}
}
