package com.sanskritisathi.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GitaFavoritesActivity extends AppCompatActivity {
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private LinearLayout root;
    private TextView status;
    private int languagePosition;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        languagePosition = getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE)
                .getInt("language_position", 0);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFFFFDF7);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        scroll.addView(root);

        TextView back = new TextView(this);
        back.setText("‹   Back");
        back.setTextSize(18);
        back.setTextColor(0xFF3B2117);
        back.setPadding(dp(8), dp(10), dp(8), dp(10));
        back.setOnClickListener(v -> finish());
        root.addView(back);

        TextView title = new TextView(this);
        title.setId(R.id.gitaFavoritesTitle);
        title.setText(languagePosition == 2 ? "★ Favorites & Notes"
                : languagePosition == 3 ? "★ મનપસંદ શ્લોક અને નોંધો"
                : "★ पसंदीदा श्लोक और नोट्स");
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFFE87516);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(8), dp(12), dp(8), dp(18));
        root.addView(title);

        status = new TextView(this);
        status.setText("Loading saved verses…");
        status.setTextSize(14);
        status.setTextColor(0xFF78665A);
        root.addView(status);
        setContentView(scroll);
        loadSaved();
    }

    private void loadSaved() {
        loader.execute(() -> {
            JSONArray data = new JSONArray();
            String failure = null;
            try (InputStream input = getAssets().open("gita/gita_verses.json");
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                data = new JSONArray(new String(output.toByteArray(), StandardCharsets.UTF_8));
            } catch (Exception e) { failure = e.getMessage(); }
            JSONArray loaded = data;
            String error = failure;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (error != null) {
                    status.setText("Saved verses could not be loaded: " + error);
                    return;
                }
                String key = languagePosition == 0 ? "sa"
                        : languagePosition == 1 ? "hi"
                        : languagePosition == 2 ? "en" : "gu";
                int added = 0;
                for (int i = 0; i < loaded.length(); i++) {
                    JSONObject verse = loaded.optJSONObject(i);
                    if (verse == null) continue;
                    int chapter = verse.optInt("chapter");
                    int number = verse.optInt("verse");
                    boolean favorite = getSharedPreferences("GitaFavorites", MODE_PRIVATE)
                            .getBoolean("verse_" + chapter + "_" + number, false);
                    String note = getSharedPreferences("GitaNotes", MODE_PRIVATE)
                            .getString("note_" + chapter + "_" + number, "").trim();
                    if (!favorite && note.isEmpty()) continue;
                    addCard(verse, key, favorite, note);
                    added++;
                }
                status.setText(added + (languagePosition == 2 ? " saved items" : " સંગ્રહિત / सहेजे गए"));
                if (added == 0) {
                    status.setText(languagePosition == 2
                            ? "No saved verses or notes yet. Save a verse or add a note in the reader."
                            : "अभी कोई पसंदीदा श्लोक या नोट नहीं है। Reader में ☆ Save दबाएँ या नोट जोड़ें।");
                }
            });
        });
    }

    private void addCard(JSONObject verse, String translationKey, boolean favorite, String note) {
        int chapter = verse.optInt("chapter");
        int number = verse.optInt("verse");
        String translation = verse.optString(translationKey, "").trim();
        if (translation.isEmpty()) translation = translationKey.equals("gu")
                ? "આ શ્લોકનો ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી."
                : "इस भाषा का अनुवाद उपलब्ध नहीं है।";
        StringBuilder content = new StringBuilder();
        content.append(favorite ? "★  " : "")
                .append(languagePosition == 2 ? "Chapter " : languagePosition == 3 ? "અધ્યાય " : "अध्याय ")
                .append(chapter).append(" • ")
                .append(languagePosition == 2 ? "Verse " : languagePosition == 3 ? "શ્લોક " : "श्लोक ")
                .append(number).append("\n\n")
                .append(verse.optString("sa", "")).append("\n\n").append(translation);
        if (!note.isEmpty()) content.append("\n\n").append("📝 ").append(note);

        TextView card = new TextView(this);
        card.setText(content.toString());
        card.setTextSize(16);
        card.setTextColor(0xFF3B2117);
        card.setLineSpacing(dp(4), 1f);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFFFFFFFF);
        background.setCornerRadius(dp(14));
        background.setStroke(dp(1), 0xFFEADCCB);
        card.setBackground(background);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        root.addView(card, params);
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, GitaVerseReaderActivity.class);
            intent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapter);
            intent.putExtra(GitaVerseReaderActivity.EXTRA_VERSE_NUMBER, number);
            startActivity(intent);
        });
    }

    @Override protected void onDestroy() {
        loader.shutdownNow();
        super.onDestroy();
    }
}
