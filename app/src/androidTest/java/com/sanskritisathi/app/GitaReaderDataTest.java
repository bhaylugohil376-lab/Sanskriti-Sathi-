package com.sanskritisathi.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RunWith(AndroidJUnit4.class)
public class GitaReaderDataTest {
    private String readAsset(Context context, String name) throws Exception {
        try (InputStream in = context.getAssets().open(name);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    @Test
    public void allChaptersHaveSequentialVersesAndSeparateCovers() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        JSONObject book = new JSONObject(readAsset(context, "gita_verses.json"));
        JSONArray chapters = book.getJSONArray("chapters");
        assertEquals(18, chapters.length());

        int totalVerses = 0;
        for (int i = 0; i < chapters.length(); i++) {
            JSONObject chapter = chapters.getJSONObject(i);
            assertEquals(i + 1, chapter.getInt("chapter_number"));
            JSONArray verses = chapter.getJSONArray("verses");
            for (int j = 0; j < verses.length(); j++) {
                JSONObject verse = verses.getJSONObject(j);
                assertEquals(j + 1, verse.getInt("verse_number"));
                assertTrue("Missing Hindi translation for " + (i + 1) + "." + (j + 1),
                        !verse.optString("translation_hindi").trim().isEmpty());
                assertTrue("Missing English translation for " + (i + 1) + "." + (j + 1),
                        !verse.optString("translation_english").trim().isEmpty());
            }
            totalVerses += verses.length();

            String cover = String.format(java.util.Locale.ROOT,
                    "gita_covers/chapter_%02d.svg", i + 1);
            String svg = readAsset(context, cover);
            assertTrue("Missing or invalid cover: " + cover,
                    svg.contains("<svg") && svg.contains("</svg>"));
        }
        assertEquals(700, totalVerses);
        JSONObject attribution = book.getJSONObject("translation_attribution");
        assertEquals("Hansi Gita Bhawan Trust", attribution.getString("publisher"));
        assertEquals("https://gitabhawan.org.in/gita/research", attribution.getString("url"));
    }

    @Test
    public void bundledGitaDataContainsNoVideoOrYoutubeIntegration() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String json = readAsset(context, "gita_verses.json").toLowerCase(java.util.Locale.ROOT);
        assertFalse(json.contains("youtube"));
        assertFalse(json.contains("video_url"));
    }
}
