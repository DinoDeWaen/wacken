package be.wacken.planner.persistence;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName="canonical_band_references",indices={@Index("bandName")})
public final class RoomCanonicalBandReference {
    @PrimaryKey @NonNull public String bandId;
    @NonNull public String bandName;
    public RoomCanonicalBandReference(String bandId,String bandName){this.bandId=bandId;this.bandName=bandName;}
}
