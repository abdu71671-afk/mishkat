#!/usr/bin/env python3
"""
Builds the verified offline SQLite database for Mishkat (مِشْكاة) strictly from
Quran Foundation API v4 (https://api.quran.com/api/v4/):
  - Chapters metadata (114 surahs)
  - Verified Uthmani script text (text_uthmani, kept 100% verbatim)
  - Plain Imlaei search index (text_imlaei with diacritics removed ONLY for search)
  - Verified Tafsir Al-Muyassar (resource_id=16, HTML tags stripped only)

Outputs:
  - app/src/main/assets/databases/mishkat_quran_v1.db
  - app/src/main/assets/databases/mishkat_quran_v1.sha256

Zero AI-generated Quran text, diacritics, or tafsir.
"""

import concurrent.futures
import hashlib
import html
import json
import os
import re
import sqlite3
import sys
import time
import urllib.request

BASE_URL = "https://api.quran.com/api/v4"
USER_AGENT = "Mozilla/5.0 (compatible; Google-Agent; +https://developers.google.com/crawling/docs/crawlers-fetchers/google-agent)"
TAFSIR_RESOURCE_ID = 16
TAFSIR_SOURCE_NAME = "التفسير الميسر — مجمع الملك فهد"

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.dirname(SCRIPT_DIR)
OUT_DIR = os.path.join(PROJECT_ROOT, "app", "src", "main", "assets", "databases")
DB_PATH = os.path.join(OUT_DIR, "mishkat_quran_v1.db")
SHA_PATH = os.path.join(OUT_DIR, "mishkat_quran_v1.sha256")

DIACRITICS_RE = re.compile(r"[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06DC\u06DF-\u06E8\u06EA-\u06ED]")
HTML_TAG_RE = re.compile(r"<[^>]+>")


def normalize_for_search(text: str) -> str:
    """Normalizes Arabic text strictly for the hidden search index column."""
    if not text:
        return ""
    s = DIACRITICS_RE.sub("", text)
    s = s.replace("ٱ", "ا").replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
    s = s.replace("ى", "ي").replace("ة", "ه").replace("ـ", "")
    s = re.sub(r"\s+", " ", s).strip()
    return s


def strip_html(text: str) -> str:
    if not text:
        return ""
    cleaned = HTML_TAG_RE.sub("", text)
    cleaned = html.unescape(cleaned)
    return re.sub(r"\s+", " ", cleaned).strip()


def fetch_json(url: str, retries: int = 4) -> dict:
    last_err = None
    for attempt in range(retries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
            with urllib.request.urlopen(req, timeout=25) as resp:
                return json.loads(resp.read().decode("utf-8"))
        except Exception as e:
            last_err = e
            time.sleep(0.8 * (attempt + 1))
    raise RuntimeError(f"Failed to fetch {url} after {retries} attempts: {last_err}")


def fetch_chapter_data(chapter: dict):
    chapter_id = chapter["id"]
    # Fetch all verses (paginated)
    verses = []
    page = 1
    while True:
        url = (
            f"{BASE_URL}/verses/by_chapter/{chapter_id}"
            f"?fields=text_uthmani,text_imlaei&per_page=300&page={page}"
        )
        data = fetch_json(url)
        verses.extend(data.get("verses", []))
        pagination = data.get("pagination", {})
        next_page = pagination.get("next_page")
        if not next_page:
            break
        page = next_page

    # Fetch Tafsir Al-Muyassar (paginated)
    tafsirs_by_key = {}
    t_page = 1
    while True:
        t_url = (
            f"{BASE_URL}/tafsirs/{TAFSIR_RESOURCE_ID}/by_chapter/{chapter_id}"
            f"?per_page=300&page={t_page}"
        )
        t_data = fetch_json(t_url)
        for item in t_data.get("tafsirs", []):
            key = item.get("verse_key")
            if key:
                tafsirs_by_key[key] = strip_html(item.get("text", ""))
        pagination = t_data.get("pagination", {})
        next_page = pagination.get("next_page")
        if not next_page:
            break
        t_page = next_page

    return chapter_id, verses, tafsirs_by_key


def create_schema(conn: sqlite3.Connection):
    cur = conn.cursor()
    cur.executescript(
        """
        DROP TABLE IF EXISTS surahs;
        DROP TABLE IF EXISTS ayahs;
        DROP TABLE IF EXISTS tafsirs;
        DROP TABLE IF EXISTS bookmarks;
        DROP TABLE IF EXISTS tadabbur_notes;
        DROP TABLE IF EXISTS hifz_reviews;

        CREATE TABLE surahs (
            id INTEGER NOT NULL PRIMARY KEY,
            arabicName TEXT NOT NULL,
            revelationType TEXT NOT NULL,
            ayahCount INTEGER NOT NULL,
            startPage INTEGER NOT NULL,
            themeRibbonArabic TEXT NOT NULL
        );

        CREATE TABLE ayahs (
            id INTEGER NOT NULL PRIMARY KEY,
            surahId INTEGER NOT NULL,
            ayahNumber INTEGER NOT NULL,
            textUthmani TEXT NOT NULL,
            textImlaeiForSearch TEXT NOT NULL,
            pageNumber INTEGER NOT NULL,
            juzNumber INTEGER NOT NULL,
            hizbQuarter INTEGER NOT NULL
        );
        CREATE INDEX index_ayahs_surahId ON ayahs(surahId);
        CREATE INDEX index_ayahs_pageNumber ON ayahs(pageNumber);
        CREATE INDEX index_ayahs_juzNumber ON ayahs(juzNumber);
        CREATE UNIQUE INDEX index_ayahs_surahId_ayahNumber ON ayahs(surahId, ayahNumber);

        CREATE TABLE tafsirs (
            id INTEGER NOT NULL PRIMARY KEY,
            ayahId INTEGER NOT NULL,
            sourceName TEXT NOT NULL,
            textArabic TEXT NOT NULL
        );
        CREATE INDEX index_tafsirs_ayahId ON tafsirs(ayahId);

        CREATE TABLE bookmarks (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            surahId INTEGER NOT NULL,
            ayahNumber INTEGER NOT NULL,
            pageNumber INTEGER NOT NULL,
            colorTag TEXT NOT NULL,
            isKhatmahMarker INTEGER NOT NULL,
            createdAtMillis INTEGER NOT NULL
        );
        CREATE INDEX index_bookmarks_surahId_ayahNumber ON bookmarks(surahId, ayahNumber);

        CREATE TABLE tadabbur_notes (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            surahId INTEGER NOT NULL,
            ayahNumber INTEGER NOT NULL,
            noteText TEXT NOT NULL,
            createdAtMillis INTEGER NOT NULL,
            updatedAtMillis INTEGER NOT NULL
        );
        CREATE INDEX index_tadabbur_notes_surahId_ayahNumber ON tadabbur_notes(surahId, ayahNumber);

        CREATE TABLE hifz_reviews (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            surahId INTEGER NOT NULL,
            ayahNumber INTEGER NOT NULL,
            errorCount INTEGER NOT NULL,
            stageDays INTEGER NOT NULL,
            nextReviewAtMillis INTEGER NOT NULL,
            lastReviewedAtMillis INTEGER NOT NULL
        );
        CREATE INDEX index_hifz_reviews_nextReviewAtMillis ON hifz_reviews(nextReviewAtMillis);
        """
    )
    conn.commit()


def compute_sha256(path: str) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    if os.path.exists(DB_PATH):
        os.remove(DB_PATH)

    print("Fetching 114 chapters from Quran Foundation API v4...")
    chapters_data = fetch_json(f"{BASE_URL}/chapters?language=ar")
    chapters = sorted(chapters_data.get("chapters", []), key=lambda c: c["id"])
    if len(chapters) != 114:
        raise RuntimeError(f"Expected 114 chapters, got {len(chapters)}")

    print("Fetching verified verses & Tafsir Al-Muyassar for all 114 surahs...")
    results = {}
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        future_map = {pool.submit(fetch_chapter_data, ch): ch["id"] for ch in chapters}
        done = 0
        for fut in concurrent.futures.as_completed(future_map):
            cid, verses, tafsirs = fut.result()
            results[cid] = (verses, tafsirs)
            done += 1
            if done % 20 == 0 or done == 114:
                print(f"  Progress: {done}/114 surahs")

    conn = sqlite3.connect(DB_PATH)
    create_schema(conn)
    cur = conn.cursor()

    total_ayahs = 0
    total_tafsirs = 0

    for ch in chapters:
        cid = ch["id"]
        arabic_name = ch.get("name_arabic", "").strip()
        rev_place = ch.get("revelation_place", "")
        revelation_type = "مكية" if rev_place == "makkah" else "مدنية"
        ayah_count = int(ch.get("verses_count", 0))
        pages = ch.get("pages", [1])
        start_page = int(pages[0]) if pages else 1

        cur.execute(
            """
            INSERT INTO surahs (id, arabicName, revelationType, ayahCount, startPage, themeRibbonArabic)
            VALUES (?, ?, ?, ?, ?, ?)
            """,
            (cid, arabic_name, revelation_type, ayah_count, start_page, ""),
        )

        verses, tafsirs_by_key = results[cid]
        for v in verses:
            vid = int(v["id"])
            vnum = int(v["verse_number"])
            vkey = v["verse_key"]
            text_uthmani = v.get("text_uthmani", "")
            text_imlaei = v.get("text_imlaei", "")
            search_norm = normalize_for_search(text_imlaei or text_uthmani)
            page_num = int(v.get("page_number", start_page))
            juz_num = int(v.get("juz_number", 1))
            hizb_quarter = int(v.get("rub_el_hizb_number", 1))

            cur.execute(
                """
                INSERT INTO ayahs (id, surahId, ayahNumber, textUthmani, textImlaeiForSearch, pageNumber, juzNumber, hizbQuarter)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (vid, cid, vnum, text_uthmani, search_norm, page_num, juz_num, hizb_quarter),
            )
            total_ayahs += 1

            tafsir_text = tafsirs_by_key.get(vkey, "")
            if tafsir_text:
                cur.execute(
                    """
                    INSERT INTO tafsirs (id, ayahId, sourceName, textArabic)
                    VALUES (?, ?, ?, ?)
                    """,
                    (vid, vid, TAFSIR_SOURCE_NAME, tafsir_text),
                )
                total_tafsirs += 1

    conn.commit()
    conn.execute("VACUUM")
    conn.close()

    if len(chapters) != 114 or total_ayahs != 6236:
        raise RuntimeError(
            f"Integrity check failed! surahs={len(chapters)}, ayahs={total_ayahs}"
        )

    sha256 = compute_sha256(DB_PATH)
    with open(SHA_PATH, "w", encoding="utf-8") as f:
        f.write(sha256 + "\n")

    size_mb = os.path.getsize(DB_PATH) / (1024 * 1024)
    print(f"SUCCESS: {DB_PATH}")
    print(f"  Surahs: {len(chapters)}")
    print(f"  Ayahs:  {total_ayahs}")
    print(f"  Tafsirs (Al-Muyassar): {total_tafsirs}")
    print(f"  Size:   {size_mb:.2f} MB")
    print(f"  SHA256: {sha256}")


if __name__ == "__main__":
    main()
