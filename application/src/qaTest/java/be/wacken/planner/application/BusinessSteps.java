package be.wacken.planner.application;

import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.domain.FestivalRepository;
import be.wacken.planner.domain.Performance;
import be.wacken.planner.domain.Stage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public final class BusinessSteps {
    @When("an intentionally pending control step is executed")
    public void pendingControl() { throw new io.cucumber.java.PendingException("Intentional runner control"); }

    @When("an intentionally failing control assertion is executed")
    public void failedControl() { fail("Intentional runner assertion failure"); }

    private final ListingAndRatingQaScenarioTest.FakeBandRepository bands = new ListingAndRatingQaScenarioTest.FakeBandRepository();
    private final ListingAndRatingQaScenarioTest.FakePerformanceRepository performances = new ListingAndRatingQaScenarioTest.FakePerformanceRepository();
    private final ListingAndRatingQaScenarioTest.FakeRatingRepository ratings = new ListingAndRatingQaScenarioTest.FakeRatingRepository();
    private final Band band = new Band("5th Avenue");
    private RateBandResult result;
    private FestivalStartState start;

    @Given("the existing listing and rating application example")
    public void listing() {
        bands.save(band);
        performances.save(new Performance(band, new Stage("Faster"),
                LocalDateTime.parse("2026-07-30T18:00:00"), LocalDateTime.parse("2026-07-30T19:00:00")));
        assertEquals(List.of(expected(0, true)), list());
    }

    @When("the attendee rates a band and reopens the list")
    public void rate() { result = new RateBandUseCase(ratings).rateBand("fixture-member", band, 5); }

    @Then("the list retains the chosen five-star rating")
    public void saved() {
        assertEquals(RateBandResult.stored(), result);
        assertEquals(List.of(expected(5, false)), list());
    }

    @When("the attendee submits a rating outside zero through five")
    public void invalid() { result = new RateBandUseCase(ratings).rateBand("fixture-member", band, 6); }

    @Then("the rating is rejected and the list stays unrated")
    public void rejected() {
        assertEquals(RateBandResult.failure("Rating must be between 0 and 5."), result);
        assertEquals(List.of(expected(0, true)), list());
    }

    @When("the owner archives the active festival")
    public void archive() {
        FestivalRepository repository = new FestivalRepository() {
            private final List<Festival> festivals = new ArrayList<>(List.of(Festival.active("fixture-festival", "Fixture Festival")));
            public List<Festival> findAll() { return List.copyOf(festivals); }
            public void save(Festival festival) {
                festivals.removeIf(f -> f.id().equals(festival.id()));
                festivals.add(festival);
            }
        };
        start = new ArchiveActiveFestivalUseCase(repository, f -> repository.save(f.archive())).archiveActiveFestival();
    }

    @Then("the start state has a read-only archive and allows adding a festival")
    public void archived() {
        assertTrue(start.activeFestival().isEmpty());
        assertEquals(List.of(Festival.archived("fixture-festival", "Fixture Festival")), start.archivedFestivals());
        assertTrue(start.archivedFestivalsReadOnly());
        assertTrue(start.canAddFestival());
    }

    private List<BandListItem> list() {
        return new ListBandsUseCase(bands, performances, ratings, "fixture-member").listBands();
    }

    private BandListItem expected(int rating, boolean unrated) {
        return new BandListItem("5th Avenue", "Faster", "2026-07-30T18:00", "2026-07-30T19:00", rating, unrated);
    }
}
