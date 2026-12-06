package com.sanskritisathi.app;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.view.ViewGroup;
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
        title.setText(titleText);
        introduction.setText(
                "परिचय\n\n" + introductionText
        );

        teachings.setText(
                "मुख्य शिक्षाएँ\n\n" + teachingsText
        );

        explanation.setText(
                "सरल व्याख्या\n\n" + explanationText
        );

        Button readVerses = new Button(this);
        readVerses.setText("इस अध्याय के मूल श्लोक पढ़ें");
        ((ViewGroup) findViewById(android.R.id.content)).addView(readVerses);
        readVerses.setOnClickListener(v -> {
            int chapterNumber = 1;
            if (chapterText != null) {
                java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(chapterText);
                if (matcher.find()) chapterNumber = Integer.parseInt(matcher.group(1));
            }
            Intent intent = new Intent(this, GitaVerseReaderActivity.class);
            intent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapterNumber);
            startActivity(intent);
        });
    }
}
