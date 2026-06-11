package com.corex.vps.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface ServerProfileDao {
    @Query("SELECT * FROM server_profiles ORDER BY name")
    LiveData<List<ServerProfile>> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE) long insert(ServerProfile p);
    @Update void update(ServerProfile p);
    @Delete void delete(ServerProfile p);
}