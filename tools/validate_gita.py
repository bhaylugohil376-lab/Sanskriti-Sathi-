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

    artwork = [ASSET_DIR.parent.parent / "res" / "drawable" / f"gita_chapter_{chapter:02d}.xml"
               for chapter in range(1, 19)]
    missing_artwork = [path.name for path in artwork if not path.is_file()]
    if missing_artwork:
        fail(f"missing chapter artwork: {missing_artwork}")
    artwork_contents = [path.read_text(encoding="utf-8") for path in artwork]
    if len(set(artwork_contents)) != 18:
        fail("each chapter must have a distinct illustration asset")
    if any("undefined" in content for content in artwork_contents):
        fail("chapter illustration contains an invalid path definition")

    search_screen = ROOT / "app/src/main/java/com/sanskritisathi/app/GitaSearchActivity.java"
    if not search_screen.is_file():
        fail("offline Gita search activity is missing")
    reader_source = (ROOT / "app/src/main/java/com/sanskritisathi/app/GitaVerseReaderActivity.java").read_text(encoding="utf-8")
    if "GitaNotes" not in reader_source or "editCurrentNote" not in reader_source:
        fail("verse-level personal notes are not wired into the reader")

    print("PASS: 18 chapters, 700 canonical verse keys, and 18 distinct chapter illustrations validated.")
    print("Verified populated fields:", coverage)
    print("Missing translations/explanations remain blank and are rendered as unavailable.")

if __name__ == "__main__":
    main()
