package be.wacken.planner.persistence;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

@Entity(tableName = "personal_band_ratings", primaryKeys = {"userName", "bandName"})
public final class RoomPersonalBandRating {
    @NonNull public String userName;
    @NonNull public String bandName;
    public int value;
    @Nullable public String sourceFestivalId;
    @Nullable public String sourceFestivalName;
    @Nullable public String sourceEventId;
    @NonNull public String establishedAt;
    @NonNull @ColumnInfo(defaultValue="'LEGACY'") public String sourceKind="LEGACY";
    @ColumnInfo(defaultValue="0") public long revision;
    @Nullable public Long sourceAssessmentRevision;
    @Nullable public String opinionOperationId;
    @Nullable public String opinionRecordedAt;
    @Nullable public String bandId;
    public RoomPersonalBandRating(@NonNull String userName, @NonNull String bandName, int value,
                                  @NonNull String sourceFestivalId, @NonNull String sourceFestivalName,
                                  @NonNull String sourceEventId, @NonNull String establishedAt) {
        this.userName=userName;this.bandName=bandName;this.value=value;this.sourceFestivalId=sourceFestivalId;
        this.sourceFestivalName=sourceFestivalName;this.sourceEventId=sourceEventId;this.establishedAt=establishedAt;
    }
    public static RoomPersonalBandRating from(be.wacken.planner.domain.PersonalBandRating opinion,String bandId){
        var source=opinion.source();
        var row=new RoomPersonalBandRating(opinion.userName(),opinion.band().name(),opinion.rating().value(),
                source.festivalId().orElse(null),source.festivalName().orElse(null),source.eventId().orElse(null),opinion.establishedAt().toString());
        row.sourceKind=source.kind().name();row.revision=opinion.revision();row.bandId=bandId;
        row.sourceAssessmentRevision=source.assessmentRevision().isPresent()?source.assessmentRevision().getAsLong():null;
        row.opinionOperationId=source.operationId().orElse(null);row.opinionRecordedAt=source.recordedAt().map(java.time.Instant::toString).orElse(null);
        return row;
    }
    public be.wacken.planner.domain.PersonalBandRating domain(){
        var source=new be.wacken.planner.domain.OpinionSource(be.wacken.planner.domain.OpinionSource.Kind.valueOf(sourceKind),
                java.util.Optional.ofNullable(sourceFestivalId),java.util.Optional.ofNullable(sourceFestivalName),java.util.Optional.ofNullable(sourceEventId),
                sourceAssessmentRevision==null?java.util.OptionalLong.empty():java.util.OptionalLong.of(sourceAssessmentRevision),
                java.util.Optional.ofNullable(opinionOperationId),java.util.Optional.ofNullable(opinionRecordedAt).map(java.time.Instant::parse));
        return new be.wacken.planner.domain.PersonalBandRating(userName,new be.wacken.planner.domain.Band(bandName),
                be.wacken.planner.domain.Rating.of(value),source,java.time.Instant.parse(establishedAt),revision);
    }
}

