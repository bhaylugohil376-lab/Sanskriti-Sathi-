# Bhagavad Gita offline corpus

Canonical content file: `gita_verses.json`

- 18 chapters, canonical 700-verse numbering.
- `sa`: Sanskrit Devanagari original (700/700).
- `hi`: Hindi translation (700/700).
- `en`: English translation (700/700).
- `gu`: Gujarati translation (320/700).
- `meaning_hi`: Hindi plain-language explanations (700/700).
- `meaning_en`: English plain-language explanations (659/700).
- `meaning_gu`: Gujarati plain-language explanations (320/700).
- `transliteration`: IAST transliteration.

## Current verified coverage

| Field | Records populated |
|---|---:|
| Sanskrit | 700 / 700 |
| Hindi | 700 / 700 |
| English | 700 / 700 |
| Gujarati | 320 / 700 |
| Hindi explanation | 700 / 700 |
| English explanation | 659 / 700 |
| Gujarati explanation | 320 / 700 |

This is not yet a complete four-language edition. Missing fields remain explicitly blank and must not be treated as complete. The Android reader shows an unavailable message for missing fields rather than inventing content.

## Attribution and source

Sanskrit verses and selected Hindi/English translation records are sourced from:
https://github.com/gita/gita

The English records use Shri Purohit Swami's translation; the Hindi records use Swami Tejomayananda's translation. The upstream repository is distributed under The Unlicense. Retain attribution and verify individual translator rights/edition details before commercial distribution.

The chapter/verse selection uses the 700-verse chapter counts in the app catalog; the extra 13.1 variant found in some 701-record datasets is excluded to preserve the requested 700-verse numbering.
