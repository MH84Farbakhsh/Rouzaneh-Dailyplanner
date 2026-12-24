package com.rouzaneh.dailyplanner;


import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeManager {

    private static final String PREFERENCES_NAME = "daily_planner_settings";
    private static final String KEY_DARK_MODE = "dark_mode";

    private ThemeManager() {
        // کلاس کمکی است و نمونه‌سازی نمی‌شود.
    }

    public static boolean isDarkMode(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREFERENCES_NAME,
                Context.MODE_PRIVATE
        );

        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    public static void applySavedTheme(Context context) {
        AppCompatDelegate.setDefaultNightMode(
                isDarkMode(context)
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public static boolean toggleTheme(Context context) {
        boolean newDarkMode = !isDarkMode(context);

        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DARK_MODE, newDarkMode)
                .apply();

        AppCompatDelegate.setDefaultNightMode(
                newDarkMode
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        return newDarkMode;
    }
}