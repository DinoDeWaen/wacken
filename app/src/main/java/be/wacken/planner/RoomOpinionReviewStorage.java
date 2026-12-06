package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.CanonicalBand;
import be.wacken.planner.persistence.*;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;
import org.json.*;

/** Thin Room13 mapping/transaction adapter; the Java journal owns review state transitions. */
final class RoomOpinionReviewStorage implements OpinionReviewJournal.Storage {
    private final WackenDatabase database;
    private final RoomOpinionEditingStore editing;
    RoomOpinionReviewStorage(WackenDatabase database,Supplier<String> actor){this.database=Objects.requireNonNull(database);editing=new RoomOpinionEditingStore(database,actor);}
    @Override public <T>T transaction(Supplier<T> action){return database.runInTransaction((java.util.concurrent.Callable<T>)action::get);}
    @Override public List<OpinionReviewJournal.Row> rows(String member){return database.opinions().batches(member).stream().map(r->new OpinionReviewJournal.Row(r.operationId,r.userName,r.requestJson,r.snapshotJson,r.responseJson,r.state,r.createdAt)).toList();}
    @Override public void save(OpinionReviewJournal.Row row){
        var existing=database.opinions().batches(row.member()).stream().filter(r->r.operationId.equals(row.operationId())).findFirst();
        var entity=existing.orElseGet(RoomOpinionReviewBatch::new);entity.operationId=row.operationId();entity.userName=row.member();entity.requestJson=row.request();entity.snapshotJson=row.snapshot();entity.responseJson=row.response();entity.state=row.state();entity.createdAt=row.createdAt();
        if(existing.isPresent())database.opinions().updateBatch(entity);else database.opinions().insertBatch(entity);
    }
    @Override public List<OpinionProposal> proposals(String member){
        var result=new ArrayList<OpinionProposal>();
        for(var row:database.opinions().proposals(member))try{
            var proposal=SupabaseOpinionReviewClient.proposal(new JSONObject(row.payloadJson),member);
            if(!proposal.proposalId().equals(row.proposalId)||!proposal.band().id().equals(row.bandId)||!proposal.band().band().name().equals(row.bandName)||proposal.sourceOrder()!=row.sourceOrder)throw new IOException("Cached review identity differs from its original context.");
            result.add(proposal);
        }catch(JSONException|IOException|IllegalArgumentException|ArithmeticException error){throw new IllegalStateException("Cached opinion changes could not be validated. Refresh before deciding.",error);}
        return List.copyOf(result);
    }
    @Override public OpinionEditing.State opinion(String member,CanonicalBand band){return editing.view(member,band);}
    @Override public void publish(String member,List<CanonicalBand> catalog,List<BandOpinionSnapshot> opinions,List<OpinionProposal> proposals){
        editing.mergeServerSnapshot(member,catalog,opinions);
        database.opinions().clearProposals(member);Set<String> ids=new HashSet<>(),bands=new HashSet<>();
        for(var proposal:proposals){
            if(!member.equals(proposal.member())||!ids.add(proposal.proposalId())||!bands.add(proposal.band().id()))throw new IllegalStateException("Unexpected duplicate or foreign opinion change.");
            var row=new RoomCachedOpinionProposal();row.userName=member;row.proposalId=proposal.proposalId();row.bandId=proposal.band().id();row.bandName=proposal.band().band().name();row.sourceOrder=proposal.sourceOrder();
            try{row.payloadJson=OpinionReviewPersistence.proposal(proposal).toString();}catch(JSONException error){throw new IllegalStateException("Opinion change context could not be retained.",error);}
            database.opinions().saveProposal(row);
        }
    }
}
