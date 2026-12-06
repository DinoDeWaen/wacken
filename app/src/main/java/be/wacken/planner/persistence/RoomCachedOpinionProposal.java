package be.wacken.planner.persistence;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName="cached_opinion_proposals",primaryKeys={"userName","proposalId"})
public final class RoomCachedOpinionProposal {
    @NonNull public String userName="";
    @NonNull public String proposalId="";
    @NonNull public String bandId="";
    @NonNull public String bandName="";
    public long sourceOrder;
    @NonNull public String payloadJson="";
}
