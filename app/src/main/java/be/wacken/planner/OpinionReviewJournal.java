package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.CanonicalBand;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;

/** Durable review policy independent of Android; storage supplies transactions and cache mapping. */
final class OpinionReviewJournal implements OpinionReviewStore,OpinionReviewSync.Store {
    record Row(String operationId,String member,String request,String snapshot,String response,String state,String createdAt) {
        Row state(String next,String receipt){return new Row(operationId,member,request,snapshot,receipt,next,createdAt);}
    }
    interface Storage {
        <T>T transaction(Supplier<T> action);
        List<Row> rows(String member);
        void save(Row row);
        List<OpinionProposal> proposals(String member);
        OpinionEditing.State opinion(String member,CanonicalBand band);
        void publish(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions,List<OpinionProposal> proposals);
    }
    private final Storage storage;
    private final Supplier<String> actor;
    OpinionReviewJournal(Storage storage,Supplier<String> actor){this.storage=Objects.requireNonNull(storage);this.actor=Objects.requireNonNull(actor);}
    private void scope(String member){if(member==null||member.isBlank()||!member.equals(actor.get()))throw new IllegalStateException("Account changed. Your retained review remains available after signing back in.");}
    private <T>T transaction(String member,Supplier<T> action){scope(member);return storage.transaction(()->{scope(member);T result=action.get();scope(member);return result;});}
    private OpinionReviewBatch batch(Row row){
        try{return OpinionReviewPersistence.restore(row.operationId(),row.member(),row.request(),row.snapshot(),row.createdAt());}
        catch(IOException error){throw new IllegalStateException("Retained review context could not be validated. No decision was sent.",error);}
    }
    private Optional<SupabaseOpinionReviewClient.Receipt> receipt(Row row){
        try{return row.response()==null?Optional.empty():Optional.of(SupabaseOpinionReviewClient.receipt(batch(row),row.response()));}
        catch(IOException error){throw new IllegalStateException("Retained review confirmation could not be validated.",error);}
    }
    private List<Row> rows(String member){var rows=storage.rows(member);Set<String> ids=new HashSet<>();for(var row:rows)if(!member.equals(row.member())||!ids.add(row.operationId()))throw new IllegalStateException("Unexpected retained review owner or identity.");return rows;}
    private Row matching(String member,OpinionReviewBatch expected){
        if(!member.equals(expected.member()))throw new IllegalStateException("Review only your own changes.");
        var row=rows(member).stream().filter(r->r.operationId().equals(expected.operationId())).findFirst().orElseThrow(()->new IllegalStateException("The original reviewed request is unavailable."));
        if(!batch(row).equals(expected))throw new IllegalStateException("The retained reviewed request changed.");return row;
    }
    @Override public List<OpinionReviewSync.Retained> active(String member){return transaction(member,()->rows(member).stream().filter(r->!r.state().equals("RESOLVED")).map(r->new OpinionReviewSync.Retained(batch(r),OpinionReviewSync.State.valueOf(r.state()),receipt(r))).toList());}
    List<OpinionProposal> proposals(String member){return transaction(member,()->List.copyOf(storage.proposals(member)));}
    List<OpinionExportSource.Proposal> exportProposals(String member){return transaction(member,()->{
        var result=new ArrayList<OpinionExportSource.Proposal>();Set<String> retainedContexts=new HashSet<>();
        for(var row:rows(member)){
            var original=batch(row);var confirmed=receipt(row);
            boolean unsent=row.state().equals("READY")||row.state().equals("UNCERTAIN");
            if((!unsent&&!Set.of("CONFIRMED","REFRESHED","RESOLVED").contains(row.state()))||unsent==confirmed.isPresent())throw new IllegalStateException("Retained export confirmation state is invalid.");
            for(int i=0;i<original.choices().size();i++){
                var p=original.choices().get(i).proposal();retainedContexts.add(p.proposalId()+":"+p.expectedOpinionRevision()+":"+p.assessmentRevision());
                var status=OpinionExportSource.ProposalStatus.PENDING;OptionalLong applied=OptionalLong.empty();String sync=row.state().equals("READY")?"NOT_SENT":"UNCERTAIN";
                if(confirmed.isPresent()){
                    var outcome=confirmed.orElseThrow().outcomes().get(i);
                    status=switch(outcome.status()){case APPLIED->OpinionExportSource.ProposalStatus.ACCEPTED;case KEPT->OpinionExportSource.ProposalStatus.KEPT;case CONFLICT->OpinionExportSource.ProposalStatus.CONFLICT;};
                    if(outcome.status()==SupabaseOpinionReviewClient.Status.APPLIED)applied=outcome.revision();
                    sync=row.state().equals("CONFIRMED")?"CONFIRMED_AWAITING_REFRESH":"CONFIRMED";
                }
                result.add(new OpinionExportSource.Proposal(p,status,sync,Optional.of(original.operationId()),applied));
            }
        }
        for(var p:storage.proposals(member))if(!retainedContexts.contains(p.proposalId()+":"+p.expectedOpinionRevision()+":"+p.assessmentRevision()))
            result.add(new OpinionExportSource.Proposal(p,OpinionExportSource.ProposalStatus.PENDING,"CACHED",Optional.empty(),OptionalLong.empty()));
        return List.copyOf(result);
    });}
    @Override public void retain(String member,List<OpinionReviewBatch> batches){
        var immutable=List.copyOf(batches);if(immutable.isEmpty())return;
        transaction(member,()->{
            if(!active(member).isEmpty())throw new IllegalStateException("Finish or recover the retained review before starting another decision.");
            Map<String,OpinionProposal> known=new HashMap<>();for(var p:storage.proposals(member))if(known.put(p.proposalId(),p)!=null)throw new IllegalStateException("Refresh duplicate review context.");
            Set<String> operations=new HashSet<>(),proposals=new HashSet<>(),bands=new HashSet<>();var saved=new ArrayList<Row>();
            for(var batch:immutable){
                if(!member.equals(batch.member())||!operations.add(batch.operationId())||rows(member).stream().anyMatch(r->r.operationId().equals(batch.operationId())))throw new IllegalStateException("The review operation already belongs to retained work.");
                for(var choice:batch.choices()){
                    var p=choice.proposal();var current=storage.opinion(member,p.band());
                    if(!p.equals(known.get(p.proposalId()))||!p.eligible()||!proposals.add(p.proposalId())||!bands.add(p.band().id()))throw new IllegalStateException("The reviewed list changed. Refresh before deciding.");
                    if(current.pending().isPresent()||current.conflict().isPresent())throw new IllegalStateException("Sync or resolve your pending overall opinion before reviewing this band.");
                    var accepted=current.accepted().filter(r->member.equals(r.userName())&&r.band().equals(p.band().band()));
                    if(accepted.isEmpty()||accepted.orElseThrow().revision()!=p.expectedOpinionRevision()||!accepted.orElseThrow().rating().equals(p.expectedRating()))throw new IllegalStateException("The accepted opinion changed. Refresh before deciding.");
                }
                try{saved.add(new Row(batch.operationId(),member,SupabaseOpinionReviewClient.request(batch),OpinionReviewPersistence.snapshot(batch),null,"READY",batch.createdAt().toString()));}
                catch(IOException error){throw new IllegalStateException("The original review could not be retained.",error);}
            }
            for(var row:saved)storage.save(row);return null;
        });
    }
    @Override public void attempt(String member,OpinionReviewBatch batch){transaction(member,()->{
        var row=matching(member,batch);if(!row.state().equals("READY")&&!row.state().equals("UNCERTAIN"))throw new IllegalStateException("This review was already confirmed; refresh its result.");
        if(row.response()!=null)throw new IllegalStateException("A confirmed review cannot be sent again.");
        // A retained READY chunk may outlive capability/network failure. Only its first
        // attempt can be blocked; an UNCERTAIN request must keep exact replay identity.
        if(row.state().equals("READY"))for(var choice:batch.choices()){
            var current=storage.opinion(member,choice.proposal().band());
            if(current.pending().isPresent()||current.conflict().isPresent())
                throw new IllegalStateException("Sync or resolve your pending overall opinion before sending this review. The original decision was retained.");
        }
        storage.save(row.state("UNCERTAIN",null));return null;
    });}
    @Override public void confirm(String member,OpinionReviewBatch batch,SupabaseOpinionReviewClient.Receipt confirmation){transaction(member,()->{
        var row=matching(member,batch);
        try{
            String json=OpinionReviewPersistence.receipt(confirmation);var checked=SupabaseOpinionReviewClient.receipt(batch,json);
            if(row.response()!=null){if(!receipt(row).orElseThrow().equals(checked))throw new IllegalStateException("The review receipt changed between retries.");return null;}
            if(!row.state().equals("UNCERTAIN"))throw new IllegalStateException("Retain the attempted request before confirming a review.");
            storage.save(row.state("CONFIRMED",json));return null;
        }catch(IOException error){throw new IllegalStateException("The review receipt could not be confirmed; its original request was retained.",error);}
    });}
    private boolean fresh(String member,OpinionReviewBatch batch,SupabaseOpinionReviewClient.Receipt receipt){
        for(int i=0;i<batch.choices().size();i++){
            var p=batch.choices().get(i).proposal();var current=storage.opinion(member,p.band());
            if(current.pending().isPresent()||current.conflict().isPresent())return false;
            var accepted=current.accepted().filter(r->member.equals(r.userName()));
            if(accepted.isEmpty())return false;
            var revision=receipt.outcomes().get(i).revision();if(revision.isPresent()&&accepted.orElseThrow().revision()<revision.getAsLong())return false;
        }
        return true;
    }
    @Override public void publish(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions,List<OpinionProposal> proposals){transaction(member,()->{
        if(opinions.stream().anyMatch(r->!member.equals(r.opinion().userName()))||proposals.stream().anyMatch(r->!member.equals(r.member())))throw new IllegalStateException("Another member's review snapshot cannot be published.");
        // A read begun before Keep/Accept may finish later. Retained receipts are permanent
        // tombstones for those proposal identities, including after explicit dismissal.
        Set<String> decided=new HashSet<>();
        for(var row:rows(member))receipt(row).ifPresent(r->r.outcomes().stream()
            .filter(o->o.status()==SupabaseOpinionReviewClient.Status.APPLIED||o.status()==SupabaseOpinionReviewClient.Status.KEPT)
            .forEach(o->decided.add(o.proposalId())));
        var unresolved=proposals.stream().filter(p->!decided.contains(p.proposalId())).toList();
        storage.publish(member,List.copyOf(catalog),List.copyOf(opinions),unresolved);
        for(var row:rows(member))if(!row.state().equals("RESOLVED")&&row.response()!=null){
            boolean ready=fresh(member,batch(row),receipt(row).orElseThrow());storage.save(row.state(ready?"REFRESHED":"CONFIRMED",row.response()));
        }
        return null;
    });}
    @Override public void dismiss(String member){transaction(member,()->{
        var active=rows(member).stream().filter(r->!r.state().equals("RESOLVED")).toList();
        for(var row:active)if(!row.state().equals("REFRESHED")||!fresh(member,batch(row),receipt(row).orElseThrow()))throw new IllegalStateException("Refresh current opinions and recover pending local work before closing these outcomes.");
        for(var row:active)storage.save(row.state("RESOLVED",row.response()));return null;
    });}
}
