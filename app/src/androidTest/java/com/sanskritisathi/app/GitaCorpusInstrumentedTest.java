package com.sanskritisathi.app;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Runtime check that the offline Gita corpus is packaged and its coverage is honest. */
@RunWith(AndroidJUnit4.class)
public class GitaCorpusInstrumentedTest {

    @Test
    public void packagedCorpusHas700UniqueVersesAndDeclaredLanguageCoverage() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        byte[] bytes;
        try (InputStream input = context.getAssets().open("gita/gita_verses.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            bytes = output.toByteArray();
        }

        JSONArray verses = new JSONArray(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(700, verses.length());

        Set<String> keys = new HashSet<>();
        int sanskrit = 0;
        int hindi = 0;
        int english = 0;
        int gujarati = 0;
        int meaningHindi = 0;
        int meaningEnglish = 0;
        int meaningGujarati = 0;
        int chapterOneVerses = 0;

        for (int i = 0; i < verses.length(); i++) {
            JSONObject verse = verses.getJSONObject(i);
            String key = verse.optInt("chapter") + "." + verse.optInt("verse");
            if (verse.optInt("chapter") == 1) {
                chapterOneVerses++;
                assertTrue("chapter 1 Hindi explanation too short at " + key,
                        verse.optString("meaning_hi", "").trim().length() >= 700);
            }
            assertTrue("duplicate verse " + key, keys.add(key));

            assertFalse("missing Sanskrit " + key, verse.optString("sa").trim().isEmpty());
            assertFalse("missing Hindi " + key, verse.optString("hi").trim().isEmpty());
            assertFalse("missing English " + key, verse.optString("en").trim().isEmpty());
            sanskrit += populated(verse, "sa");
            hindi += populated(verse, "hi");
            english += populated(verse, "en");
            gujarati += populated(verse, "gu");
            meaningHindi += populated(verse, "meaning_hi");
            meaningEnglish += populated(verse, "meaning_en");
            meaningGujarati += populated(verse, "meaning_gu");
        }

        assertEquals(47, chapterOneVerses);
        assertEquals(700, sanskrit);
        assertEquals(700, hindi);
        assertEquals(700, english);
        assertEquals(320, gujarati);
        assertEquals(700, meaningHindi);
        assertEquals(659, meaningEnglish);
        assertEquals(320, meaningGujarati);
    }

    private int populated(JSONObject item, String field) {
        return item.optString(field, "").trim().isEmpty() ? 0 : 1;
    }
}
