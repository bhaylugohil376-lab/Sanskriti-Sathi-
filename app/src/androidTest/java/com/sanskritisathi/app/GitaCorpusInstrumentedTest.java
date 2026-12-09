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
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Verifies the chapter-split offline Gita assets that the reader actually loads. */
@RunWith(AndroidJUnit4.class)
public class GitaCorpusInstrumentedTest {
    private static final int[] VERSES_PER_CHAPTER = {
            47, 72, 43, 42, 29, 47, 30, 28, 34,
            42, 55, 20, 34, 27, 20, 24, 28, 78
    };

    @Test
    public void allChapterAssetsContainExactly700UniqueVerses() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Set<String> verseKeys = new HashSet<>();
        int total = 0;

        for (int chapter = 1; chapter <= VERSES_PER_CHAPTER.length; chapter++) {
            String asset = String.format(java.util.Locale.ROOT,
                    "gita/chapter_%02d.json", chapter);
            JSONArray verses = readArray(context, asset);
            assertEquals("wrong verse count in " + asset,
                    VERSES_PER_CHAPTER[chapter - 1], verses.length());

            for (int i = 0; i < verses.length(); i++) {
                JSONObject verse = verses.getJSONObject(i);
                assertEquals("wrong chapter in " + asset, chapter,
                        verse.optInt("chapter", -1));
                int verseNumber = verse.optInt("verse", -1);
                assertTrue("invalid verse number in " + asset, verseNumber > 0);
                assertTrue("duplicate verse " + chapter + "." + verseNumber,
                        verseKeys.add(chapter + "." + verseNumber));
                assertFalse("missing Sanskrit " + chapter + "." + verseNumber,
                        verse.optString("sa").trim().isEmpty());
            }
            total += verses.length();
        }

        assertEquals(700, total);
        assertEquals(700, verseKeys.size());
    }

    @Test
    public void chapterOneHasAllFourLanguageFieldsAndNoPlaceholderText() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        JSONArray verses = readArray(context, "gita/chapter_01.json");
        assertEquals(47, verses.length());

        String[] requiredFields = {
                "sa", "transliteration", "hi", "en", "gu",
                "meaning_hi", "meaning_en", "meaning_gu"
        };
        for (int i = 0; i < verses.length(); i++) {
            JSONObject verse = verses.getJSONObject(i);
            String id = "1." + verse.optInt("verse");
            for (String field : requiredFields) {
                String value = verse.optString(field, "").trim();
                assertFalse("missing " + field + " for " + id, value.isEmpty());
                assertFalse("placeholder text in " + field + " for " + id,
                        value.toLowerCase(java.util.Locale.ROOT).contains("undefined"));
            }
            assertFalse("draft marker left in Hindi translation for " + id,
                    verse.optString("hi").contains("और व्याख्या"));
        }
    }

    private JSONArray readArray(Context context, String asset) throws Exception {
        byte[] bytes;
        try (InputStream input = context.getAssets().open(asset);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            bytes = output.toByteArray();
        }
        return new JSONArray(new String(bytes, StandardCharsets.UTF_8));
    }
}
