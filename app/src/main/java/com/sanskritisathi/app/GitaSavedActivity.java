package com.sanskritisathi.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Offline index of bookmarked verses and private notes. */
public class GitaSavedActivity extends AppCompatActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private LinearLayout list;
    private TextView status;
    private int language;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        language = getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE)
                .getInt("gita_language", 0);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(28));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);
        TextView title = text("Saved verses & notes", 25, true, 0xFF3B2117);
        root.addView(title);
        TextView subtitle = text("Your bookmarks and personal notes stay on this device.", 14, false, 0xFF765D4D);
        root.addView(subtitle);
        status = text("Loading saved verses…", 14, false, 0xFF765D4D);
        status.setPadding(0, dp(12), 0, dp(8));
        root.addView(status);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        setContentView(scroll);
        loadSaved();
    }

    private void loadSaved() {
        worker.execute(() -> {
            JSONArray all = new JSONArray();
            String error = null;
            try {
                for (int chapter = 1; chapter <= 18; chapter++) {
                    String assetName = String.format(java.util.Locale.ROOT,
                            "gita/chapter_%02d.json", chapter);
                    try (InputStream in = getAssets().open(assetName);
                         ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                        byte[] buffer = new byte[8192];
                        int count;
                        while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                        JSONArray chapterData = new JSONArray(out.toString(StandardCharsets.UTF_8.name()));
                        String validation = GitaContentValidator.validateChapter(chapterData, chapter);
                        if (validation != null) throw new IllegalStateException(validation);
                        for (int i = 0; i < chapterData.length(); i++) all.put(chapterData.getJSONObject(i));
                    }
                }
                String validation = GitaContentValidator.validate(all);
                if (validation != null) throw new IllegalStateException(validation);
            } catch (Exception e) { error = e.getMessage(); }
            JSONArray data = all;
            String failure = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (failure != null) {
                    status.setText("Gita data could not be loaded: " + failure);
                    return;
                }
                Map<String, ?> favorites = getSharedPreferences("GitaFavorites", MODE_PRIVATE).getAll();
                Map<String, ?> notes = getSharedPreferences("GitaNotes", MODE_PRIVATE).getAll();
                int count = 0;
                for (int i = 0; i < data.length(); i++) {
                    JSONObject verse = data.optJSONObject(i);
                    if (verse == null) continue;
                    int chapter = verse.optInt("chapter");
                    int number = verse.optInt("verse");
                    String key = "verse_" + chapter + "_" + number;
                    boolean favorite = Boolean.TRUE.equals(favorites.get(key));
                    Object noteValue = notes.get("note_" + chapter + "_" + number);
                    String note = noteValue == null ? "" : String.valueOf(noteValue).trim();
                    if (!favorite && note.isEmpty()) continue;
                    addCard(verse, favorite, note);
                    count++;
                }
                status.setText(count + " saved item" + (count == 1 ? "" : "s"));
                if (count == 0) status.setText("No saved verses yet. Open any verse and tap ☆ Save or Add / Edit Note.");
            });
        });
    }

    private void addCard(JSONObject verse, boolean favorite, String note) {
        int chapter = verse.optInt("chapter"), number = verse.optInt("verse");
        String key = language == 0 ? "sa" : language == 1 ? "hi" : language == 2 ? "en" : "gu";
        String body = verse.optString(key, "").trim();
        if (body.isEmpty()) body = "ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી.";
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(13), dp(15), dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), 0xFFEADCCB);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(9);
        list.addView(card, lp);
        card.addView(text((favorite ? "★  " : "") + "अध्याय " + chapter + " • श्लोक " + number,
                14, true, 0xFFD96B27));
        TextView excerpt = text(body, 15, false, 0xFF3B2117);
        card.addView(excerpt);
        if (!note.isEmpty()) {
            TextView noteView = text("नोट: " + note, 13, false, 0xFF765D4D);
            noteView.setPadding(0, dp(7), 0, 0);
            card.addView(noteView);
        }
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, GitaVerseReaderActivity.class);
            intent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapter);
            intent.putExtra(GitaVerseReaderActivity.EXTRA_VERSE_NUMBER, number);
            startActivity(intent);
        });
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(dp(4), 1f);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
