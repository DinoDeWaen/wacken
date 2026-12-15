package be.wacken.planner.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** In-memory acknowledgement port for application-component Cucumber examples. */
final class ConfirmedBandLinksFixture implements ConfirmedBandLinkRepository {
    private final List<ConfirmedBandLink> confirmed = new ArrayList<>();

    @Override public Optional<ConfirmedBandLinkCommand> pending(String festivalId, String sourceBandName,
                                                                  String targetBandName) {
        return Optional.empty();
    }

    @Override public ConfirmedBandLink confirm(ConfirmedBandLinkCommand command) {
        ConfirmedBandLink link = new ConfirmedBandLink(command.operationId(), command.festivalId(),
                command.sourceBandName(), command.uploadedDisplayName(), command.targetBandName(), Instant.EPOCH);
        confirmed.add(link);
        return link;
    }

    @Override public List<ConfirmedBandLink> findByFestival(String festivalId) {
        return confirmed.stream().filter(link -> link.festivalId().equals(festivalId)).toList();
    }
}
