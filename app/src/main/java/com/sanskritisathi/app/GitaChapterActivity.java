package com.sanskritisathi.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Chapter index backed by the offline 700-verse scripture asset. */
public class GitaChapterActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER = "gita_chapter";
    public static final String EXTRA_LANGUAGE = "gita_language";

    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final List<JSONObject> chapterVerses = new ArrayList<>();
    private LinearLayout verseList;
    private EditText search;
    private Spinner language;
    private TextView status;
    private int chapterNumber = 1;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        chapterNumber = getIntent().getIntExtra(EXTRA_CHAPTER, 1);
        if (chapterNumber < 1 || chapterNumber > GitaCatalog.CHAPTERS.size()) chapterNumber = 1;
        buildUi();
        loadChapter();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);

        GitaChapter chapter = GitaCatalog.CHAPTERS.get(chapterNumber - 1);
        TextView title = text("अध्याय " + chapter.number + "  •  " + chapter.sanskritName, 23, true, 0xFFD96B27);
        root.addView(title);
        root.addView(text(chapter.name, 16, true, 0xFF3B2117));
        int savedLanguage = getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE)
                .getInt("gita_language", 0);
        String chapterSummary = savedLanguage == 1 ? chapter.summaryHi
                : savedLanguage == 2 ? chapter.summaryEn
                : savedLanguage == 3 ? chapter.summaryGu : "मूल संस्कृत अध्याय का पाठ";
        root.addView(text(chapterSummary, 15, false, 0xFF59483F));
        root.addView(text(chapter.verseCount + " श्लोक", 13, true, 0xFF8A6B58));

        language = new Spinner(this);
        language.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"संस्कृत", "हिन्दी", "English", "ગુજરાતી"}));
        int saved = savedLanguage;
        language.setSelection(Math.max(0, Math.min(3, saved)), false);
        root.addView(language, new LinearLayout.LayoutParams(-1, dp(48)));
        language.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE).edit().putInt("gita_language", pos).apply();
                renderVerses(search == null ? "" : search.getText().toString());
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });

        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("श्लोक खोजें / Search verses");
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(50)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { renderVerses(s.toString()); }
            @Override public void afterTextChanged(Editable e) { }
        });

        status = text("श्लोक लोड हो रहे हैं…", 14, false, 0xFF6D5548);
        root.addView(status);
        verseList = new LinearLayout(this);
        verseList.setOrientation(LinearLayout.VERTICAL);
        root.addView(verseList);
        setContentView(scroll);
    }

    private void loadChapter() {
        loader.execute(() -> {
            ArrayList<JSONObject> found = new ArrayList<>();
            String error = null;
            try (InputStream in = getAssets().open("gita/gita_verses.json");
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[16384];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                JSONArray all = new JSONArray(out.toString(StandardCharsets.UTF_8.name()));
                String validation = GitaContentValidator.validate(all);
                if (validation != null) throw new IllegalStateException(validation);
                for (int i = 0; i < all.length(); i++) {
                    JSONObject item = all.getJSONObject(i);
                    if (item.optInt("chapter") == chapterNumber) found.add(item);
                }
            } catch (Exception e) { error = e.getMessage(); }
            final String failure = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                chapterVerses.clear();
                chapterVerses.addAll(found);
                if (failure != null) status.setText("Dataset load failed: " + failure);
                else status.setText(found.size() + " / " + GitaCatalog.CHAPTERS.get(chapterNumber - 1).verseCount + " श्लोक");
                renderVerses("");
            });
        });
    }

    private void renderVerses(String query) {
        if (verseList == null) return;
        verseList.removeAllViews();
        int lang = language == null ? 0 : language.getSelectedItemPosition();
        String key = lang == 0 ? "sa" : lang == 1 ? "hi" : lang == 2 ? "en" : "gu";
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        int shown = 0;
        for (JSONObject verse : chapterVerses) {
            String body = verse.optString(key, "");
            String number = String.valueOf(verse.optInt("verse"));
            if (!q.isEmpty() && !number.contains(q) && !body.toLowerCase(java.util.Locale.ROOT).contains(q)
                    && !verse.optString("sa", "").toLowerCase(java.util.Locale.ROOT).contains(q)) continue;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFFFFF);
            bg.setCornerRadius(dp(14));
            bg.setStroke(dp(1), 0xFFEADCCB);
            card.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(8);
            verseList.addView(card, lp);
            card.addView(text("श्लोक " + number, 15, true, 0xFFD96B27));
            String preview = body.trim();
            if (preview.isEmpty()) preview = lang == 3
                    ? "આ શ્લોકનો ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી."
                    : "Translation unavailable";
            if (preview.length() > 220) preview = preview.substring(0, 217) + "…";
            card.addView(text(preview, 15, false, 0xFF3B2117));
            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, GitaVerseReaderActivity.class);
                intent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapterNumber);
                intent.putExtra(GitaVerseReaderActivity.EXTRA_VERSE_NUMBER, verse.optInt("verse"));
                startActivity(intent);
            });
            shown++;
        }
        if (shown == 0 && chapterVerses.size() > 0) status.setText("कोई श्लोक नहीं मिला / No verses found");
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setLineSpacing(dp(4), 1f);
        return view;
    }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onDestroy() {
        loader.shutdownNow();
        super.onDestroy();
    }
}