package com.sanskritisathi.app;

import android.graphics.Typeface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class GitaVerseActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER = "gita_chapter";
    private final ArrayList<JSONObject> verses = new ArrayList<>();
    private LinearLayout verseContainer;
    private Spinner chapterSpinner;
    private String language = "en";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        language = LanguageManager.getSavedLanguage(this);
        buildLayout();
        loadDataset();
        int requested = Math.max(1, Math.min(18, getIntent().getIntExtra(EXTRA_CHAPTER, 1)));
        chapterSpinner.setSelection(requested - 1);
        renderChapter(requested);
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.setBackgroundColor(Color.rgb(255, 253, 247));

        TextView heading = new TextView(this);
        heading.setText("hi".equals(language) ? "श्रीमद्भगवद्गीता — 700 श्लोक"
                : "gu".equals(language) ? "શ્રીમદ્ ભગવદ્ ગીતા — 700 શ્લોક"
                : "Shrimad Bhagavad Gita — 700 Verses");
        heading.setTextSize(22);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(Color.rgb(180, 75, 20));
        root.addView(heading);

        Button languageButton = new Button(this);
        languageButton.setText("hi".equals(language) ? "भाषा बदलें"
                : "gu".equals(language) ? "ભાષા બદલો" : "Change language");
        languageButton.setAllCaps(false);
        languageButton.setOnClickListener(v -> LanguageManager.showLanguageDialog(this));
        root.addView(languageButton);

        chapterSpinner = new Spinner(this);
        String[] chapters = new String[18];
        for (int i = 0; i < 18; i++) {
            chapters[i] = ("hi".equals(language) ? "अध्याय " : "gu".equals(language) ? "અધ્યાય " : "Chapter ") + (i + 1);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, chapters);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        chapterSpinner.setAdapter(adapter);

        ScrollView scroll = new ScrollView(this);
        verseContainer = new LinearLayout(this);
        verseContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(verseContainer);
        root.addView(chapterSpinner);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        chapterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                renderChapter(position + 1);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void loadDataset() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getAssets().open("gita_verses.json"), StandardCharsets.UTF_8))) {
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) json.append(line);
            JSONArray rows = new JSONObject(json.toString()).getJSONArray("verses");
            if (rows.length() != 700) throw new IllegalStateException("Expected 700 verses, found " + rows.length());
            for (int i = 0; i < rows.length(); i++) verses.add(rows.getJSONObject(i));
        } catch (Exception e) {
            TextView error = new TextView(this);
            error.setText("hi".equals(language) ? "गीता सामग्री लोड नहीं हो सकी। ऐप अपडेट करें।"
                    : "gu".equals(language) ? "ગીતા સામગ્રી લોડ થઈ શકી નથી. એપ અપડેટ કરો."
                    : "Gita content could not be loaded. Please update the app.");
            verseContainer.addView(error);
        }
    }

    private void renderChapter(int chapter) {
        if (verseContainer == null) return;
        verseContainer.removeAllViews();
        int count = 0;
        for (JSONObject verse : verses) {
            if (verse.optInt("chapter") != chapter) continue;
            count++;
            int number = verse.optInt("verse");
            addText(("hi".equals(language) ? "श्लोक " : "gu".equals(language) ? "શ્લોક " : "Verse ") + number,
                    17, true, Color.rgb(180, 75, 20), 18);
            addText(verse.optString("sanskrit"), 20, true, Color.rgb(55, 35, 25), 8);
            String translation = "hi".equals(language) ? verse.optString("hindi")
                    : "gu".equals(language) ? verse.optString("gujarati")
                    : verse.optString("english");
            String label = "hi".equals(language) ? "हिंदी अर्थ"
                    : "gu".equals(language) ? "ગુજરાતી અર્થ" : "Meaning";
            if (translation == null || translation.trim().isEmpty()) {
                translation = "hi".equals(language)
                        ? "इस श्लोक का गुजराती अनुवाद अभी उपलब्ध नहीं है।"
                        : "gu".equals(language)
                        ? "આ શ્લોકનો ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી."
                        : "Gujarati translation is not available yet.";
            }
            addText(label, 15, true, Color.DKGRAY, 4);
            addText(translation, 16, false, Color.BLACK, 12);
            View divider = new View(this);
            divider.setBackgroundColor(Color.LTGRAY);
            verseContainer.addView(divider, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        }
        if (count == 0) addText("No verses found for this chapter.", 16, false, Color.BLACK, 8);
    }

    private void addText(String value, int size, boolean bold, int color, int topMargin) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) text.setTypeface(null, Typeface.BOLD);
        text.setLineSpacing(dp(3), 1f);
        text.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMargin);
        verseContainer.addView(text, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
