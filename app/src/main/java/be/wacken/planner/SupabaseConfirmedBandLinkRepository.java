package be.wacken.planner;

import be.wacken.planner.application.ConfirmedBandLink;
import be.wacken.planner.application.ConfirmedBandLinkCommand;
import be.wacken.planner.application.ConfirmedBandLinkRepository;
import be.wacken.planner.persistence.RoomConfirmedBandLink;
import be.wacken.planner.persistence.RoomConfirmedBandLinkDao;
import be.wacken.planner.persistence.RoomFestivalLineupEntry;
import be.wacken.planner.persistence.RoomFestivalLineupEntryDao;
import be.wacken.planner.persistence.WackenDatabase;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Coordinates retryable local intent, the atomic server operation, and acknowledged Room state. */
final class SupabaseConfirmedBandLinkRepository implements ConfirmedBandLinkRepository {
    private final SupabaseMasterDataClient client;
    private final WackenDatabase database;
    private final RoomConfirmedBandLinkDao links;
    private final RoomFestivalLineupEntryDao lineups;

    SupabaseConfirmedBandLinkRepository(SupabaseMasterDataClient client, WackenDatabase database) {
        this.client=client;
        this.database=database;
        this.links=database.confirmedBandLinks();
        this.lineups=database.festivalLineups();
    }

    @Override public Optional<ConfirmedBandLinkCommand> pending(String festivalId, String sourceBandName,
                                                                  String targetBandName) {
        RoomConfirmedBandLink row=links.findPending(festivalId,sourceBandName,targetBandName);
        return row==null?Optional.empty():Optional.of(command(row));
    }

    @Override public ConfirmedBandLink confirm(ConfirmedBandLinkCommand command) {
        RoomConfirmedBandLink confirmed=links.findConfirmed(command.festivalId(),command.sourceBandName());
        if(confirmed!=null) {
            if(!confirmed.targetBandName.equals(command.targetBandName()))
                throw new SupabaseSyncException("This imported spelling is already linked to a different band.",null);
            return domain(confirmed);
        }
        RoomConfirmedBandLink pending=new RoomConfirmedBandLink(command.operationId().toString(),command.festivalId(),
                command.sourceBandName(),command.uploadedDisplayName(),command.targetBandName(),"PENDING","");
        if(links.retain(pending)<0) {
            RoomConfirmedBandLink retained=links.findPending(command.festivalId(),command.sourceBandName(),command.targetBandName());
            if(retained==null||!retained.operationId.equals(command.operationId().toString()))
                throw new SupabaseSyncException("A different link request is still pending. Refresh and retry that request first.",null);
        }

        final ConfirmedBandLink remote;
        try {
            remote=client.confirmFestivalBandLink(command);
        } catch(IOException error) {
            throw new SupabaseSyncException("Link is not yet confirmed. The request was retained so retry can safely finish it.",error);
        }
        if(!matches(command,remote))
            throw new SupabaseSyncException("The server returned a different link result. The request remains retained for review.",null);

        RoomConfirmedBandLink acknowledged=new RoomConfirmedBandLink(remote.operationId().toString(),remote.festivalId(),
                remote.sourceBandName(),remote.uploadedDisplayName(),remote.targetBandName(),"CONFIRMED",remote.confirmedAt().toString());
        database.runInTransaction(()->{
            RoomFestivalLineupEntry source=lineups.findByFestival(command.festivalId()).stream()
                    .filter(row->row.bandName.equals(command.sourceBandName())
                            &&row.uploadedDisplayName.equals(command.uploadedDisplayName()))
                    .findFirst().orElse(null);
            RoomFestivalLineupEntry target=lineups.findByFestival(command.festivalId()).stream()
                    .filter(row->row.bandName.equals(command.targetBandName()))
                    .findFirst().orElse(null);
            if(source==null&&target==null)
                throw new IllegalStateException("Refresh the festival lineup before confirming this link.");
            if(source!=null&&target!=null)
                throw new IllegalStateException("Both imported and canonical bands are in the local lineup. Refresh before confirming this link.");
            if(target==null) {
                lineups.deleteEntry(command.festivalId(),command.sourceBandName());
                lineups.saveAll(List.of(new RoomFestivalLineupEntry(command.festivalId(),command.targetBandName(),command.uploadedDisplayName())));
            }
            links.save(acknowledged);
        });
        return remote;
    }

    @Override public List<ConfirmedBandLink> findByFestival(String festivalId) {
        return links.findByFestival(festivalId).stream().map(SupabaseConfirmedBandLinkRepository::domain).toList();
    }

    void syncFromSource() {
        try {
            List<ConfirmedBandLink> remote=client.confirmedBandLinks();
            database.runInTransaction(()->remote.forEach(link->links.save(new RoomConfirmedBandLink(link.operationId().toString(),
                    link.festivalId(),link.sourceBandName(),link.uploadedDisplayName(),link.targetBandName(),"CONFIRMED",link.confirmedAt().toString()))));
        } catch(IOException error) {
            throw new SupabaseSyncException("Confirmed band links could not be refreshed. Cached links were kept.",error);
        }
    }

    private static ConfirmedBandLinkCommand command(RoomConfirmedBandLink row) {
        return new ConfirmedBandLinkCommand(UUID.fromString(row.operationId),row.festivalId,row.sourceBandName,
                row.uploadedDisplayName,row.targetBandName);
    }

    private static ConfirmedBandLink domain(RoomConfirmedBandLink row) {
        return new ConfirmedBandLink(UUID.fromString(row.operationId),row.festivalId,row.sourceBandName,
                row.uploadedDisplayName,row.targetBandName,Instant.parse(row.confirmedAt));
    }

    private static boolean matches(ConfirmedBandLinkCommand command,ConfirmedBandLink link) {
        return link.operationId().equals(command.operationId())&&link.festivalId().equals(command.festivalId())
                &&link.sourceBandName().equals(command.sourceBandName())
                &&link.uploadedDisplayName().equals(command.uploadedDisplayName())
                &&link.targetBandName().equals(command.targetBandName());
    }
}
