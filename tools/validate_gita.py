#!/usr/bin/env python3
"""Validate the Bhagavad Gita corpus and Chapter 3 Gujarati study coverage."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET_DIR = ROOT / "app/src/main/assets/gita"
EXPECTED_CHAPTER_COUNTS = [47, 72, 43, 42, 29, 47, 30, 28, 34, 42, 55, 20, 34, 27, 20, 24, 28, 78]
CHAPTER_3_REQUIRED_FIELDS = [
    "sa", "sa_gu", "gu", "word_meaning_gu", "explanation_gu",
    "philosophy_gu", "line_by_line_gu", "life_examples_gu",
    "practical_application_gu", "life_lesson_gu", "summary_gu", "meaning_gu",
]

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
    for item in verses:
        pair = (item.get("chapter"), item.get("verse"))
        if pair in actual_pairs:
            fail(f"duplicate verse key {pair}")
        actual_pairs.add(pair)
        if pair not in expected_pairs:
            fail(f"unexpected verse key {pair}")
        if not isinstance(item.get("sa"), str) or not item["sa"].strip():
            fail(f"missing original Sanskrit shloka at verse {pair}")

    if actual_pairs != expected_pairs:
        fail(f"missing verse keys: {len(expected_pairs - actual_pairs)}")

    chapter_3 = [item for item in verses if item.get("chapter") == 3]
    if len(chapter_3) != 43 or {item.get("verse") for item in chapter_3} != set(range(1, 44)):
        fail("Chapter 3 must contain all 43 canonical verses")
    for item in chapter_3:
        pair = (item["chapter"], item["verse"])
        for field in CHAPTER_3_REQUIRED_FIELDS:
            value = item.get(field)
            if not isinstance(value, str) or not value.strip():
                fail(f"missing Chapter 3 field {field} at verse {pair}")

    print("PASS: 18 chapters and all 700 canonical verse keys validated.")
    print("PASS: Chapter 3 has all 43 verses with complete Gujarati study fields.")

if __name__ == "__main__":
    main()
