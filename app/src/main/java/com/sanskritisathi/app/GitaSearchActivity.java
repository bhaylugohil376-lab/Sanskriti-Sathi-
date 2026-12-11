package com.sanskritisathi.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Searches the complete offline 700-verse Gita corpus. */
public class GitaSearchActivity extends AppCompatActivity {
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final List<JSONObject> verses = new ArrayList<>();
    private LinearLayout results;
    private EditText query;
    private TextView status;
    private int language;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        language = Math.max(0, Math.min(3, getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE)
                .getInt("language_position", 0)));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(24));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);

        TextView back = text("‹  Back", 16, false);
        back.setId(R.id.gitaSearchBackButton);
        back.setPadding(0, 0, 0, dp(12));
        back.setOnClickListener(v -> finish());
        root.addView(back);
        TextView title = text(language == 2 ? "Search Bhagavad Gita"
                : language == 3 ? "ભગવદ્ ગીતા શોધો" : "भगवद्गीता खोजें", 24, true);
        root.addView(title);
        query = new EditText(this);
        query.setId(R.id.gitaSearchInput);
        query.setSingleLine(true);
        query.setHint(language == 2 ? "Search verse, word or chapter"
                : language == 3 ? "શ્લોક, શબ્દ અથવા અધ્યાય શોધો" : "श्लोक, शब्द या अध्याय खोजें");
        query.setTextSize(16);
        root.addView(query, new LinearLayout.LayoutParams(-1, dp(54)));
        status = text("700 श्लोक लोड हो रहे हैं…", 14, false);
        root.addView(status);
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        root.addView(results);
        setContentView(scroll);

        query.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s == null ? "" : s.toString());
            }
            @Override public void afterTextChanged(Editable e) { }
        });
        loadVerses();
    }

    private void loadVerses() {
        loader.execute(() -> {
            String error = null;
            try (InputStream input = getAssets().open("gita/gita_verses.json");
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                JSONArray data = new JSONArray(new String(output.toByteArray(), StandardCharsets.UTF_8));
                if (data.length() != 700) throw new IllegalStateException(
                        "Expected 700 verses, found " + data.length());
                for (int i = 0; i < data.length(); i++) verses.add(data.getJSONObject(i));
            } catch (Exception e) { error = e.getMessage(); }
            String failure = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (failure != null) status.setText("Gita search unavailable: " + failure);
                else {
                    status.setText("700 श्लोक तैयार");
                    filter(query.getText().toString());
                }
            });
        });
    }

    private void filter(String rawQuery) {
        if (results == null || verses.isEmpty()) return;
        String q = rawQuery.trim().toLowerCase(Locale.ROOT);
        results.removeAllViews();
        if (q.isEmpty()) {
            status.setText("श्लोक, शब्द या अध्याय लिखें");
            return;
        }
        String key = language == 0 ? "sa" : language == 1 ? "hi" : language == 2 ? "en" : "gu";
        int found = 0;
        for (JSONObject verse : verses) {
            int chapter = verse.optInt("chapter");
            int number = verse.optInt("verse");
            String selected = verse.optString(key, "");
            String haystack = (chapter + " " + number + " " + verse.optString("sa", "")
                    + " " + verse.optString("hi", "") + " " + verse.optString("en", "")
                    + " " + verse.optString("gu", "") + " " + selected)
                    .toLowerCase(Locale.ROOT);
            if (!haystack.contains(q)) continue;
            TextView card = text((language == 2 ? "Chapter " : language == 3 ? "અધ્યાય " : "अध्याय ") + chapter + " • " + (language == 2 ? "Verse " : language == 3 ? "શ્લોક " : "श्लोक ") + number
                    + "\n\n" + verse.optString("sa", "")
                    + "\n\n" + (selected.isEmpty() ? "इस भाषा का अनुवाद उपलब्ध नहीं है।" : selected), 15, false);
            card.setPadding(dp(14), dp(13), dp(14), dp(13));
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xFFFFFFFF);
            background.setCornerRadius(dp(14));
            background.setStroke(dp(1), 0xFFEADCCB);
            card.setBackground(background);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(8);
            results.addView(card, lp);
            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, GitaVerseReaderActivity.class);
                intent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapter);
                intent.putExtra(GitaVerseReaderActivity.EXTRA_VERSE_NUMBER, number);
                startActivity(intent);
            });
            found++;
            if (found >= 80) break;
        }
        status.setText(found + " results" + (found == 80 ? " (first 80 shown)" : ""));
    }

    private TextView text(String value, int size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(0xFF3B2117);
        view.setLineSpacing(dp(4), 1f);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        loader.shutdownNow();
        super.onDestroy();
    }
}
