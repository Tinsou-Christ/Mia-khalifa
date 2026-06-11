package com.corex.vps.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "prompts")
public class PromptEntity {
    @PrimaryKey @NonNull public String id = "";
    public String title, body, category;
    public boolean favorite;
}