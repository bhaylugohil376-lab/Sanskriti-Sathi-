package com.sanskritisathi.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GitaActivity extends AppCompatActivity {
    private LinearLayout chapterList;
    private int language = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        renderChapters();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(24));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);

        TextView title = text("श्रीमद्भगवद्गीता", 27, true, 0xFFD96B27);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = text("18 अध्याय  •  700 श्लोक", 15, true, 0xFF6D5548);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(5), 0, dp(14));
        root.addView(subtitle);

        TextView languageLabel = text("भाषा / Language / ભાષા", 14, true, 0xFF3B2117);
        root.addView(languageLabel);
        Spinner selector = new Spinner(this);
        selector.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"हिन्दी", "English", "ગુજરાતી", "संस्कृत"}));
        root.addView(selector, new LinearLayout.LayoutParams(-1, dp(48)));
        selector.setSelection(getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE)
                .getInt("gita_language", 0));
        selector.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                language = position;
                getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE).edit()
                        .putInt("gita_language", position).apply();
                renderChapters();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        chapterList = new LinearLayout(this);
        chapterList.setOrientation(LinearLayout.VERTICAL);
        root.addView(chapterList);
        setContentView(scroll);
    }

    private void renderChapters() {
        if (chapterList == null) return;
        chapterList.removeAllViews();
        for (GitaChapter chapter : GitaCatalog.CHAPTERS) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));
            card.setBackground(makeCard());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = dp(9);
            chapterList.addView(card, params);

            String label = language == 3
                    ? "अध्याय " + chapter.number + "  •  " + chapter.sanskritName
                    : language == 1
                    ? "Chapter " + chapter.number + "  •  " + chapter.name
                    : language == 2
                    ? "અધ્યાય " + chapter.number + "  •  " + chapter.sanskritName
                    : "अध्याय " + chapter.number + "  •  " + chapter.sanskritName;
            TextView heading = text(label, 17, true, 0xFFD96B27);
            card.addView(heading);
            TextView name = text(chapter.name, 15, true, 0xFF3B2117);
            name.setPadding(0, dp(5), 0, dp(4));
            card.addView(name);
            String summary = language == 1 ? chapter.summaryEn
                    : language == 2 ? chapter.summaryGu : chapter.summaryHi;
            if (language != 3) {
                card.addView(text(summary, 14, false, 0xFF59483F));
            }
            card.addView(text(chapter.verseCount + (language == 1 ? " verses" : " श्लोक"),
                    13, true, 0xFF8A6B58));
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> openChapter(chapter));
        }
    }

    private void openChapter(GitaChapter chapter) {
        android.content.Intent intent = new android.content.Intent(this, GitaChapterActivity.class);
        intent.putExtra(GitaChapterActivity.EXTRA_CHAPTER, chapter.number);
        intent.putExtra(GitaChapterActivity.EXTRA_LANGUAGE, language);
        startActivity(intent);
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        view.setLineSpacing(dp(3), 1f);
        return view;
    }

    private android.graphics.drawable.GradientDrawable makeCard() {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(0xFFFFFFFF);
        drawable.setCornerRadius(dp(16));
        drawable.setStroke(dp(1), 0xFFEADCCB);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
