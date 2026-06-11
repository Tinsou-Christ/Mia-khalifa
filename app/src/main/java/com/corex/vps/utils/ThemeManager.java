package com.corex.vps.utils;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {
    public static final int LIGHT = 0, DARK = 1, AMOLED = 2, SYSTEM = 3;
    private static final String PREF = "corex_theme", KEY = "mode";

    public static void applySavedTheme(Context ctx) { apply(getMode(ctx)); }

    public static void setMode(Context ctx, int mode) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY, mode).apply();
        apply(mode);
    }
    public static int getMode(Context ctx) {
        return ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY, SYSTEM);
    }
    private static void apply(int mode) {
        switch (mode) {
            case LIGHT: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); break;
            case DARK: case AMOLED: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES); break;
            default: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }
}