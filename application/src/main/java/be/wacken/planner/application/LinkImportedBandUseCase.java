package be.wacken.planner.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.BandRepository;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.domain.FestivalLifecycle;
import be.wacken.planner.domain.FestivalLineupEntry;
import be.wacken.planner.domain.FestivalLineupRepository;
import be.wacken.planner.domain.FestivalRepository;

public final class LinkImportedBandUseCase {
    private final FestivalRepository festivals;
    private final FestivalLineupRepository lineups;
    private final BandRepository bands;
    private final ConfirmedBandLinkRepository confirmedLinks;

    public LinkImportedBandUseCase(FestivalRepository festivals, FestivalLineupRepository lineups, BandRepository bands,
                                   ConfirmedBandLinkRepository confirmedLinks) {
        this.festivals = Objects.requireNonNull(festivals, "festivals must not be null");
        this.lineups = Objects.requireNonNull(lineups, "lineups must not be null");
        this.bands = Objects.requireNonNull(bands, "bands must not be null");
        this.confirmedLinks = Objects.requireNonNull(confirmedLinks, "confirmedLinks must not be null");
    }

    public BandLinkResult link(String currentBandName, String uploadedDisplayName, String selectedBandName) {
        if (selectedBandName == null || selectedBandName.isBlank()) {
            return BandLinkResult.noMatch(uploadedDisplayName);
        }
        Optional<Festival> active = FestivalLifecycle.activeFestival(festivals.findAll());
        if (active.isEmpty()) {
            return BandLinkResult.failure("No active festival is available for band linking.");
        }
        Band targetBand = bands.findByName(selectedBandName)
                .orElse(null);
        if (targetBand == null) {
            return BandLinkResult.failure("Selected band no longer exists.");
        }
        List<FestivalLineupEntry> existing = lineups.findByFestival(active.get().id());
        boolean linked = existing.stream().anyMatch(entry -> entry.band().name().equals(currentBandName));
        if (!linked) {
            return BandLinkResult.failure("Imported band is no longer in the active festival lineup.");
        }
        Optional<ConfirmedBandLink> previous = confirmedLinks.findByFestival(active.get().id()).stream()
                .filter(link -> link.sourceBandName().equals(currentBandName))
                .findFirst();
        if (previous.isPresent()) {
            if (previous.get().targetBandName().equals(targetBand.name())) {
                return BandLinkResult.linked(uploadedDisplayName, targetBand.name());
            }
            return BandLinkResult.failure("This imported band is already linked. Refresh the review before choosing another target.");
        }
        ConfirmedBandLinkCommand command = confirmedLinks.pending(active.get().id(), currentBandName, targetBand.name())
                .orElseGet(() -> new ConfirmedBandLinkCommand(UUID.randomUUID(), active.get().id(), currentBandName,
                        uploadedDisplayName, targetBand.name()));
        ConfirmedBandLink confirmation = confirmedLinks.confirm(command);
        if (!confirmation.operationId().equals(command.operationId())
                || !confirmation.festivalId().equals(command.festivalId())
                || !confirmation.sourceBandName().equals(command.sourceBandName())
                || !confirmation.targetBandName().equals(command.targetBandName())
                || !confirmation.uploadedDisplayName().equals(command.uploadedDisplayName())) {
            return BandLinkResult.failure("The server confirmed different link data. Refresh the review before retrying.");
        }
        return BandLinkResult.linked(uploadedDisplayName, targetBand.name());
    }
}
