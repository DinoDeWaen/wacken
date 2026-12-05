package be.wacken.planner.application.planning.internal;

import be.wacken.planner.application.ScheduleDecisionCandidate;
import be.wacken.planner.application.TimelineSlot;
import be.wacken.planner.application.planning.api.ManualScheduleChoices;
import be.wacken.planner.domain.DomainValidationException;
import java.util.*;

/** Owns candidate eligibility and choice state without Android labels or stores. */
public final class ManualScheduleChoiceState implements ManualScheduleChoices {
    private final String festivalId;
    private final Map<String,String> selected;
    public ManualScheduleChoiceState(String festivalId,Map<String,String> locks) {
        if(festivalId==null||festivalId.isBlank())throw new DomainValidationException("Select a festival before choosing an act.");
        this.festivalId=festivalId;
        selected=new LinkedHashMap<>(Objects.requireNonNull(locks));
    }
    @Override public void validateSelection(String festival,TimelineSlot slot,ScheduleDecisionCandidate candidate) {
        scope(festival);
        String key=ManualScheduleChoices.candidateKey(candidate);
        boolean eligible=slot.candidates().stream().anyMatch(c->key.equals(ManualScheduleChoices.candidateKey(c)))
                ||key.equals(ManualScheduleChoices.candidateKey(ManualScheduleChoices.generated(slot)));
        if(!eligible)throw new DomainValidationException("Choose a current alternative from this schedule.");
    }
    @Override public void select(String festival,TimelineSlot slot,ScheduleDecisionCandidate candidate) {
        validateSelection(festival,slot,candidate);
        selected.put(ManualScheduleChoices.conflictKey(slot),ManualScheduleChoices.candidateKey(candidate));
    }
    @Override public void clear(String festival,TimelineSlot slot) {
        scope(festival);selected.remove(ManualScheduleChoices.conflictKey(slot));
    }
    @Override public View view(String festival,TimelineSlot slot) {
        scope(festival);
        var generated=ManualScheduleChoices.generated(slot);
        String key=selected.get(ManualScheduleChoices.conflictKey(slot));
        var visible=slot.candidates().stream().filter(c->ManualScheduleChoices.candidateKey(c).equals(key)).findFirst()
                .orElse(ManualScheduleChoices.candidateKey(generated).equals(key)?generated:null);
        boolean manual=visible!=null;
        var chosen=manual?visible:generated;
        var alternatives=slot.candidates().stream()
                .filter(c->!c.bandName().equals(chosen.bandName())&&!c.bandName().equals(generated.bandName())).toList();
        return new View(generated,chosen,manual,alternatives);
    }
    @Override public Map<String,String> locks(String festival) {
        scope(festival);return Collections.unmodifiableMap(new LinkedHashMap<>(selected));
    }
    private void scope(String festival) {
        if(!festivalId.equals(festival))throw new DomainValidationException("The schedule choice belongs to another festival.");
    }
}
