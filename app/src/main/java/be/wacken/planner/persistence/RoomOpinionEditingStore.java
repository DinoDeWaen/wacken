package be.wacken.planner.persistence;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;

/** Atomic local queue and accepted cache. A receipt is never installed as current opinion state. */
public final class RoomOpinionEditingStore implements OpinionEditingStore,be.wacken.planner.OpinionSyncStore {
    private final WackenDatabase database;
    private final RoomOpinionDao opinions;
    private final Supplier<String> actor;
    public RoomOpinionEditingStore(WackenDatabase database,Supplier<String> actor){
        this.database=Objects.requireNonNull(database);this.opinions=database.opinions();this.actor=Objects.requireNonNull(actor);
    }
    private void scope(String member){
        if(member==null||member.isBlank()||!member.equals(actor.get()))
            throw new DomainValidationException("Account changed. Sign in again to recover your pending opinions.");
    }
    public List<CanonicalBand> catalog(String member){
        scope(member);var result=opinions.references().stream().map(r->new CanonicalBand(r.bandId,new Band(r.bandName))).toList();
        scope(member);return result;
    }
    public void cacheCatalog(String member,List<CanonicalBand> catalog){
        scope(member);Set<String> ids=new HashSet<>();
        for(var band:catalog)if(!ids.add(band.id()))throw new DomainValidationException("The catalog contains an ambiguous canonical reference.");
        database.runInTransaction(()->{
            scope(member);opinions.clearReferences();
            for(var band:catalog)opinions.saveReference(new RoomCanonicalBandReference(band.id(),band.band().name()));
            scope(member);
        });
    }
    private Optional<PersonalBandRating> accepted(String member,CanonicalBand band){
        var rows=opinions.accepted(member,band.id());
        if(rows.size()>1)throw new DomainValidationException("Refresh the accepted opinion before editing this band.");
        if(!rows.isEmpty())return Optional.of(rows.get(0).domain());
        // Bounded legacy exact-name bridge; never choose one of several canonical IDs.
        var named=database.ratingStates().current(member,band.band().name());
        var references=opinions.referencesNamed(band.band().name());
        if(named!=null&&named.bandId==null&&references.size()==1&&references.get(0).bandId.equals(band.id()))
            return Optional.of(named.domain());
        return Optional.empty();
    }
    @Override public OpinionEditing.State view(String member,CanonicalBand band){
        scope(member);return database.runInTransaction(()->{
            scope(member);var result=new OpinionEditing.State(accepted(member,band),
                Optional.ofNullable(opinions.latest(member,band.id())).map(this::operation),
                Optional.ofNullable(opinions.conflict(member,band.id())).map(this::operation));
            scope(member);return result;
        });
    }
    @Override public PendingOpinionOperation enqueue(String member,CanonicalBand band,Rating rating,String operationId,Instant recordedAt){
        scope(member);String normalized=UUID.fromString(operationId).toString();
        if(rating.value()==0)throw new DomainValidationException("Choose an overall band rating1–5.");
        Objects.requireNonNull(recordedAt);
        return database.runInTransaction(()->enqueueInside(member,band,rating,normalized,recordedAt));
    }
    private PendingOpinionOperation enqueueInside(String member,CanonicalBand band,Rating rating,String id,Instant time){
        scope(member);var reference=opinions.reference(band.id());
        if(reference==null||!reference.bandName.equals(band.band().name()))
            throw new DomainValidationException("Refresh the catalog to confirm this band before editing its overall rating.");
        var previous=opinions.latest(member,band.id());
        if(previous!=null&&previous.state.equals("CONFLICT"))
            throw new DomainValidationException("Review the current opinion and resolve the retained conflict first.");
        RoomPendingOpinionOperation row;
        if(previous!=null&&previous.state.equals("PENDING")&&!previous.attempted){
            row=previous;row.operationId=id;row.value=rating.value();row.recordedAt=time.toString();
            opinions.updatePending(row);
        }else{
            row=new RoomPendingOpinionOperation();row.operationId=id;row.userName=member;row.bandId=band.id();row.bandName=reference.bandName;
            row.value=rating.value();row.recordedAt=time.toString();
            if(previous!=null&&previous.state.equals("PENDING")){
                row.predecessorId=previous.operationId;row.expectedRevision=null;
            }else if(previous!=null&&previous.state.equals("ACKNOWLEDGED")){
                row.predecessorId=previous.operationId;row.expectedRevision=previous.appliedRevision;
            }else row.expectedRevision=accepted(member,band).map(PersonalBandRating::revision).orElse(-1L);
            row.sequence=opinions.insertPending(row);
        }
        scope(member);return operation(row);
    }
    public Optional<PendingOpinionOperation> nextToSend(String member){
        scope(member);return database.runInTransaction(()->{
            scope(member);var row=opinions.next(member);
            if(row==null)return Optional.empty();
            if(!row.attempted){row.attempted=true;opinions.updatePending(row);}
            scope(member);return Optional.of(operation(row));
        });
    }
    private RoomPendingOpinionOperation matching(String member,PendingOpinionOperation expected){
        if(!member.equals(expected.userName()))throw new DomainValidationException("Another member's opinion operation cannot be acknowledged.");
        var row=opinions.operation(expected.operationId());
        if(row==null||!row.userName.equals(member)||!row.bandId.equals(expected.bandId())||row.value!=expected.rating().value()
            ||!Instant.parse(row.recordedAt).equals(expected.recordedAt())||row.expectedRevision==null
            ||expected.expectedRevision().isEmpty()||row.expectedRevision.longValue()!=expected.expectedRevision().getAsLong()||!row.attempted)
            throw new DomainValidationException("The confirmed request does not match the retained opinion operation.");
        return row;
    }
    public void acknowledge(String member,PendingOpinionOperation expected,long revision){
        scope(member);database.runInTransaction(()->{
            scope(member);var row=matching(member,expected);
            if(revision<0||revision!=row.expectedRevision+1)throw new DomainValidationException("The opinion confirmation has an unexpected revision.");
            if(row.state.equals("ACKNOWLEDGED")||row.state.equals("RESOLVED")){
                if(row.appliedRevision==null||row.appliedRevision!=revision)throw new DomainValidationException("The opinion confirmation changed between retries.");
                return;
            }
            if(!row.state.equals("PENDING"))throw new DomainValidationException("Resolve the retained opinion conflict before accepting another confirmation.");
            row.state="ACKNOWLEDGED";row.appliedRevision=revision;opinions.updatePending(row);
            for(var successor:opinions.successors(member,row.operationId)){
                if(successor.attempted)throw new DomainValidationException("A waiting successor was already sent without its revision.");
                successor.expectedRevision=revision;opinions.updatePending(successor);
            }
            scope(member);
        });
    }
    public void markConflict(String member,PendingOpinionOperation expected,String reason){
        scope(member);database.runInTransaction(()->{
            scope(member);var row=matching(member,expected);
            if(!row.state.equals("PENDING")&&!row.state.equals("CONFLICT"))throw new DomainValidationException("This opinion operation was already confirmed.");
            row.state="CONFLICT";row.conflictReason=reason;opinions.updatePending(row);scope(member);
        });
    }
    public void mergeOpinions(String member,List<BandOpinionSnapshot> snapshot){
        scope(member);Map<String,BandOpinionSnapshot> byId=new HashMap<>();Map<String,String> names=new HashMap<>();
        for(var row:snapshot){
            if(!member.equals(row.opinion().userName())||byId.put(row.bandId(),row)!=null)
                throw new DomainValidationException("The opinion snapshot has an unexpected member or duplicate identity.");
            String previous=names.put(row.opinion().band().name(),row.bandId());
            if(previous!=null&&!previous.equals(row.bandId()))throw new DomainValidationException("Different canonical opinions cannot share a compatibility name key.");
        }
        database.runInTransaction(()->{
            scope(member);
            for(var row:snapshot){
                var named=database.ratingStates().current(member,row.opinion().band().name());
                if(named!=null&&named.bandId!=null&&!named.bandId.equals(row.bandId()))
                    throw new DomainValidationException("Refresh the catalog; this name belongs to another retained canonical opinion.");
                var current=accepted(member,new CanonicalBand(row.bandId(),row.opinion().band()));
                if(current.isPresent()&&current.orElseThrow().revision()>row.opinion().revision())continue;
                opinions.deleteAcceptedReference(member,row.bandId());
                database.ratingStates().saveCurrent(RoomPersonalBandRating.from(row.opinion(),row.bandId()));
                opinions.saveReference(new RoomCanonicalBandReference(row.bandId(),row.opinion().band().name()));
            }
            for(var row:opinions.operations(member)){
                boolean refreshed=row.appliedRevision!=null&&opinions.accepted(member,row.bandId).stream().anyMatch(r->r.revision>=row.appliedRevision);
                if(row.state.equals("ACKNOWLEDGED")&&refreshed){
                    row.state="RESOLVED";opinions.updatePending(row);
                }
            }
            scope(member);
        });
    }
    @Override public void mergeServerSnapshot(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> snapshot){
        scope(member);database.runInTransaction(()->{
            scope(member);cacheCatalog(member,catalog);mergeOpinions(member,snapshot);scope(member);
        });
    }
    /** Caller must have refreshed authoritative accepted state before explicit reconciliation. */
    public void resolveConflict(String member,CanonicalBand band,boolean keepLocal,String operationId,Instant time){
        scope(member);String id=UUID.fromString(operationId).toString();
        database.runInTransaction(()->{
            scope(member);if(opinions.conflict(member,band.id())==null)throw new DomainValidationException("Refresh the opinion before resolving this conflict.");
            var latest=opinions.latest(member,band.id());int value=latest.value;
            for(var row:opinions.operations(member))if(row.bandId.equals(band.id())&&(row.state.equals("PENDING")||row.state.equals("CONFLICT"))){
                if(row.state.equals("PENDING")&&row.attempted)throw new DomainValidationException("Retry the uncertain opinion operation before resolving it.");
                row.state="RESOLVED";opinions.updatePending(row);
            }
            if(keepLocal)enqueueInside(member,band,Rating.of(value),id,time);
            scope(member);
        });
    }
    public int pendingCount(String member){scope(member);return (int)opinions.operations(member).stream().filter(r->!r.state.equals("RESOLVED")).count();}
    public List<PendingOpinionOperation> operations(String member){scope(member);return opinions.operations(member).stream().map(this::operation).toList();}
    private PendingOpinionOperation operation(RoomPendingOpinionOperation row){
        return new PendingOpinionOperation(row.sequence,row.operationId,row.userName,row.bandId,row.bandName,Rating.of(row.value),Instant.parse(row.recordedAt),
            row.expectedRevision==null?OptionalLong.empty():OptionalLong.of(row.expectedRevision),Optional.ofNullable(row.predecessorId),row.attempted,
            PendingOpinionOperation.Status.valueOf(row.state),row.appliedRevision==null?OptionalLong.empty():OptionalLong.of(row.appliedRevision));
    }
}
