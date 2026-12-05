# Bhagavad Gita text data

The Sanskrit verse text and IAST transliteration in `app/src/main/assets/gita_verses.json` are adapted from [AdiyogiArts/gita-json](https://github.com/AdiyogiArts/gita-json), file `base.json` (MIT License; Copyright (c) 2024 Adiyogi Arts). Chapter names and Hindi chapter summaries are adapted from [gita/gita](https://github.com/gita/gita), file `data/chapters.json` (Unlicense).

The dataset intentionally excludes all video URL fields. Sanskrit verse text is ancient public-domain scripture.

**Verse numbering:** The source corpus numbers Arjuna's introductory question in chapter 13 as 13.1. This question is omitted from the conventional 700-verse numbering and the remaining chapter 13 verses are shifted down by one. Some editions number that introductory question separately and report 701 verses.

The bundled reader currently provides Sanskrit text, IAST transliteration, and Hindi chapter summaries. Per-verse Hindi/Gujarati/English translations and commentary are not yet bundled; do not treat the existing chapter summaries as verse translations.
