package com.sanskritisathi.app;

import android.content.Intent;
import android.os.Bundle;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita_detail);

        TextView chapter = findViewById(R.id.detailChapter);
        TextView title = findViewById(R.id.detailTitle);
        TextView introduction = findViewById(R.id.detailIntroduction);
        TextView teachings = findViewById(R.id.detailTeachings);
        TextView explanation = findViewById(R.id.detailExplanation);

        Intent source = getIntent();
        String chapterText = source.getStringExtra(EXTRA_CHAPTER);
        String titleText = source.getStringExtra(EXTRA_TITLE);
        String introductionText = source.getStringExtra(EXTRA_INTRODUCTION);
        String teachingsText = source.getStringExtra(EXTRA_TEACHINGS);
        String explanationText = source.getStringExtra(EXTRA_EXPLANATION);

        chapter.setText(chapterText == null ? "" : chapterText);
        title.setText(titleText == null ? "" : titleText);
        introduction.setText("परिचय\n\n" + safeText(introductionText));
        teachings.setText("मुख्य शिक्षाएँ\n\n" + safeText(teachingsText));
        explanation.setText("सरल व्याख्या\n\n" + safeText(explanationText));

        Button readVerses = findViewById(R.id.readGitaVersesButton);
        readVerses.setOnClickListener(v -> {
            int chapterNumber = source.getIntExtra(EXTRA_CHAPTER_NUMBER, 0);
            if (chapterNumber < 1 || chapterNumber > 18) {
                chapterNumber = extractChapterNumber(chapterText);
            }
            if (chapterNumber < 1 || chapterNumber > 18) {
                chapterNumber = 1;
            }
            Intent readerIntent = new Intent(this, GitaVerseReaderActivity.class);
            readerIntent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapterNumber);
            startActivity(readerIntent);
        });
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private int extractChapterNumber(String value) {
        if (value == null) return 0;
        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("(\\d+)").matcher(value);
        if (!matcher.find()) return 0;
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
