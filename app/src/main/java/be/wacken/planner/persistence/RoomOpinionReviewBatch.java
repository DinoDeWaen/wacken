package be.wacken.planner.persistence;
import androidx.annotation.*;
import androidx.room.*;
@Entity(tableName="opinion_review_batches",indices={@Index(value={"operationId"},unique=true),@Index(value={"userName","state"})})
public final class RoomOpinionReviewBatch {
    @PrimaryKey(autoGenerate=true) public long sequence;
    @NonNull public String operationId="";
    @NonNull public String userName="";
    @NonNull public String requestJson="";
    @NonNull public String snapshotJson="";
    @Nullable public String responseJson;
    @NonNull public String state="UNCERTAIN";
    @NonNull public String createdAt="";
}
