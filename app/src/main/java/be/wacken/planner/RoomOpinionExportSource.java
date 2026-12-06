package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.persistence.*;
import java.util.*;
import java.util.function.Supplier;

/** Own cached reporting facts; actor-checked stores fence the surrounding Room transaction. */
final class RoomOpinionExportSource implements OpinionExportSource {
    private final WackenDatabase database;
    private final RoomOpinionEditingStore editing;
    private final OpinionReviewJournal journal;
    RoomOpinionExportSource(WackenDatabase database,Supplier<String> actor){this.database=Objects.requireNonNull(database);editing=new RoomOpinionEditingStore(database,actor);journal=new OpinionReviewJournal(new RoomOpinionReviewStorage(database,actor),actor);}
    @Override public Snapshot readOwn(String member){return database.runInTransaction(()->{
        var catalog=editing.catalog(member);
        var accepted=database.ratingStates().currentByUser(member).stream().map(row->new Accepted(row.domain(),Optional.ofNullable(row.bandId).filter(id->!id.isBlank()))).toList();
        var proposals=journal.exportProposals(member);var operations=editing.operations(member);
        return new Snapshot(catalog,accepted,operations,proposals);
    });}
}
