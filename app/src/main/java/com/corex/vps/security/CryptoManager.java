package com.corex.vps.security;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class CryptoManager {
    private static final String FILE = "corex_secure_prefs";
    private final SharedPreferences prefs;

    public CryptoManager(Context ctx) {
        try {
            MasterKey key = new MasterKey.Builder(ctx)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            prefs = EncryptedSharedPreferences.create(
                    ctx, FILE, key,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException | IOException e) {
            throw new RuntimeException("Failed to init secure storage", e);
        }
    }

    public void putString(String k, String v) { prefs.edit().putString(k, v).apply(); }
    public String getString(String k, String def) { return prefs.getString(k, def); }
    public void remove(String k) { prefs.edit().remove(k).apply(); }
}