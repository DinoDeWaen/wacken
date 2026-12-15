package be.wacken.planner.persistence;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface RoomConfirmedBandLinkDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long retain(RoomConfirmedBandLink link);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void save(RoomConfirmedBandLink link);

    @Query("SELECT * FROM confirmed_band_links WHERE festivalId=:festivalId AND sourceBandName=:sourceBandName AND targetBandName=:targetBandName AND status='PENDING' LIMIT 1")
    RoomConfirmedBandLink findPending(String festivalId, String sourceBandName, String targetBandName);

    @Query("SELECT * FROM confirmed_band_links WHERE festivalId=:festivalId AND sourceBandName=:sourceBandName AND status='CONFIRMED' LIMIT 1")
    RoomConfirmedBandLink findConfirmed(String festivalId, String sourceBandName);

    @Query("SELECT * FROM confirmed_band_links WHERE festivalId=:festivalId AND status='CONFIRMED' ORDER BY uploadedDisplayName")
    List<RoomConfirmedBandLink> findByFestival(String festivalId);

    @Query("SELECT * FROM confirmed_band_links WHERE status='CONFIRMED' ORDER BY festivalId,uploadedDisplayName")
    List<RoomConfirmedBandLink> findAllConfirmed();

    @Query("DELETE FROM confirmed_band_links WHERE festivalId=:festivalId")
    void deleteByFestival(String festivalId);
}
