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

/** Responsive Bhagavad Gita chapter catalogue. */
public class GitaActivity extends AppCompatActivity {
    private LinearLayout chapterList;
    private int language = 0;
    private EditText search;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        language = getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE).getInt("gita_language", 0);
        buildScreen();
        renderChapters("");
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(24));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(android.view.Gravity.CENTER);
        hero.setPadding(dp(18), dp(22), dp(18), dp(20));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFFFFF0D9, 0xFFFFE2C2, 0xFFFFF8EC});
        heroBg.setCornerRadius(dp(22));
        hero.setBackground(heroBg);
        root.addView(hero, new LinearLayout.LayoutParams(-1, -2));

        TextView emblem = text("ॐ", 34, true, 0xFFD96B27);
        emblem.setGravity(android.view.Gravity.CENTER);
        hero.addView(emblem);
        TextView title = text("श्रीमद्भगवद्गीता", 27, true, 0xFF3B2117);
        title.setGravity(android.view.Gravity.CENTER);
        hero.addView(title);
        TextView subtitle = text("18 अध्याय  •  700 श्लोक", 15, true, 0xFF765644);
        subtitle.setGravity(android.view.Gravity.CENTER);
        hero.addView(subtitle);
        TextView tagline = text("ज्ञान  •  कर्म  •  भक्ति  •  योग", 13, false, 0xFF765644);
        tagline.setGravity(android.view.Gravity.CENTER);
        hero.addView(tagline);

        TextView label = text("पठन भाषा / Reading language", 14, true, 0xFF3B2117);
        label.setPadding(dp(2), dp(16), dp(2), dp(4));
        root.addView(label);
        Spinner selector = new Spinner(this);
        selector.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"संस्कृत", "हिन्दी", "English", "ગુજરાતી"}));
        selector.setSelection(Math.max(0, Math.min(3, language)), false);
        root.addView(selector, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView saved = text("☆  Saved verses & personal notes", 15, true, 0xFFD96B27);
        saved.setGravity(android.view.Gravity.CENTER);
        saved.setPadding(dp(12), dp(12), dp(12), dp(12));
        saved.setBackground(roundRect(0xFFFFF3E0, 0xFFE8C8A8, 14));
        saved.setOnClickListener(v -> startActivity(new Intent(this, GitaSavedActivity.class)));
        LinearLayout.LayoutParams savedParams = new LinearLayout.LayoutParams(-1, -2);
        savedParams.topMargin = dp(10);
        root.addView(saved, savedParams);
        selector.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                language = position;
                getSharedPreferences("SanskritiSathiPrefs", MODE_PRIVATE).edit()
                        .putInt("gita_language", position).apply();
                renderChapters(search == null ? "" : search.getText().toString());
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("अध्याय खोजें / Search chapters");
        search.setPadding(dp(14), dp(8), dp(14), dp(8));
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(50)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { renderChapters(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });

        chapterList = new LinearLayout(this);
        chapterList.setOrientation(LinearLayout.VERTICAL);
        root.addView(chapterList);
        setContentView(scroll);
    }

    private void renderChapters(String query) {
        if (chapterList == null) return;
        chapterList.removeAllViews();
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        for (GitaChapter chapter : GitaCatalog.CHAPTERS) {
            String displayName = language == 0 ? chapter.sanskritName
                    : language == 1 ? chapter.summaryHi
                    : language == 2 ? chapter.name
                    : chapter.summaryGu;
            String searchable = (chapter.number + " " + chapter.sanskritName + " "
                    + chapter.name + " " + chapter.summaryHi + " " + chapter.summaryEn
                    + " " + chapter.summaryGu).toLowerCase(java.util.Locale.ROOT);
            if (!q.isEmpty() && !searchable.contains(q)) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFFFFF);
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1), 0xFFEADCCB);
            card.setBackground(bg);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = dp(10);
            chapterList.addView(card, params);

            TextView chapterNo = text(language == 2 ? "CHAPTER " + chapter.number
                    : "अध्याय " + chapter.number, 13, true, 0xFFD96B27);
            card.addView(chapterNo);
            TextView heading = text(language == 2 ? chapter.name : chapter.sanskritName,
                    19, true, 0xFF3B2117);
            heading.setPadding(0, dp(4), 0, dp(4));
            card.addView(heading);
            String summary = language == 1 ? chapter.summaryHi
                    : language == 2 ? chapter.summaryEn
                    : language == 3 ? chapter.summaryGu : "मूल संस्कृत अध्याय";
            card.addView(text(summary, 14, false, 0xFF59483F));
            TextView count = text(chapter.verseCount + (language == 2 ? " verses" : " श्लोक"),
                    13, true, 0xFF8A6B58);
            count.setPadding(0, dp(6), 0, 0);
            card.addView(count);
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, GitaChapterActivity.class);
                intent.putExtra(GitaChapterActivity.EXTRA_CHAPTER, chapter.number);
                intent.putExtra(GitaChapterActivity.EXTRA_LANGUAGE, language);
                startActivity(intent);
            });
        }
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setLineSpacing(dp(3), 1f);
        return view;
    }
    private GradientDrawable roundRect(int fill, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), stroke);
        return d;
    }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}