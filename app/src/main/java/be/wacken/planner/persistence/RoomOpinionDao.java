package be.wacken.planner.persistence;
import androidx.room.*;
import java.util.List;
@Dao
public interface RoomOpinionDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) void saveReference(RoomCanonicalBandReference reference);
    @Query("DELETE FROM canonical_band_references") void clearReferences();
    @Query("SELECT * FROM canonical_band_references WHERE bandId=:id") RoomCanonicalBandReference reference(String id);
    @Query("SELECT * FROM canonical_band_references WHERE bandName=:name") List<RoomCanonicalBandReference> referencesNamed(String name);
    @Query("SELECT * FROM canonical_band_references ORDER BY bandName,bandId") List<RoomCanonicalBandReference> references();
    @Insert long insertPending(RoomPendingOpinionOperation operation);
    @Update void updatePending(RoomPendingOpinionOperation operation);
    @Query("SELECT * FROM pending_opinion_operations WHERE operationId=:operation") RoomPendingOpinionOperation operation(String operation);
    @Query("SELECT * FROM pending_opinion_operations WHERE userName=:user AND bandId=:band AND state<>'RESOLVED' ORDER BY sequence DESC LIMIT 1")
    RoomPendingOpinionOperation latest(String user,String band);
    @Query("SELECT * FROM pending_opinion_operations WHERE userName=:user AND bandId=:band AND state='CONFLICT' ORDER BY sequence LIMIT 1")
    RoomPendingOpinionOperation conflict(String user,String band);
    @Query("SELECT * FROM pending_opinion_operations WHERE userName=:user ORDER BY sequence") List<RoomPendingOpinionOperation> operations(String user);
    @Query("SELECT * FROM pending_opinion_operations WHERE userName=:user AND predecessorId=:predecessor AND state='PENDING' AND expectedRevision IS NULL")
    List<RoomPendingOpinionOperation> successors(String user,String predecessor);
    @Query("SELECT c.* FROM pending_opinion_operations c WHERE c.userName=:user AND c.state='PENDING' AND c.expectedRevision IS NOT NULL AND NOT EXISTS(SELECT 1 FROM pending_opinion_operations p WHERE p.userName=c.userName AND p.bandId=c.bandId AND p.sequence<c.sequence AND p.state IN ('PENDING','CONFLICT')) ORDER BY c.sequence LIMIT 1")
    RoomPendingOpinionOperation next(String user);
    @Query("DELETE FROM personal_band_ratings WHERE userName=:user AND bandId=:band") void deleteAcceptedReference(String user,String band);
    @Query("SELECT * FROM personal_band_ratings WHERE userName=:user AND bandId=:band") List<RoomPersonalBandRating> accepted(String user,String band);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void saveProposal(RoomCachedOpinionProposal proposal);
    @Query("DELETE FROM cached_opinion_proposals WHERE userName=:user") void clearProposals(String user);
    @Query("SELECT * FROM cached_opinion_proposals WHERE userName=:user ORDER BY sourceOrder DESC,bandName,bandId") List<RoomCachedOpinionProposal> proposals(String user);
    @Insert long insertBatch(RoomOpinionReviewBatch batch);
    @Update void updateBatch(RoomOpinionReviewBatch batch);
    @Query("SELECT * FROM opinion_review_batches WHERE userName=:user AND state<>'RESOLVED' ORDER BY sequence DESC LIMIT 1") RoomOpinionReviewBatch activeBatch(String user);
    @Query("SELECT * FROM opinion_review_batches WHERE userName=:user ORDER BY sequence") List<RoomOpinionReviewBatch> batches(String user);
}
