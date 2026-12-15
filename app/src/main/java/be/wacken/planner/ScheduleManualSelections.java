package be.wacken.planner;

import be.wacken.planner.application.ScheduleDecisionCandidate;
import be.wacken.planner.application.TimelineSlot;
import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.planning.api.ManualScheduleChoices;
import java.util.*;

/** Android labels/rendering over the festival-bound Group Planning capability. */
final class ScheduleManualSelections {
    private final String festivalId;
    private final ManualScheduleChoices choices;
    ScheduleManualSelections(){this(Map.of());}
    ScheduleManualSelections(Map<String,String> locks){this("wacken-2026",locks);}
    ScheduleManualSelections(String festivalId,Map<String,String> locks){
        this.festivalId=festivalId;this.choices=ContextServices.manualChoices(festivalId,locks);
    }
    void validateSelection(TimelineSlot slot,ScheduleDecisionCandidate candidate){choices.validateSelection(festivalId,slot,candidate);}
    void select(TimelineSlot slot,ScheduleDecisionCandidate candidate){choices.select(festivalId,slot,candidate);}
    void clear(TimelineSlot slot){choices.clear(festivalId,slot);}
    boolean isManual(TimelineSlot slot){return choices.view(festivalId,slot).manual();}
    ScheduleDecisionCandidate visibleCandidate(TimelineSlot slot){
        var view=choices.view(festivalId,slot);
        return view.manual()?display(view.visible(),"🔒 LOCKED CHOICE",true):view.generated();
    }
    List<ScheduleDecisionCandidate> detailCandidates(TimelineSlot slot){
        var view=choices.view(festivalId,slot);var result=new ArrayList<ScheduleDecisionCandidate>();
        result.add(view.manual()?display(view.visible(),"🔒 LOCKED CHOICE",true):view.generated());
        if(view.displacedGenerated())result.add(display(view.generated(),"GENERATED CHOICE",false));
        for(var candidate:view.alternatives())result.add(display(candidate,candidate.status(),false));
        return result;
    }
    Map<String,String> locks(){return choices.locks(festivalId);}
    static String conflictKey(TimelineSlot slot){return ManualScheduleChoices.conflictKey(slot);}
    static String candidateKey(ScheduleDecisionCandidate candidate){return ManualScheduleChoices.candidateKey(candidate);}
    private ScheduleDecisionCandidate display(ScheduleDecisionCandidate c,String status,boolean selected){
        return new ScheduleDecisionCandidate(c.bandName(),c.rating(),c.stageName(),c.start(),c.end(),status,selected);
    }
}
