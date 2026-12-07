# Bhagavad Gita data attribution

The offline reader dataset is derived from the public repository [gita/gita](https://github.com/gita/gita), released under the Unlicense (public domain dedication).

- Sanskrit source and transliteration: `data/verse.json`
- Hindi translation: Swami Ramsukhdas, `data/translation.json`
- English translation: Swami Sivananda, `data/translation.json`
- Source licence: [Unlicense](https://github.com/gita/gita/blob/main/LICENSE)

## 700-verse edition note

The upstream data contains 701 records, including an additional Arjuna question at chapter 13, verse 1. This app's requested 700-verse edition omits that additional record and renumbers the remaining chapter 13 verses from 1 to 34. The other chapter verse counts follow the conventional 700-verse structure.

## Translation coverage

The bundled dataset contains 700 Sanskrit verses, 700 Hindi translations, and 700 English translations. Gujarati translation fields are intentionally empty: no Gujarati translation has been bundled because a redistribution licence has not yet been verified. The reader displays an explicit unavailable message rather than silently substituting another language or inventing a translation.
