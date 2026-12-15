package be.wacken.planner.application;

import be.wacken.planner.application.assembly.ContextServices;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpinionEditingTest {
    private final Instant now=Instant.parse("2026-12-05T20:00:00Z");
    private final CanonicalBand band=new CanonicalBand("canonical-band",new Band("Band"));
    private int writes;
    private PendingOpinionOperation pending;
    private final OpinionEditingStore store=new OpinionEditingStore(){
        private void owner(String member){if(!member.equals("me"))throw new DomainValidationException("Account changed");}
        public OpinionEditing.State view(String member,CanonicalBand selected){owner(member);return new OpinionEditing.State(Optional.empty(),Optional.ofNullable(pending),Optional.empty());}
        public PendingOpinionOperation enqueue(String member,CanonicalBand selected,Rating rating,String operation,Instant time){
            owner(member);assertEquals("canonical-band",selected.id());writes++;
            return pending=new PendingOpinionOperation(1,operation,member,selected.id(),selected.band().name(),rating,time,
                    OptionalLong.of(-1),Optional.empty(),false,PendingOpinionOperation.Status.PENDING,OptionalLong.empty());
        }
    };
    @Test void knownBandCanBeEditedWithoutAFestivalAndViewingCannotReplayTheAction(){
        var editing=ContextServices.opinionEditing(store,Clock.fixed(now,ZoneOffset.UTC));
        var operation=editing.set("me",band,3);
        assertEquals(3,operation.rating().value());assertEquals(now,operation.recordedAt());
        assertDoesNotThrow(()->UUID.fromString(operation.operationId()));
        assertEquals(operation,editing.view("me",band).pending().orElseThrow());
        editing.view("me",band);assertEquals(1,writes);
    }
    @Test void resetAndOutOfScaleValuesCannotReachPersistence(){
        var editing=ContextServices.opinionEditing(store,Clock.fixed(now,ZoneOffset.UTC));
        for(int value:List.of(0,-1,6))assertThrows(DomainValidationException.class,()->editing.set("me",band,value));
        assertEquals(0,writes);
    }
    @Test void anotherMemberCannotQueueOrReadAnOpinion(){
        var editing=ContextServices.opinionEditing(store,Clock.fixed(now,ZoneOffset.UTC));
        assertThrows(DomainValidationException.class,()->editing.set("other",band,3));
        assertThrows(DomainValidationException.class,()->editing.view("other",band));assertEquals(0,writes);
    }
}
