package com.sanskritisathi.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GitaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CHAPTER = "chapter";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_INTRODUCTION = "introduction";
    public static final String EXTRA_TEACHINGS = "teachings";
    public static final String EXTRA_EXPLANATION = "explanation";

    private TextView introduction;
    private TextView teachings;
    private TextView explanation;
    private String hindiIntroduction;
    private String hindiTeachings;
    private String hindiExplanation;
    private String[] gujaratiContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita_detail);

        TextView chapter = findViewById(R.id.detailChapter);
        TextView title = findViewById(R.id.detailTitle);
        introduction = findViewById(R.id.detailIntroduction);
        teachings = findViewById(R.id.detailTeachings);
        explanation = findViewById(R.id.detailExplanation);
        Button hindiButton = findViewById(R.id.gitaHindiButton);
        Button gujaratiButton = findViewById(R.id.gitaGujaratiButton);

        String chapterText = getIntent().getStringExtra(EXTRA_CHAPTER);
        String titleText = getIntent().getStringExtra(EXTRA_TITLE);
        hindiIntroduction = getIntent().getStringExtra(EXTRA_INTRODUCTION);
        hindiTeachings = getIntent().getStringExtra(EXTRA_TEACHINGS);
        hindiExplanation = getIntent().getStringExtra(EXTRA_EXPLANATION);

        chapter.setText(chapterText == null ? "" : chapterText);
        title.setText(titleText == null ? "" : titleText);
        gujaratiContent = GitaGujaratiContent.forChapter(chapterText);

        hindiButton.setOnClickListener(v -> showHindi());
        gujaratiButton.setOnClickListener(v -> showGujarati());

        // Hindi remains the default. Gujarati summaries are available for all 18 chapters.
        showHindi();
        gujaratiButton.setEnabled(gujaratiContent != null);
    }

    private void showHindi() {
        introduction.setText("परिचय\n\n" + safe(hindiIntroduction));
        teachings.setText("मुख्य शिक्षाएँ\n\n" + safe(hindiTeachings));
        explanation.setText("सरल व्याख्या\n\n" + safe(hindiExplanation));
    }

    private void showGujarati() {
        if (gujaratiContent == null || gujaratiContent.length < 3) return;
        introduction.setText("પરિચય\n\n" + gujaratiContent[0]);
        teachings.setText("મુખ્ય શિક્ષાઓ\n\n" + gujaratiContent[1]);
        explanation.setText("સરળ સમજણ\n\n" + gujaratiContent[2]);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
