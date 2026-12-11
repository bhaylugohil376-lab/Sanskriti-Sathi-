package com.sanskritisathi.app;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Gita {
    private static final String[] CHAPTER_NAMES_HI = {
            "अर्जुन विषाद योग", "सांख्य योग", "कर्म योग", "ज्ञान कर्म संन्यास योग",
            "कर्म संन्यास योग", "ध्यान योग", "ज्ञान विज्ञान योग", "अक्षर ब्रह्म योग",
            "राजविद्या राजगुह्य योग", "विभूति योग", "विश्वरूप दर्शन योग", "भक्ति योग",
            "क्षेत्र क्षेत्रज्ञ विभाग योग", "गुणत्रय विभाग योग", "पुरुषोत्तम योग",
            "दैवासुर संपद विभाग योग", "श्रद्धात्रय विभाग योग", "मोक्ष संन्यास योग"
    };
    private static final String[] CHAPTER_NAMES_GU = {
            "અર્જુન વિષાદ યોગ", "સાંખ્ય યોગ", "કર્મ યોગ", "જ્ઞાન કર્મ સંન્યાસ યોગ",
            "કર્મ સંન્યાસ યોગ", "ધ્યાન યોગ", "જ્ઞાન વિજ્ઞાન યોગ", "અક્ષર બ્રહ્મ યોગ",
            "રાજવિદ્યા રાજગુહ્ય યોગ", "વિભૂતિ યોગ", "વિશ્વરૂપ દર્શન યોગ", "ભક્તિ યોગ",
            "ક્ષેત્ર ક્ષેત્રજ્ઞ વિભાગ યોગ", "ગુણત્રય વિભાગ યોગ", "પુરુષોત્તમ યોગ",
            "દૈવાસુર સંપદ વિભાગ યોગ", "શ્રદ્ધાત્રય વિભાગ યોગ", "મોક્ષ સંન્યાસ યોગ"
    };

    private final int chapterNumber;
    private final String chapter;
    private final String title;
    private final String introduction;
    private final String teachings;
    private final String explanation;
    private final int verseCount;
    private final String sanskritName;
    private final String englishName;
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

    public String getSummary(int language) {
        if (language == 0) return sanskritName;
        if (language == 1) return summaryHi;
        if (language == 2) return summaryEn;
        return summaryGu;
    }

    public String getDisplayName(int language) {
        int index = chapterNumber - 1;
        if (language == 2) return englishName;
        if (language == 1 && index >= 0 && index < CHAPTER_NAMES_HI.length)
            return CHAPTER_NAMES_HI[index];
        if (language == 3 && index >= 0 && index < CHAPTER_NAMES_GU.length)
            return CHAPTER_NAMES_GU[index];
        return sanskritName;
    }

    public void setVerseCount(int ignored) { /* Catalog verse counts are immutable. */ }
}
