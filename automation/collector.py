import hashlib
import json
from dataclasses import dataclass
from pathlib import Path
from typing import List
from bs4 import BeautifulSoup
import feedparser
import httpx


@dataclass
class RawNewsItem:
    item_id: str
    title: str
    summary: str
    source_name: str
    source_url: str
    category_id: str
    published_date: str
    exam_tags: List[str]


def _stable_id(url: str, title: str) -> str:
    digest = hashlib.sha256(f"{url}|{title}".encode("utf-8")).hexdigest()[:12]
    return f"auto_{digest}"


def load_sources(config_path: Path | None = None) -> list[dict]:
    path = config_path or (Path(__file__).resolve().parent / "sources_config.json")
    with path.open("r", encoding="utf-8") as handle:
        return json.load(handle).get("sources", [])


def fetch_rss_items(limit_per_source: int = 5) -> List[RawNewsItem]:
    """Fetches and deduplicates candidate news items from verified official RSS feeds."""
    sources = load_sources()
    collected: List[RawNewsItem] = []
    seen_ids: set[str] = set()

    with httpx.Client(timeout=15.0, follow_redirects=True) as client:
        for src in sources:
            url = src["url"]
            try:
                resp = client.get(url, headers={"User-Agent": "SFCurrentAffairsBot/1.0"})
                resp.raise_for_status()
            except Exception:
                continue

            if url.endswith(".xml") or "Rss" in url or "rss" in url:
                parsed = feedparser.parse(resp.text)
                for entry in parsed.entries[:limit_per_source]:
                    title = BeautifulSoup(entry.get("title", ""), "html.parser").get_text(" ", strip=True)
                    summary = BeautifulSoup(
                        entry.get("summary", entry.get("description", "")), "html.parser"
                    ).get_text(" ", strip=True)
                    link = entry.get("link", url)
                    pub = entry.get("published", "")[:10]
                    item_id = _stable_id(link, title)
                    if not title or item_id in seen_ids:
                        continue
                    seen_ids.add(item_id)
                    collected.append(
                        RawNewsItem(
                            item_id=item_id,
                            title=title,
                            summary=summary[:3000],
                            source_name=src["name"],
                            source_url=link,
                            category_id=src.get("category_id", "NATIONAL"),
                            published_date=pub,
                            exam_tags=src.get("exam_tags", ["UPSC", "BPSC", "SSC"]),
                        )
                    )
            else:
                soup = BeautifulSoup(resp.text, "html.parser")
                links = soup.find_all("a", href=True)[:limit_per_source]
                for anchor in links:
                    text = anchor.get_text(" ", strip=True)
                    if len(text) < 25:
                        continue
                    href = anchor["href"]
                    item_id = _stable_id(href, text)
                    if item_id in seen_ids:
                        continue
                    seen_ids.add(item_id)
                    collected.append(
                        RawNewsItem(
                            item_id=item_id,
                            title=text[:240],
                            summary=text,
                            source_name=src["name"],
                            source_url=href if href.startswith("http") else url,
                            category_id=src.get("category_id", "STATE_GK"),
                            published_date="",
                            exam_tags=src.get("exam_tags", ["BPSC"]),
                        )
                    )
    return collected
