# Bhagavad Gita offline corpus

Canonical content file: `gita_verses.json`

- 18 chapters, canonical 700-verse numbering.
- `sa`: Sanskrit Devanagari original.
- `hi`: Hindi translation.
- `en`: English translation.
- `gu`: Gujarati translation (chapter 1, all of chapter 2, and verses 3.1–3.20 populated; remaining verses pending).
- `meaning_hi`, `meaning_en`, `meaning_gu`: verse-level plain-language explanations (Gujarati explanations populated for chapter 1 and verses 2.1–2.10; Hindi/English explanations and remaining Gujarati verses pending).
- `transliteration`: IAST transliteration.

## Current verified coverage

| Field | Records populated |
|---|---:|
| Sanskrit | 700 / 700 |
| Hindi | 700 / 700 |
| English | 700 / 700 |
| Gujarati | 139 / 700 |
| Hindi explanation | 82 / 700 |
| English explanation | 82 / 700 |
| Gujarati explanation | 139 / 700 |

Do not describe this as a complete four-language edition yet. Gujarati translation and Gujarati explanation coverage is 139/700; Hindi and English explanations are 82/700 each; remaining Gujarati verses and explanations are incomplete. The Android reader deliberately shows an unavailable message for missing fields instead of inventing content. The Android reader deliberately shows an unavailable message for missing fields instead of inventing content.

## Attribution and source

Sanskrit verses and selected Hindi/English translation records are sourced from the public-domain-dedicated Gita Initiative dataset:
https://github.com/gita/gita

The English records use Shri Purohit Swami's translation; the Hindi records use Swami Tejomayananda's translation. The upstream repository is distributed under The Unlicense. Retain attribution and verify individual translator rights/edition details before commercial distribution.

The chapter/verse selection uses the 700-verse chapter counts in the app catalog; the extra 13.1 variant found in some 701-record datasets is excluded to preserve the requested 700-verse numbering.
