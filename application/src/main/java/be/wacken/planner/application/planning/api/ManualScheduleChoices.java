package be.wacken.planner.application.planning.api;

import be.wacken.planner.application.ScheduleDecisionCandidate;
import be.wacken.planner.application.TimelineSlot;
import java.util.*;
import java.util.stream.Collectors;

/** Festival-bound manual choices; presentation labels and persistence remain adapter concerns. */
public interface ManualScheduleChoices {
    void validateSelection(String festivalId, TimelineSlot slot, ScheduleDecisionCandidate candidate);
    void select(String festivalId, TimelineSlot slot, ScheduleDecisionCandidate candidate);
    void clear(String festivalId, TimelineSlot slot);
    View view(String festivalId, TimelineSlot slot);
    Map<String,String> locks(String festivalId);

    record View(ScheduleDecisionCandidate generated, ScheduleDecisionCandidate visible,
                boolean manual, List<ScheduleDecisionCandidate> alternatives) {
        public View { alternatives=List.copyOf(alternatives); }
        public boolean displacedGenerated() { return !visible.bandName().equals(generated.bandName()); }
    }
    static String candidateKey(ScheduleDecisionCandidate candidate) {
        return candidate.bandName()+"|"+candidate.stageName()+"|"+candidate.start()+"|"+candidate.end();
    }
    static String conflictKey(TimelineSlot slot) {
        var candidates=slot.candidates().isEmpty()?List.of(generated(slot)):slot.candidates();
        return candidates.stream().map(ManualScheduleChoices::candidateKey).sorted().collect(Collectors.joining("||"));
    }
    static ScheduleDecisionCandidate generated(TimelineSlot slot) {
        return new ScheduleDecisionCandidate(slot.bandName(),slot.rating(),slot.stageName(),slot.start(),slot.end(),"CHOSEN",true);
    }
}
