package com.sanskritisathi.app;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Gita {
    private final int chapterNumber;
    private final String chapter;
    private final String title;
    private final String introduction;
    private final String teachings;
    private final String explanation;
    private final int verseCount;
    private final String sanskritName;
    private final String englishName;
    private final String gujaratiName;
    private final String summaryHi;
    private final String summaryEn;
    private final String summaryGu;

    public Gita(String chapter, String title, String introduction, String teachings, String explanation) {
        this(parseChapterNumber(chapter), chapter, title, introduction, teachings, explanation, 0);
    }

    public Gita(int chapterNumber, String chapter, String title, String introduction,
                String teachings, String explanation, int verseCount) {
        this.chapterNumber = chapterNumber;
        this.chapter = safe(chapter);
        this.title = safe(title);
        this.introduction = safe(introduction);
        this.teachings = safe(teachings);
        this.explanation = safe(explanation);
        this.verseCount = Math.max(0, verseCount);
        this.sanskritName = "";
        this.englishName = this.title;
        this.gujaratiName = "";
        this.summaryHi = this.introduction;
        this.summaryEn = "";
        this.summaryGu = "";
    }

    public Gita(GitaChapter chapter) {
        this.chapterNumber = chapter.number;
        this.chapter = "Chapter " + chapter.number;
        this.title = chapter.name;
        this.introduction = chapter.summaryHi;
        this.teachings = "";
        this.explanation = "";
        this.verseCount = chapter.verseCount;
        this.sanskritName = chapter.sanskritName;
        this.englishName = chapter.name;
        this.gujaratiName = chapter.gujaratiName;
        this.summaryHi = chapter.summaryHi;
        this.summaryEn = chapter.summaryEn;
        this.summaryGu = chapter.summaryGu;
    }

    private static String safe(String value) { return value == null ? "" : value; }

    private static int parseChapterNumber(String value) {
        if (value == null) return 0;
        Matcher matcher = Pattern.compile("(\\d+)").matcher(value);
        if (!matcher.find()) return 0;
        try { return Integer.parseInt(matcher.group(1)); }
        catch (NumberFormatException ignored) { return 0; }
    }

    public int getChapterNumber() { return chapterNumber; }
    public String getChapter() { return chapter; }
    public String getTitle() { return title; }
    public String getIntroduction() { return introduction; }
    public String getTeachings() { return teachings; }
    public String getExplanation() { return explanation; }
    public int getVerseCount() { return verseCount; }
    public String getSanskritName() { return sanskritName; }
    public String getEnglishName() { return englishName; }
    public String getGujaratiName() { return gujaratiName; }

    public String getSummary(int language) {
        if (language == 0) return "";
        if (language == 1) return summaryHi;
        if (language == 2) return summaryEn;
        return summaryGu;
    }

    public String getDisplayName(int language) {
        if (language == 2) return englishName;
        if (language == 3) return gujaratiName.isEmpty() ? sanskritName : gujaratiName;
        return sanskritName;
    }

    public void setVerseCount(int ignored) { /* Catalog verse counts are immutable. */ }
}
