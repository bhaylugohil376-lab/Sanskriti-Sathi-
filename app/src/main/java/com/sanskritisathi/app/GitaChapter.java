package com.sanskritisathi.app;

public final class GitaChapter {
    public final int number;
    public final String name;
    public final String sanskritName;
    public final String gujaratiName;
    public final int verseCount;
    public final String summaryHi;
    public final String summaryEn;
    public final String summaryGu;

    public GitaChapter(int number, String name, String sanskritName, String gujaratiName, int verseCount,
                       String summaryHi, String summaryEn, String summaryGu) {
        this.number = number;
        this.name = name;
        this.sanskritName = sanskritName;
        this.gujaratiName = gujaratiName;
        this.verseCount = verseCount;
        this.summaryHi = summaryHi;
        this.summaryEn = summaryEn;
        this.summaryGu = summaryGu;
    }
}
