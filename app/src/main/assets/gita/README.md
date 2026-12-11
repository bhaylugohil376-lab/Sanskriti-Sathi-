# Bhagavad Gita offline corpus

Canonical content file: `gita_verses.json`

- 18 chapters, canonical 700-verse numbering.
- `sa`: Sanskrit Devanagari original (700/700).
- `hi`: Hindi translation (700/700).
- `en`: English translation (700/700).
- `gu`: Gujarati translation (700/700).
- `meaning_hi`: Hindi plain-language explanations (700/700).
- `meaning_en`: English plain-language explanations (697/700).
- `meaning_gu`: Gujarati plain-language explanations (414/700).
- `transliteration`: IAST transliteration.

## Current verified coverage

| Field | Records populated |
|---|---:|
| Sanskrit | 700 / 700 |
| Hindi | 700 / 700 |
| English | 700 / 700 |
| Gujarati | 700 / 700 |
| Hindi explanation | 700 / 700 |
| English explanation | 697 / 700 |
| Gujarati explanation | 414 / 700 |

The verse translations are populated in all four languages; however, Gujarati explanations remain incomplete, and the newly drafted Gujarati translations for Chapters 11–18 require independent review before release. Missing fields remain explicitly blank and must not be treated as complete. The Android reader shows an unavailable message for missing fields rather than inventing content.

## Attribution and source

Sanskrit verses and selected Hindi/English translation records are sourced from:
https://github.com/gita/gita

The English records use Shri Purohit Swami's translation; the Hindi records use Swami Tejomayananda's translation. The upstream repository is distributed under The Unlicense. Retain attribution and verify individual translator rights/edition details before commercial distribution.

Gujarati translations for Chapters 11–18 (286 verses) were newly drafted from the existing English verse text for this branch and have not yet received independent scholarly review. Gujarati explanations for Chapters 11–18 (286 verses) remain blank.\n\nThe chapter/verse selection uses the 700-verse chapter counts in the app catalog; the extra 13.1 variant found in some 701-record datasets is excluded to preserve the requested 700-verse numbering.

## Provenance and commercial-release gate

The repository records the upstream source for the Sanskrit text and the selected Hindi/English translation fields, but it does **not** currently record a verifiable source and redistribution license for the populated Gujarati translations, the verse-level explanation fields, or all translator-specific text. The upstream repository's Unlicense must not be assumed to grant rights to third-party translations or commentary.

Keep the populated Gujarati and explanation fields marked as provenance-unverified until their exact source, translator/publisher, and redistribution permission are documented. Do not represent this corpus as a complete four-language edition, and do not include unverified text in a commercial release until rights are cleared. Missing fields are intentionally blank.


## Separate chapter assets

The offline reader loads one JSON asset per chapter: `chapter_01.json` through `chapter_18.json`. Chapter 1 uses its dedicated verse dataset; Chapters 2–18 are split from the existing 700-verse corpus. The shared `gita_verses.json` is retained as the original consolidated source corpus. Current per-chapter coverage is the source of truth; this README is updated to match the checked chapter assets. Empty language fields remain empty and the reader shows the existing unavailable-content message; no missing translations or explanations are fabricated.
