package be.wacken.planner.persistence;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;

@Entity(tableName = "confirmed_band_links", primaryKeys = {"operationId"}, indices = {
        @Index(value = {"festivalId", "sourceBandName"}, unique = true),
        @Index(value = {"festivalId", "status"})
})
public final class RoomConfirmedBandLink {
    @NonNull public String operationId;
    @NonNull public String festivalId;
    @NonNull public String sourceBandName;
    @NonNull public String uploadedDisplayName;
    @NonNull public String targetBandName;
    @NonNull public String status;
    @NonNull public String confirmedAt;

    public RoomConfirmedBandLink(@NonNull String operationId, @NonNull String festivalId,
                                 @NonNull String sourceBandName, @NonNull String uploadedDisplayName,
                                 @NonNull String targetBandName, @NonNull String status,
                                 @NonNull String confirmedAt) {
        this.operationId=operationId;
        this.festivalId=festivalId;
        this.sourceBandName=sourceBandName;
        this.uploadedDisplayName=uploadedDisplayName;
        this.targetBandName=targetBandName;
        this.status=status;
        this.confirmedAt=confirmedAt;
    }
}
