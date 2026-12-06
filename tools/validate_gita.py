#!/usr/bin/env python3
"""Validate Bhagavad Gita JSON completeness before release."""
import json
import sys
from pathlib import Path

CATALOG = Path(__file__).resolve().parents[1] / "app/src/main/assets/gita/gita_catalog.json"
VERSES = CATALOG.with_name("gita_verses.json")
LANG_FIELDS = ("sa", "hi", "en", "gu", "meaning_hi", "meaning_en", "meaning_gu")

def fail(message):
    print("FAIL:", message)
    raise SystemExit(1)

def main():
    catalog = json.loads(CATALOG.read_text(encoding="utf-8"))
    chapters = catalog.get("chapters", [])
    if len(chapters) != 18:
        fail(f"expected 18 chapters, found {len(chapters)}")
    expected = sum(int(ch["verse_count"]) for ch in chapters)
    if expected != 700 or catalog.get("total_verses") != 700:
        fail(f"catalog must total 700 verses; found {expected}")
    if not VERSES.exists():
        fail("gita_verses.json is not populated yet; scripture content is incomplete")
    verses = json.loads(VERSES.read_text(encoding="utf-8"))
    if not isinstance(verses, list):
        fail("gita_verses.json must contain a JSON array")
    expected_pairs = {(ch["chapter"], n) for ch in chapters for n in range(1, ch["verse_count"] + 1)}
    actual_pairs = set()
    for item in verses:
        pair = (item.get("chapter"), item.get("verse"))
        if pair in actual_pairs:
            fail(f"duplicate verse {pair[0]}:{pair[1]}")
        actual_pairs.add(pair)
        for field in LANG_FIELDS:
            if not isinstance(item.get(field), str) or not item[field].strip():
                fail(f"missing {field} for verse {pair[0]}:{pair[1]}")
    missing = expected_pairs - actual_pairs
    extra = actual_pairs - expected_pairs
    if missing:
        fail(f"{len(missing)} expected verses missing; first missing: {sorted(missing)[:5]}")
    if extra:
        fail(f"unexpected verse keys: {sorted(extra)[:5]}")
    print("PASS: all 700 verses contain Sanskrit, Hindi, English, Gujarati, and explanatory meanings.")

if __name__ == "__main__":
    main()
