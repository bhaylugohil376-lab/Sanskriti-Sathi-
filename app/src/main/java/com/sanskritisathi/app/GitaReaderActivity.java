package com.sanskritisathi.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.webkit.WebView;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class GitaReaderActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER_NUMBER = "gita_chapter_number";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita_reader);

        int chapterNumber = getIntent().getIntExtra(EXTRA_CHAPTER_NUMBER, 1);
        WebView chapterCover = findViewById(R.id.readerChapterCover);
        chapterCover.setBackgroundColor(Color.TRANSPARENT);
        chapterCover.setVerticalScrollBarEnabled(false);
        chapterCover.setHorizontalScrollBarEnabled(false);
        chapterCover.setOverScrollMode(View.OVER_SCROLL_NEVER);
        chapterCover.setContentDescription("श्रीमद्भगवद्गीता अध्याय " + chapterNumber + " का चित्र");
        chapterCover.loadUrl(String.format(java.util.Locale.ROOT,
                "file:///android_asset/gita_covers/chapter_%02d.svg", chapterNumber));

        TextView chapterNumberView = findViewById(R.id.readerChapterNumber);
        TextView chapterTitleView = findViewById(R.id.readerChapterTitle);
        TextView chapterSummaryView = findViewById(R.id.readerChapterSummary);
        TextView verseCountView = findViewById(R.id.readerVerseCount);
        LinearLayout versesContainer = findViewById(R.id.gitaVersesContainer);

        try {
            JSONObject book = new JSONObject(readAsset("gita_verses.json"));
            JSONArray chapters = book.getJSONArray("chapters");
            JSONObject selected = null;
            for (int i = 0; i < chapters.length(); i++) {
                JSONObject candidate = chapters.getJSONObject(i);
                if (candidate.getInt("chapter_number") == chapterNumber) {
                    selected = candidate;
                    break;
                }
            }

            if (selected == null) {
                Toast.makeText(this, "यह अध्याय उपलब्ध नहीं है।", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            chapterNumberView.setText("अध्याय " + chapterNumber);
            chapterTitleView.setText(selected.optString("name_sanskrit"));
            chapterSummaryView.setText(selected.optString("summary_hindi"));
            JSONArray verses = selected.getJSONArray("verses");
            verseCountView.setText(verses.length() + " श्लोक");

            LayoutInflater inflater = LayoutInflater.from(this);
            for (int i = 0; i < verses.length(); i++) {
                JSONObject verse = verses.getJSONObject(i);
                View verseView = inflater.inflate(R.layout.item_gita_verse, versesContainer, false);
                ((TextView) verseView.findViewById(R.id.verseReference))
                        .setText("श्लोक " + chapterNumber + "." + verse.getInt("verse_number"));
                ((TextView) verseView.findViewById(R.id.verseSanskrit))
                        .setText(verse.optString("sanskrit"));
                ((TextView) verseView.findViewById(R.id.verseTransliteration))
                        .setText(verse.optString("transliteration"));
                ((TextView) verseView.findViewById(R.id.verseHindiMeaning))
                        .setText("हिंदी अर्थ\\n" + verse.optString("translation_hindi"));
                ((TextView) verseView.findViewById(R.id.verseEnglishMeaning))
                        .setText("English meaning\\n" + verse.optString("translation_english"));
                versesContainer.addView(verseView);
            }
        } catch (Exception exception) {
            Toast.makeText(this, "गीता पाठ लोड नहीं हो पाया। कृपया ऐप अपडेट करें।", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private String readAsset(String fileName) throws Exception {
        StringBuilder content = new StringBuilder();
        try (InputStream input = getAssets().open(fileName);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) content.append(line);
        }
        return content.toString();
    }
}
