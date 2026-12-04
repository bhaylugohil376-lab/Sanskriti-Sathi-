package com.sanskritisathi.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * Language selection followed by guest access.
 * Authentication remains optional and is requested only by account-backed actions.
 */
public class WelcomeActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SanskritiSathiPrefs";
    private static final String LANGUAGE_KEY = "selected_language";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedLanguage = prefs.getString(LANGUAGE_KEY, "");
        if (!savedLanguage.isEmpty()
                && !AppCompatDelegate.getApplicationLocales()
                        .toLanguageTags().equalsIgnoreCase(savedLanguage)) {
            AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(savedLanguage)
            );
        }

        setContentView(R.layout.activity_welcome);

        Button hindiButton = findViewById(R.id.hindiButton);
        Button englishButton = findViewById(R.id.englishButton);
        Button gujaratiButton = findViewById(R.id.gujaratiButton);
        Button sanskritButton = findViewById(R.id.sanskritButton);
        Button loginOptionButton = findViewById(R.id.loginOptionButton);
        Button guestOptionButton = findViewById(R.id.guestOptionButton);

        if (hindiButton != null) hindiButton.setOnClickListener(v -> selectLanguage("hi"));
        if (englishButton != null) englishButton.setOnClickListener(v -> selectLanguage("en"));
        if (gujaratiButton != null) gujaratiButton.setOnClickListener(v -> selectLanguage("gu"));
        if (sanskritButton != null) sanskritButton.setOnClickListener(v -> selectLanguage("sa"));

        if (loginOptionButton != null) {
            loginOptionButton.setOnClickListener(v ->
                    startActivity(new Intent(this, LoginActivity.class)));
        }
        if (guestOptionButton != null) {
            guestOptionButton.setOnClickListener(v -> openMain());
        }
    }

    private void selectLanguage(String language) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(LANGUAGE_KEY, language)
                .apply();

        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language)
        );
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
