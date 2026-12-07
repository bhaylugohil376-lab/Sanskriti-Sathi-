package com.sanskritisathi.app;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class GitaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CHAPTER = "chapter";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_INTRODUCTION = "introduction";
    public static final String EXTRA_TEACHINGS = "teachings";
    public static final String EXTRA_EXPLANATION = "explanation";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita_detail);

        TextView chapter = findViewById(R.id.detailChapter);
        TextView title = findViewById(R.id.detailTitle);
        TextView introduction = findViewById(R.id.detailIntroduction);
        TextView teachings = findViewById(R.id.detailTeachings);
        TextView explanation = findViewById(R.id.detailExplanation);
        Button readVerses = findViewById(R.id.readChapterVerses);

        String chapterText =
                getIntent().getStringExtra(EXTRA_CHAPTER);

        String titleText =
                getIntent().getStringExtra(EXTRA_TITLE);

        String introductionText =
                getIntent().getStringExtra(EXTRA_INTRODUCTION);

        String teachingsText =
                getIntent().getStringExtra(EXTRA_TEACHINGS);

        String explanationText =
                getIntent().getStringExtra(EXTRA_EXPLANATION);

        chapter.setText(chapterText);
        String language = LanguageManager.getSavedLanguage(this);
        readVerses.setText("hi".equals(language) ? "सभी श्लोक पढ़ें"
                : "gu".equals(language) ? "બધા શ્લોક વાંચો" : "Read all shlokas");
        readVerses.setOnClickListener(v -> {
            int chapterNumber = 1;
            if (chapterText != null) {
                java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(chapterText);
                if (matcher.find()) chapterNumber = Integer.parseInt(matcher.group(1));
            }
            Intent reader = new Intent(this, GitaVerseActivity.class);
            reader.putExtra(GitaVerseActivity.EXTRA_CHAPTER, chapterNumber);
            startActivity(reader);
        });
        title.setText(titleText);
        introduction.setText(
                getString(R.string.gita_introduction) + "\n\n" + introductionText
        );

        teachings.setText(
                getString(R.string.gita_teachings) + "\n\n" + teachingsText
        );

        explanation.setText(
                getString(R.string.gita_explanation) + "\n\n" + explanationText
        );
    }
}
