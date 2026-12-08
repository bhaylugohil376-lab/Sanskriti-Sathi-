package com.sanskritisathi.app;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GitaChapterActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER = "gita_chapter";
    public static final String EXTRA_LANGUAGE = "gita_language";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int number = getIntent().getIntExtra(EXTRA_CHAPTER, 1);
        if (number < 1 || number > GitaCatalog.CHAPTERS.size()) number = 1;
        GitaChapter chapter = GitaCatalog.CHAPTERS.get(number - 1);
        int language = getIntent().getIntExtra(EXTRA_LANGUAGE, 0);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(28));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);

        TextView title = text("अध्याय " + chapter.number, 25, true, 0xFFD96B27);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        root.addView(text(chapter.sanskritName, 20, true, 0xFF3B2117));
        root.addView(text(chapter.name, 16, true, 0xFF6D5548));
        root.addView(text(chapter.verseCount + " श्लोक", 14, true, 0xFF8A6B58));

        String summary = language == 1 ? chapter.summaryEn
                : language == 2 ? chapter.summaryGu : chapter.summaryHi;
        root.addView(text(language == 1 ? "Chapter overview" : language == 2 ? "અધ્યાયનો પરિચય" : "अध्याय परिचय",
                17, true, 0xFFD96B27));
        root.addView(text(summary, 16, false, 0xFF3B2117));
        root.addView(text(language == 1
                ? "Verse-by-verse content is being connected to the verified multilingual scripture dataset."
                : language == 2
                ? "શ્લોકવાર મૂળ પાઠ અને અનુવાદ ચકાસેલ ડેટાસેટ સાથે જોડાઈ રહ્યા છે."
                : "श्लोकवार मूल पाठ और चार भाषाओं की सामग्री सत्यापित मूल डेटासेट से जोड़ी जा रही है।",
                14, false, 0xFF6D5548));
        setContentView(scroll);
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        view.setPadding(0, dp(8), 0, dp(8));
        view.setLineSpacing(dp(5), 1f);
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
