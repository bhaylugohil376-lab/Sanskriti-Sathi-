package com.sanskritisathi.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class GitaFavoritesActivity extends AppCompatActivity {

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFFFFDF7);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        scroll.addView(root);

        TextView back = new TextView(this);
        back.setText("‹   वापस");
        back.setTextSize(18);
        back.setTextColor(0xFF3B2117);
        back.setPadding(dp(8), dp(10), dp(8), dp(10));
        back.setOnClickListener(v -> finish());
        root.addView(back);

        TextView title = new TextView(this);
        title.setId(R.id.gitaFavoritesTitle);
        title.setText("★ आपके पसंदीदा श्लोक");
        title.setTextSize(23);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(0xFFE87516);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(8), dp(12), dp(8), dp(18));
        root.addView(title);

        SharedPreferences favorites = getSharedPreferences("GitaFavorites", MODE_PRIVATE);
        int languagePosition = getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE)
                .getInt("language_position", 0);
        String translationKey = languagePosition == 0 ? "sa"
                : languagePosition == 1 ? "hi"
                : languagePosition == 2 ? "en" : "gu";

        int added = 0;
        try (InputStream input = getAssets().open("gita/gita_verses.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            JSONArray data = new JSONArray(new String(output.toByteArray(), StandardCharsets.UTF_8));

            for (int i = 0; i < data.length(); i++) {
                JSONObject verse = data.getJSONObject(i);
                int chapter = verse.optInt("chapter");
                int verseNumber = verse.optInt("verse");
                String key = "verse_" + chapter + "_" + verseNumber;
                if (!favorites.getBoolean(key, false)) continue;

                String selectedText = verse.optString(translationKey, "").trim();
                if (selectedText.isEmpty()) selectedText = "इस भाषा का अनुवाद उपलब्ध नहीं है।";

                TextView card = new TextView(this);
                card.setText("अध्याय " + chapter + " • श्लोक " + verseNumber
                        + "\n\n" + verse.optString("sa", "")
                        + "\n\n" + selectedText);
                card.setTextSize(16);
                card.setTextColor(0xFF3B2117);
                card.setLineSpacing(dp(4), 1f);
                card.setPadding(dp(16), dp(16), dp(16), dp(16));

                GradientDrawable background = new GradientDrawable();
                background.setColor(0xFFFFFFFF);
                background.setCornerRadius(dp(14));
                background.setStroke(dp(1), 0xFFEADCCB);
                card.setBackground(background);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(12);
                root.addView(card, params);

                card.setOnClickListener(v -> {
                    Intent intent = new Intent(this, GitaVerseReaderActivity.class);
                    intent.putExtra(GitaVerseReaderActivity.EXTRA_CHAPTER_NUMBER, chapter);
                    intent.putExtra(GitaVerseReaderActivity.EXTRA_VERSE_NUMBER, verseNumber);
                    startActivity(intent);
                });
                added++;
            }
        } catch (Exception exception) {
            Toast.makeText(this, "Favorites load नहीं हुए: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        }

        if (added == 0) {
            TextView empty = new TextView(this);
            empty.setText("अभी कोई श्लोक Favorite नहीं किया गया है।\nReader में ☆ Save दबाकर श्लोक यहाँ जोड़ें।");
            empty.setTextSize(16);
            empty.setTextColor(0xFF78665A);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(40), dp(20), dp(40));
            root.addView(empty);
        }

        setContentView(scroll);
    }
}
