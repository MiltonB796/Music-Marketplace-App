package com.example.musicmarketplaceapp;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.appbar.MaterialToolbar;

public class ThemeUtils {
    private static final String PREFS = "theme_prefs";
    private static final String KEY_NIGHT = "night";

    public static void applySavedTheme(Context ctx) {
        boolean night = isNight(ctx);
        AppCompatDelegate.setDefaultNightMode(
                night ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public static void toggleTheme(Activity act) {
        boolean night = !isNight(act);
        saveNight(act, night);
        AppCompatDelegate.setDefaultNightMode(
                night ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public static void syncToggleIcon(Activity act, MaterialToolbar toolbar,
                                      @DrawableRes int sun, @DrawableRes int moon) {
        toolbar.getMenu().findItem(R.id.action_toggle_theme)
                .setIcon(isNight(act) ? sun : moon);
    }

    private static boolean isNight(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_NIGHT, false);
    }

    private static void saveNight(Context ctx, boolean night) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_NIGHT, night).apply();
    }
}
