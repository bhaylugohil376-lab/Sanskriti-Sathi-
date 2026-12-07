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
    private int verseCount;

    public Gita(String chapter, String title, String introduction,
                String teachings, String explanation) {
        this(parseChapterNumber(chapter), chapter, title, introduction,
                teachings, explanation, 0);
    }

    public Gita(int chapterNumber, String chapter, String title,
                String introduction, String teachings, String explanation,
                int verseCount) {
        this.chapterNumber = chapterNumber;
        this.chapter = chapter == null ? "" : chapter;
        this.title = title == null ? "" : title;
        this.introduction = introduction == null ? "" : introduction;
        this.teachings = teachings == null ? "" : teachings;
        this.explanation = explanation == null ? "" : explanation;
        this.verseCount = Math.max(0, verseCount);
    }

    private static int parseChapterNumber(String value) {
        if (value == null) return 0;
        Matcher matcher = Pattern.compile("(\\d+)").matcher(value);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    public int getChapterNumber() { return chapterNumber; }
    public String getChapter() { return chapter; }
    public String getTitle() { return title; }
    public String getIntroduction() { return introduction; }
    public String getTeachings() { return teachings; }
    public String getExplanation() { return explanation; }
    public int getVerseCount() { return verseCount; }

    public void setVerseCount(int verseCount) {
        this.verseCount = Math.max(0, verseCount);
    }
}
