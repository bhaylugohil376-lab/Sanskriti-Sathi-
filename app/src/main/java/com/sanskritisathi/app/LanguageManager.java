package com.sanskritisathi.app;

import android.app.Activity;
import android.content.SharedPreferences;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/** Centralized persisted app-language selection. */
public final class LanguageManager {
    private static final String PREFS_NAME = "SanskritiSathiPrefs";
    private static final String LANGUAGE_KEY = "selected_language";
    private static final String[] TAGS = {"hi", "en", "gu"};

    private LanguageManager() { }

    public static void setLanguage(Activity activity, String languageTag) {
        if (!"hi".equals(languageTag) && !"en".equals(languageTag) && !"gu".equals(languageTag)) {
            throw new IllegalArgumentException("Unsupported app language: " + languageTag);
        }
        activity.getSharedPreferences(PREFS_NAME, Activity.MODE_PRIVATE)
                .edit().putString(LANGUAGE_KEY, languageTag).apply();
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
    }

    public static String getSavedLanguage(Activity activity) {
        return activity.getSharedPreferences(PREFS_NAME, Activity.MODE_PRIVATE)
                .getString(LANGUAGE_KEY, "en");
    }

    public static void showLanguageDialog(Activity activity) {
        String[] labels = {
                activity.getString(R.string.language_hindi),
                activity.getString(R.string.language_english),
                activity.getString(R.string.language_gujarati)
        };
        String current = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        if (current == null || current.isEmpty()) current = getSavedLanguage(activity);
        int checked = "hi".equalsIgnoreCase(current) ? 0
                : "gu".equalsIgnoreCase(current) ? 2 : 1;

        new AlertDialog.Builder(activity)
                .setTitle(R.string.select_language)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    setLanguage(activity, TAGS[which]);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
