package com.corex.vps.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface PromptDao {
    @Query("SELECT * FROM prompts ORDER BY favorite DESC, title")
    LiveData<List<PromptEntity>> getAll();
    @Query("SELECT * FROM prompts WHERE category = :cat")
    LiveData<List<PromptEntity>> byCategory(String cat);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void insert(PromptEntity p);
    @Delete void delete(PromptEntity p);
}