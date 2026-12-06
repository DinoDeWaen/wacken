package be.wacken.planner.application.preferences.internal;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.Clock;
import java.util.*;

/** Direct-edit entry point; adapters own durability, authenticated transport and queue mechanics. */
public final class StoredOpinionEditing implements OpinionEditing {
    private final OpinionEditingStore store;
    private final Clock clock;
    public StoredOpinionEditing(OpinionEditingStore store,Clock clock){this.store=Objects.requireNonNull(store);this.clock=Objects.requireNonNull(clock);}
    @Override public State view(String member,CanonicalBand band){scope(member,band);return store.view(member,band);}
    @Override public PendingOpinionOperation set(String member,CanonicalBand band,int value){
        scope(member,band);Rating rating=Rating.of(value);
        if(value==0)throw new DomainValidationException("Choose an overall band rating1–5.");
        return store.enqueue(member,band,rating,UUID.randomUUID().toString(),clock.instant());
    }
    private void scope(String member,CanonicalBand band){
        if(member==null||member.isBlank())throw new DomainValidationException("Sign in before editing overall band ratings.");
        Objects.requireNonNull(band);
    }
}
