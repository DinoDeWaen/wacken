package be.wacken.planner.application;

import be.wacken.planner.domain.Festival;

/** Atomically archives, initializes missing opinions and proposes differences,
 * then publishes the acknowledged local view. Failures preserve pending work. */
@FunctionalInterface
public interface FestivalArchiveGateway {
    void archive(Festival festival);
}
