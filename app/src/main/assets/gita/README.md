# Bhagavad Gita content data

This directory is the canonical, offline-first source for the Gita reader.

- `gita_catalog.json` defines the 18 chapter names and canonical verse counts (700 total).
- Each verse record must include the original Sanskrit (`sa`), a complete translation (`hi`, `en`, `gu`), and clear explanatory meanings (`meaning_hi`, `meaning_en`, `meaning_gu`).
- Verse numbering is chapter-local and must be contiguous from 1 through the chapter's declared count.
- Do not mark the Gita complete until every required field for all 700 records is present and validated.
- Translation text must be reviewed against a consistent source/edition. Avoid silently mixing translations from incompatible editions.
- Keep source/edition and translator attribution in the dataset metadata before shipping.

**Current status:** catalog only. The 700 verse texts and translations have not yet been populated. This prevents the app from presenting chapter summaries as if they were the complete scripture.
