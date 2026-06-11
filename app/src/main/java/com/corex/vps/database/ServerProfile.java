package com.corex.vps.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "server_profiles")
public class ServerProfile {
    @PrimaryKey(autoGenerate = true) public int id;
    @NonNull public String name = "";
    @NonNull public String host = "";
    public int port = 22;
    @NonNull public String username = "root";
    // Credentials are stored encrypted via CryptoManager, referenced by this key:
    public String credentialKey;
}