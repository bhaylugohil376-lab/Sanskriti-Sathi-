package com.sanskritisathi.app;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

/** Structural integrity checks for the bundled canonical 700-verse corpus. */
public final class GitaContentValidator {
    private static final int[] EXPECTED = {
            47, 72, 43, 42, 29, 47, 30, 28, 34,
            42, 55, 20, 34, 27, 20, 24, 28, 78
    };

    private GitaContentValidator() { }

    public static String validate(JSONArray verses) {
        if (verses == null || verses.length() != 700) {
            return "Expected 700 canonical verses; found "
                    + (verses == null ? 0 : verses.length());
        }
        int[] counts = new int[18];
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < verses.length(); i++) {
            JSONObject verse = verses.optJSONObject(i);
            if (verse == null) return "Invalid verse record at index " + i;
            int chapter = verse.optInt("chapter", -1);
            int number = verse.optInt("verse", -1);
            if (chapter < 1 || chapter > 18 || number < 1) {
                return "Invalid chapter/verse number at record " + i;
            }
            String id = chapter + "." + number;
            if (!seen.add(id)) return "Duplicate verse " + id;
            counts[chapter - 1]++;
            if (verse.optString("sa").trim().isEmpty()
                    || verse.optString("hi").trim().isEmpty()
                    || verse.optString("meaning_hi").trim().isEmpty()
                    || verse.optString("en").trim().isEmpty()
                    || verse.optString("meaning_en").trim().isEmpty()) {
                return "Required Sanskrit, Hindi or English content missing at " + id;
            }
        }
        for (int i = 0; i < EXPECTED.length; i++) {
            if (counts[i] != EXPECTED[i]) {
                return "Chapter " + (i + 1) + " expected " + EXPECTED[i]
                        + " verses; found " + counts[i];
            }
            for (int verse = 1; verse <= EXPECTED[i]; verse++) {
                if (!seen.contains((i + 1) + "." + verse)) {
                    return "Missing verse " + (i + 1) + "." + verse;
                }
            }
        }
        return null;
    }
}
