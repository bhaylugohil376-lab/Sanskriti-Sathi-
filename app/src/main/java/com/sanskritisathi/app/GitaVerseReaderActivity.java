package com.sanskritisathi.app;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Offline verse reader backed by assets/gita/gita_verses.json. */
public class GitaVerseReaderActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER_NUMBER = "gita_chapter_number";
    private final List<JSONObject> verses = new ArrayList<>();
    private int index = 0;
    private Spinner language;
    private TextView heading, verseNo, sanskrit, translation, meaning, status;
    private Button favoriteButton;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        load(getIntent().getIntExtra(EXTRA_CHAPTER_NUMBER, 1));
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(24));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);
        heading = addText(root, "श्रीमद्भगवद्गीता", 26, true);
        heading.setTextColor(0xFFE65100);
        heading.setGravity(Gravity.CENTER);
        verseNo = addText(root, "", 16, true);
        verseNo.setGravity(Gravity.CENTER);
        addText(root, "भाषा चुनें / Choose language", 14, true);
        language = new Spinner(this);
        language.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"संस्कृत", "हिन्दी", "English", "ગુજરાતી"}));
        root.addView(language, new LinearLayout.LayoutParams(-1, dp(48)));
        addSectionLabel(root, "मूल संस्कृत श्लोक");
        sanskrit = addText(root, "", 23, true);
        sanskrit.setGravity(Gravity.CENTER);
        stylePanel(sanskrit, 0xFFFFF3E0);
        addSectionLabel(root, "अनुवाद / Translation");
        translation = addText(root, "", 18, false);
        stylePanel(translation, 0xFFFFFFFF);
        addSectionLabel(root, "सरल व्याख्या / Simple explanation");
        meaning = addText(root, "", 17, false);
        stylePanel(meaning, 0xFFFFF8E8);
        status = addText(root, "", 13, false);
        LinearLayout controls = new LinearLayout(this);
        Button prev = new Button(this); prev.setText("पिछला");
        Button next = new Button(this); next.setText("अगला");
        controls.addView(prev, new LinearLayout.LayoutParams(0, dp(52), 1));
        controls.addView(next, new LinearLayout.LayoutParams(0, dp(52), 1));
        root.addView(controls);

        LinearLayout actions = new LinearLayout(this);
        favoriteButton = new Button(this);
        favoriteButton.setText("☆ Save");
        Button share = new Button(this);
        share.setText("Share");
        actions.addView(favoriteButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        actions.addView(share, new LinearLayout.LayoutParams(0, dp(48), 1));
        root.addView(actions);
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        share.setOnClickListener(v -> shareCurrentVerse());

        prev.setOnClickListener(v -> step(-1));
        next.setOnClickListener(v -> step(1));
        language.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) { render(); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });
        setContentView(scroll);
    }

    private TextView addText(LinearLayout parent, String value, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
         t.setTextColor(0xFF3B2117);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setLineSpacing(dp(5), 1.0f);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        parent.addView(t, params);
        return t;
    }

    private void addSectionLabel(LinearLayout parent, String label) {
        TextView text = addText(parent, label, 15, true);
        text.setTextColor(0xFFE65100);
        text.setPadding(dp(2), dp(14), dp(2), dp(4));
    }

    private void stylePanel(TextView view, int color) {
        android.graphics.drawable.GradientDrawable panel =
                new android.graphics.drawable.GradientDrawable();
        panel.setColor(color);
        panel.setCornerRadius(dp(14));
        panel.setStroke(dp(1), 0xFFEADCCB);
        view.setBackground(panel);
    }

    private void load(int chapter) {
        try (InputStream in = getAssets().open("gita/gita_verses.json");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192]; int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            JSONArray data = new JSONArray(out.toString(StandardCharsets.UTF_8.name()));
            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.getJSONObject(i);
                if (item.optInt("chapter") == chapter) verses.add(item);
            }
            verses.sort((a, b) -> Integer.compare(a.optInt("verse"), b.optInt("verse")));
            heading.setText("श्रीमद्भगवद्गीता\nअध्याय " + chapter);
            if (verses.isEmpty()) status.setText("इस अध्याय का verse dataset अभी assets में उपलब्ध नहीं है।");
            else render();
        } catch (Exception e) {
            status.setText("गीता श्लोक dataset अभी ऐप में जोड़ा नहीं गया है।");
        }
    }

    private void step(int delta) {
        if (verses.isEmpty()) return;
        index = Math.max(0, Math.min(verses.size() - 1, index + delta));
        render();
    }

    private void render() {
        if (verses.isEmpty()) return;
        JSONObject v = verses.get(index);
        int lang = language.getSelectedItemPosition();
        String key = lang == 0 ? "sa" : lang == 1 ? "hi" : lang == 2 ? "en" : "gu";
        String meaningKey = lang == 0 ? "" : lang == 1 ? "meaning_hi" : lang == 2 ? "meaning_en" : "meaning_gu";
        verseNo.setText("श्लोक " + v.optInt("verse") + "  (" + (index + 1) + "/" + verses.size() + ")");
        sanskrit.setText(v.optString("sa", ""));
        String translatedText = v.optString(key, "").trim();
        String explanationText = v.optString(meaningKey, "").trim();
        String languageName = lang == 0 ? "संस्कृत" : lang == 1 ? "हिन्दी" : lang == 2 ? "English" : "ગુજરાતી";
        String missingTranslation = lang == 0
                ? "संस्कृत मूल पाठ उपलब्ध नहीं है।"
                : lang == 1
                ? "इस श्लोक का हिंदी अनुवाद अभी उपलब्ध नहीं है।"
                : lang == 2
                ? "The translation for this verse is not available yet."
                : "આ શ્લોકનો ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી.";
        String missingExplanation = lang == 0
                ? "संस्कृत में सरल व्याख्या इस dataset में उपलब्ध नहीं है।"
                : lang == 1
                ? "इस श्लोक की सरल हिंदी व्याख्या अभी उपलब्ध नहीं है।"
                : lang == 2
                ? "A simple explanation for this verse is not available yet."
                : "આ શ્લોકની સરળ ગુજરાતી સમજૂતી હજી ઉપલબ્ધ નથી.";
        translation.setText(translatedText.isEmpty() ? missingTranslation : translatedText);
        meaning.setText(explanationText.isEmpty() ? missingExplanation : explanationText);
        boolean contentComplete = !translatedText.isEmpty() && !explanationText.isEmpty();
        status.setText("मूल संस्कृत • " + languageName
                + (contentComplete
                ? " • Translation and explanation available"
                : " • Content incomplete"));
        updateFavoriteButton();
    }
    private String favoriteKey() {
        if (verses.isEmpty()) return "";
        JSONObject verse = verses.get(index);
        return "verse_" + verse.optInt("chapter") + "_" + verse.optInt("verse");
    }

    private boolean isFavorite() {
        return getSharedPreferences("GitaFavorites", MODE_PRIVATE)
                .getBoolean(favoriteKey(), false);
    }

    private void updateFavoriteButton() {
        if (favoriteButton != null && !verses.isEmpty()) {
            favoriteButton.setText(isFavorite() ? "★ Saved" : "☆ Save");
        }
    }

    private void toggleFavorite() {
        if (verses.isEmpty()) return;
        boolean saved = !isFavorite();
        getSharedPreferences("GitaFavorites", MODE_PRIVATE).edit()
                .putBoolean(favoriteKey(), saved).apply();
        updateFavoriteButton();
        Toast.makeText(this, saved ? "Favorite saved" : "Favorite removed",
                Toast.LENGTH_SHORT).show();
    }

    private void shareCurrentVerse() {
        if (verses.isEmpty()) return;
        JSONObject verse = verses.get(index);
        int lang = language.getSelectedItemPosition();
        String key = lang == 0 ? "sa" : lang == 1 ? "hi" : lang == 2 ? "en" : "gu";
        String shareText = "श्रीमद्भगवद्गीता • " + verse.optInt("chapter") + "."
                + verse.optInt("verse") + "\n\n"
                + verse.optString("sa", "") + "\n\n"
                + verse.optString(key, "");
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(intent, "Share Gita verse"));
    }

    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + 0.5f); }
}
