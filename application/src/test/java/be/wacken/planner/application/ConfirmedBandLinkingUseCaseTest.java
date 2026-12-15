package be.wacken.planner.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.BandRepository;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.domain.FestivalLineupEntry;
import be.wacken.planner.domain.FestivalLineupRepository;
import be.wacken.planner.domain.FestivalRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

final class ConfirmedBandLinkingUseCaseTest {
    @Test
    void confirmedLinkIsAcknowledgedAndRemovedFromUnresolvedReviewWithoutReplacingLineup() {
        InMemoryFestivalRepository festivals = new InMemoryFestivalRepository();
        InMemoryLineupRepository lineups = new InMemoryLineupRepository();
        InMemoryBandRepository bands = new InMemoryBandRepository();
        InMemoryConfirmedBandLinkRepository links = new InMemoryConfirmedBandLinkRepository();
        festivals.save(Festival.active("summer-breeze-2027", "Summer Breeze 2027"));
        lineups.saveAllForFestival("summer-breeze-2027", List.of(
                new FestivalLineupEntry("summer-breeze-2027", new Band("Unknown Act"), "Unknown Act")));
        int replacementsBeforeLink = lineups.replacements;
        bands.save(new Band("Known Act"));

        BandLinkResult result = new LinkImportedBandUseCase(festivals, lineups, bands, links)
                .link("Unknown Act", "Unknown Act", "Known Act");

        assertTrue(result.success());
        assertEquals("Linked Unknown Act to Known Act.", result.message());
        assertEquals(replacementsBeforeLink, lineups.replacements);
        assertEquals("Unknown Act", lineups.findByFestival("summer-breeze-2027").get(0).band().name());
        assertEquals(1, links.confirmed.size());
        assertTrue(new ReviewImportedBandLinksUseCase(festivals, lineups, bands, links).review().isEmpty());
    }

    private static final class InMemoryConfirmedBandLinkRepository implements ConfirmedBandLinkRepository {
        private final List<ConfirmedBandLink> confirmed = new ArrayList<>();
        private final List<ConfirmedBandLinkCommand> pending = new ArrayList<>();

        @Override public Optional<ConfirmedBandLinkCommand> pending(String festivalId, String sourceBandName,
                                                                     String targetBandName) {
            return pending.stream().filter(command -> command.festivalId().equals(festivalId)
                    && command.sourceBandName().equals(sourceBandName)
                    && command.targetBandName().equals(targetBandName)).findFirst();
        }

        @Override public ConfirmedBandLink confirm(ConfirmedBandLinkCommand command) {
            pending.removeIf(existing -> existing.operationId().equals(command.operationId()));
            ConfirmedBandLink link = new ConfirmedBandLink(command.operationId(), command.festivalId(),
                    command.sourceBandName(), command.uploadedDisplayName(), command.targetBandName(), Instant.EPOCH);
            confirmed.add(link);
            return link;
        }

        @Override public List<ConfirmedBandLink> findByFestival(String festivalId) {
            return confirmed.stream().filter(link -> link.festivalId().equals(festivalId)).toList();
        }
    }

    private static final class InMemoryFestivalRepository implements FestivalRepository {
        private final List<Festival> festivals = new ArrayList<>();
        @Override public List<Festival> findAll() { return List.copyOf(festivals); }
        @Override public void save(Festival festival) { festivals.add(festival); }
    }

    private static final class InMemoryLineupRepository implements FestivalLineupRepository {
        private final List<FestivalLineupEntry> entries = new ArrayList<>();
        private int replacements;
        @Override public void saveAllForFestival(String festivalId, List<FestivalLineupEntry> values) {
            replacements++;
            entries.removeIf(entry -> entry.festivalId().equals(festivalId));
            entries.addAll(values);
        }
        @Override public List<FestivalLineupEntry> findByFestival(String festivalId) {
            return entries.stream().filter(entry -> entry.festivalId().equals(festivalId)).toList();
        }
    }

    private static final class InMemoryBandRepository implements BandRepository {
        private final List<Band> bands = new ArrayList<>();
        @Override public void save(Band band) { bands.add(band); }
        @Override public void replaceAll(List<Band> values) { bands.clear(); bands.addAll(values); }
        @Override public Optional<Band> findByName(String name) {
            return bands.stream().filter(band -> band.name().equals(name)).findFirst();
        }
        @Override public List<Band> findAll() { return List.copyOf(bands); }
    }
}
