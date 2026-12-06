package be.wacken.planner.persistence;
import androidx.annotation.*;
import androidx.room.*;
@Entity(tableName="pending_opinion_operations",indices={@Index(value={"operationId"},unique=true),@Index(value={"userName","bandId"})})
public final class RoomPendingOpinionOperation {
    @PrimaryKey(autoGenerate=true) public long sequence;
    @NonNull public String operationId="";
    @NonNull public String userName="";
    @NonNull public String bandId="";
    @NonNull public String bandName="";
    public int value;
    @NonNull public String recordedAt="";
    @Nullable public Long expectedRevision;
    @Nullable public String predecessorId;
    public boolean attempted;
    @NonNull public String state="PENDING";
    @Nullable public Long appliedRevision;
    @Nullable public String conflictReason;
}
