#!/usr/bin/env python3
"""Validate the bundled Bhagavad Gita corpus and its explicitly declared coverage."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET_DIR = ROOT / "app/src/main/assets/gita"
EXPECTED_CHAPTER_COUNTS = [47, 72, 43, 42, 29, 47, 30, 28, 34, 42, 55, 20, 34, 27, 20, 24, 28, 78]
EXPECTED_COVERAGE = {
    "sa": 700,
    "hi": 700,
    "en": 700,
    "gu": 320,
    "meaning_hi": 700,
    "meaning_en": 659,
    "meaning_gu": 320,
}

def fail(message):
    raise SystemExit("FAIL: " + message)

def main():
    catalog_path = ASSET_DIR / "gita_catalog.json"
    verses_path = ASSET_DIR / "gita_verses.json"
    if not catalog_path.is_file() or not verses_path.is_file():
        fail("Gita catalog or verse corpus is missing")

    catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    verses = json.loads(verses_path.read_text(encoding="utf-8"))
    chapters = catalog.get("chapters")
    if not isinstance(chapters, list) or len(chapters) != 18:
        fail("catalog must contain exactly 18 chapters")
    counts = [int(ch.get("verse_count", 0)) for ch in chapters]
    if counts != EXPECTED_CHAPTER_COUNTS or sum(counts) != 700:
        fail("chapter verse counts do not match the canonical 700-verse edition")
    if catalog.get("total_verses") != 700 or len(verses) != 700:
        fail("corpus must contain exactly 700 verse records")

    expected_pairs = {(chapter, verse) for chapter, count in enumerate(counts, 1)
                      for verse in range(1, count + 1)}
    actual_pairs = set()
    coverage = {field: 0 for field in EXPECTED_COVERAGE}
    for item in verses:
        pair = (item.get("chapter"), item.get("verse"))
        if pair in actual_pairs:
            fail(f"duplicate verse key {pair}")
        actual_pairs.add(pair)
        if pair not in expected_pairs:
            fail(f"unexpected verse key {pair}")
        for field in coverage:
            value = item.get(field)
            if value is not None and not isinstance(value, str):
                fail(f"{field} must be a string at verse {pair}")
            if isinstance(value, str) and value.strip():
                coverage[field] += 1

    if actual_pairs != expected_pairs:
        fail(f"missing verse keys: {len(expected_pairs - actual_pairs)}")
    if coverage != EXPECTED_COVERAGE:
        fail(f"coverage changed; expected {EXPECTED_COVERAGE}, found {coverage}")

    chapter_one = [item for item in verses if item.get("chapter") == 1]
    if len(chapter_one) != 47:
        fail(f"chapter 1 must contain 47 verses, found {len(chapter_one)}")
    short_explanations = [item.get("verse") for item in chapter_one
                          if len((item.get("meaning_hi") or "").strip()) < 700]
    if short_explanations:
        fail(f"chapter 1 has short Hindi explanations for verses: {short_explanations}")

    print("PASS: 18 chapters and all 700 canonical verse keys validated.")
    print("Verified populated fields:", coverage)
    print("Missing translations/explanations remain blank and are rendered as unavailable.")

if __name__ == "__main__":
    main()
