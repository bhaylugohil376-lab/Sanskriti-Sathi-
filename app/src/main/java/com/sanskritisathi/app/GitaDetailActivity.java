package com.sanskritisathi.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GitaDetailActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER = "chapter";
    public static final String EXTRA_CHAPTER_NUMBER = "chapter_number";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_INTRODUCTION = "introduction";
    public static final String EXTRA_TEACHINGS = "teachings";
    public static final String EXTRA_EXPLANATION = "explanation";
    public static final String EXTRA_LANGUAGE = "gita_language";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita_detail);
        Intent source = getIntent();
        int language = Math.max(0, Math.min(3, source.getIntExtra(EXTRA_LANGUAGE, 0)));
        TextView chapter = findViewById(R.id.detailChapter);
        TextView title = findViewById(R.id.detailTitle);
        TextView introduction = findViewById(R.id.detailIntroduction);
        TextView teachings = findViewById(R.id.detailTeachings);
        TextView explanation = findViewById(R.id.detailExplanation);

        chapter.setText(safe(source.getStringExtra(EXTRA_CHAPTER)));
        title.setText(safe(source.getStringExtra(EXTRA_TITLE)));
        String introLabel = language == 2 ? "Chapter overview"
                : language == 3 ? "અધ્યાય પરિચય"
                : language == 0 ? "संस्कृत अध्याय नाम"
                : "अध्याय परिचय";
        introduction.setText(introLabel + "\n\n" + safe(source.getStringExtra(EXTRA_INTRODUCTION)));
        teachings.setVisibility(View.GONE);
        explanation.setVisibility(View.GONE);

        Button readVerses = findViewById(R.id.readGitaVersesButton);
        readVerses.setText(language == 2 ? "Read chapter verses"
                : language == 3 ? "આ અધ્યાયના શ્લોક વાંચો"
                : language == 0 ? "मूल संस्कृत श्लोक पढ़ें"
                : "इस अध्याय के श्लोक पढ़ें");
        readVerses.setOnClickListener(v -> {
            int number = source.getIntExtra(EXTRA_CHAPTER_NUMBER, 1);
            if (number < 1 || number > 18) number = 1;
            getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE).edit()
                    .putInt("language_position", language).apply();
            Intent reader = new Intent(this, GitaVerseReaderActivity.class);
            reader.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, number);
            startActivity(reader);
        });
    }

    private String safe(String value) { return value == null ? "" : value; }
}
