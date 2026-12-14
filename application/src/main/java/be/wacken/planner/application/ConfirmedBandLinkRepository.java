package be.wacken.planner.application;

import java.util.List;
import java.util.Optional;

/** Persists retryable link requests and exposes only server-acknowledged links. */
public interface ConfirmedBandLinkRepository {
    /** Returns the retained request so a retry uses the same operation identity and payload. */
    Optional<ConfirmedBandLinkCommand> pending(String festivalId, String sourceBandName, String targetBandName);

    /** Commits locally only after the backend confirms or replays the exact request. */
    ConfirmedBandLink confirm(ConfirmedBandLinkCommand command);

    List<ConfirmedBandLink> findByFestival(String festivalId);
}
