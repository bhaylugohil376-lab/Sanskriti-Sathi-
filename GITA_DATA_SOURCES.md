# Bhagavad Gita text data

The Sanskrit verse text and IAST transliteration in `app/src/main/assets/gita_verses.json` are adapted from [AdiyogiArts/gita-json](https://github.com/AdiyogiArts/gita-json), file `base.json` (MIT License; Copyright (c) 2024 Adiyogi Arts). Chapter names and Hindi chapter summaries are adapted from [gita/gita](https://github.com/gita/gita), file `data/chapters.json` (Unlicense).

## Verse-level translations

All 700 Hindi and English verse translations are from [Hansi Gita Bhawan Trust's 700-verse corpus](https://gitabhawan.org.in/gita/research), publisher: Hansi Gita Bhawan Trust. The Trust states that its English and Hindi translations may be quoted, taught from and built on freely with attribution to Hansi Gita Bhawan Trust and a link to the source page. The app stores that attribution in the bundled JSON and displays it in the Gita reader.

The translations are mapped by the canonical chapter.verse reference. The source corpus and the existing app dataset both contain exactly 700 verses, and every reference matched during integration.

## Gujarati translation status

No Gujarati verse translation is bundled yet. A Gujarati source with clear redistribution rights for this app has not been established. Do not copy a copyrighted translation without permission and do not label machine-generated text as an authoritative published translation.

## Sanskrit and numbering

The Sanskrit verses are ancient public-domain scripture. The bundled reader uses the 700-verse numbering, including 34 verses in chapter 13. Some editions number an additional introductory verse separately and report 701.

The dataset intentionally excludes all video URL fields. No YouTube or video integration is included.
