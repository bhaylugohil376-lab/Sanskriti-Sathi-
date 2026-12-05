package com.sanskritisathi.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SectionDirectoryActivity extends AppCompatActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private LinearLayout sectionList;
    private ProgressBar progress;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_section_directory);
        sectionList = findViewById(R.id.sectionList);
        progress = findViewById(R.id.sectionProgress);
        findViewById(R.id.sectionBackButton).setOnClickListener(v -> finish());
        loadSections();
    }

    private void loadSections() {
        progress.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(SupabaseConfig.PROJECT_URL
                    + "/rest/v1/app_sections?select=section_key,title"
                    + "&is_enabled=eq.true&order=sort_order.asc");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY);
                connection.setRequestProperty("Authorization",
                    "Bearer " + SupabaseConfig.PUBLISHABLE_KEY);
                connection.setRequestProperty("Accept", "application/json");
                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                if (status < 200 || status >= 300) {
                    throw new IllegalStateException("Supabase HTTP " + status + ": " + body);
                }
                JSONArray data = new JSONArray(body.toString());
                handler.post(() -> renderSections(data));
            } catch (Exception error) {
                handler.post(() -> {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this, "Sections load failed: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void renderSections(JSONArray data) {
        progress.setVisibility(View.GONE);
        sectionList.removeAllViews();
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            if (item == null) continue;
            String key = item.optString("section_key", "");
            String title = item.optString("title", key);
            TextView row = new TextView(this);
            row.setText(title + "   ›");
            row.setTextSize(16);
            row.setTextColor(0xFF3B2117);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(15), dp(16), dp(15));
            row.setBackgroundResource(android.R.drawable.list_selector_background);
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> openSection(key, title));
            sectionList.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            View divider = new View(this);
            divider.setBackgroundColor(0xFFEDE2D9);
            sectionList.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        }
        if (data.length() == 0) {
            Toast.makeText(this, "No enabled sections found.", Toast.LENGTH_SHORT).show();
        }
        setTitle("All Sections (" + data.length() + ")");
    }

    private void openSection(String key, String title) {
        Class<?> target;
        switch (key) {
            case "home": target = MainActivity.class; break;
            case "explore": target = ExploreActivity.class; break;
            case "reels": target = ReelActivity.class; break;
            case "messages": target = ChatActivity.class; break;
            case "notifications": target = NotificationsActivity.class; break;
            case "profile": target = MyProfileActivity.class; break;
            case "create_post": target = PostUploadActivity.class; break;
            case "camera_gallery": target = StoryUploadActivity.class; break;
            case "temples": target = TempleActivity.class; break;
            case "bhagavad_gita": target = GitaActivity.class; break;
            case "devi_devta": target = DeviDevtaActivity.class; break;
            case "bharat_history": target = RajaActivity.class; break;
            case "rss_news": target = RssActivity.class; break;
            case "audio_bhajan": target = AudioSelectionActivity.class; break;
            default:
                Toast.makeText(this, title
                    + " is listed in Supabase; its dedicated Android screen is not implemented yet.",
                    Toast.LENGTH_LONG).show();
                return;
        }
        try {
            startActivity(new Intent(this, target));
        } catch (Exception error) {
            Toast.makeText(this, title + " could not be opened: " + error.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
