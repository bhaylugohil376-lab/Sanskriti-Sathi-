# Bhagavad Gita offline corpus

Canonical content file: `gita_verses.json`

- 18 chapters, canonical 700-verse numbering.
- `sa`: Sanskrit Devanagari original.
- `hi`: Hindi translation.
- `en`: English translation.
- `gu`: Gujarati translation (not yet populated).
- `meaning_hi`, `meaning_en`, `meaning_gu`: verse-level plain-language explanations (not yet populated).
- `transliteration`: IAST transliteration.

## Current verified coverage

| Field | Records populated |
|---|---:|
| Sanskrit | 700 / 700 |
| Hindi | 700 / 700 |
| English | 700 / 700 |
| Gujarati | 0 / 700 |
| Hindi explanation | 0 / 700 |
| English explanation | 0 / 700 |
| Gujarati explanation | 0 / 700 |

Do not describe this as a complete four-language edition until Gujarati and all three explanation fields are reviewed and populated. The Android reader deliberately shows an unavailable message for missing fields instead of inventing content.

## Attribution and source

Sanskrit verses and selected Hindi/English translation records are sourced from the public-domain-dedicated Gita Initiative dataset:
https://github.com/gita/gita

The English records use Shri Purohit Swami's translation; the Hindi records use Swami Tejomayananda's translation. The upstream repository is distributed under The Unlicense. Retain attribution and verify individual translator rights/edition details before commercial distribution.

The chapter/verse selection uses the 700-verse chapter counts in the app catalog; the extra 13.1 variant found in some 701-record datasets is excluded to preserve the requested 700-verse numbering.
