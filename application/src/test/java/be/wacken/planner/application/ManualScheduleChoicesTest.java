package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.planning.api.ManualScheduleChoices;
import be.wacken.planner.domain.GroupDecisionStatus;
import be.wacken.planner.domain.DomainValidationException;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ManualScheduleChoicesTest {
    private final LocalDateTime start=LocalDateTime.of(2026,7,30,18,0);
    private ScheduleDecisionCandidate candidate(String band,int rating,String stage) {
        return new ScheduleDecisionCandidate(band,rating,stage,start,start.plusHours(1),"original status",false);
    }
    private TimelineSlot slot(String generated) {
        return new TimelineSlot(generated,5,"Faster",start,start.plusHours(1),GroupDecisionStatus.GO,
            Optional.empty(),Optional.empty(),List.of(candidate("Generated",5,"Faster"),candidate("Alternative",4,"Harder")));
    }
    @Test void selectingAndClearingPreserveGeneratedFactsAndExistingKeys() {
        var choices=ContextServices.manualChoices("festival",Map.of());var slot=slot("Generated");
        choices.validateSelection("festival",slot,slot.candidates().get(1));
        assertTrue(choices.locks("festival").isEmpty());
        choices.select("festival",slot,slot.candidates().get(1));
        var view=choices.view("festival",slot);
        assertTrue(view.manual());assertEquals("Alternative",view.visible().bandName());
        assertEquals(5,view.generated().rating());assertEquals(4,view.visible().rating());
        assertEquals("Alternative|Harder|2026-07-30T18:00|2026-07-30T19:00||Generated|Faster|2026-07-30T18:00|2026-07-30T19:00",ManualScheduleChoices.conflictKey(slot));
        choices.clear("festival",slot);assertFalse(choices.view("festival",slot).manual());
        assertEquals("Generated",choices.view("festival",slot).visible().bandName());
        assertTrue(choices.locks("festival").isEmpty());
    }
    @Test void foreignFestivalCannotReadSelectOrClearAnyChoice() {
        var choices=ContextServices.manualChoices("festival",Map.of());var slot=slot("Generated");
        choices.select("festival",slot,slot.candidates().get(1));var before=choices.locks("festival");
        assertThrows(DomainValidationException.class,()->choices.view("other",slot));
        assertThrows(DomainValidationException.class,()->choices.select("other",slot,slot.candidates().get(0)));
        assertThrows(DomainValidationException.class,()->choices.clear("other",slot));
        assertThrows(DomainValidationException.class,()->choices.locks("other"));
        assertEquals(before,choices.locks("festival"));
    }
    @Test void candidateOutsideCurrentAlternativesCannotChangeLocks() {
        var choices=ContextServices.manualChoices("festival",Map.of());var slot=slot("Generated");
        assertThrows(DomainValidationException.class,()->choices.select("festival",slot,candidate("Alternative",4,"Wrong stage")));
        assertTrue(choices.locks("festival").isEmpty());
    }
    @Test void eligibleKeyCannotSmuggleDifferentRatingOrStatusIntoTheChoice() {
        var choices=ContextServices.manualChoices("festival",Map.of());var slot=slot("Generated");
        choices.select("festival",slot,candidate("Alternative",1,"Harder"));
        assertEquals(4,choices.view("festival",slot).visible().rating());
        assertEquals("original status",choices.view("festival",slot).visible().status());
    }
    @Test void stalePersistedKeyFallsBackAndMapsAreDefensiveSnapshots() {
        var slot=slot("Generated");var supplied=new HashMap<String,String>();
        supplied.put(ManualScheduleChoices.conflictKey(slot),"stale");
        var choices=ContextServices.manualChoices("festival",supplied);supplied.clear();
        assertFalse(choices.view("festival",slot).manual());
        var snapshot=choices.locks("festival");assertEquals(1,snapshot.size());
        assertThrows(UnsupportedOperationException.class,()->snapshot.clear());
        choices.clear("festival",slot);assertEquals(1,snapshot.size());
    }
    @Test void recalculatingTheWinnerDoesNotDetachManualChoice() {
        var first=slot("Generated");var choices=ContextServices.manualChoices("festival",Map.of());
        choices.select("festival",first,first.candidates().get(1));
        assertTrue(choices.view("festival",slot("Alternative")).manual());
        assertEquals("Alternative",choices.view("festival",slot("Alternative")).visible().bandName());
    }
}
