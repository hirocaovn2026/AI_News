"""Pure English RSS extractive summarizer with strict article count and page budgets."""

from __future__ import annotations

import re
from typing import List, Optional, Sequence, Tuple

from pydantic import BaseModel

from config import (
    MAX_ARTICLES_PER_TOPIC,
    MAX_KEY_POINTS,
    MAX_KEY_POINT_CHARS,
    MAX_SUMMARY_CHARS,
    MAX_TITLE_CHARS,
    TopicConfig,
)
from rss_fetcher import RawArticle


SENTENCE_SPLIT_RE = re.compile(r"(?<=[.!?])\s+")
NORMALIZE_RE = re.compile(r"[^a-z0-9]+")


class NewsArticle(BaseModel):
    """Final serialized article stored in daily_digest.json and read by the Android app."""

    id: str
    topic_id: str
    rank: int
    source_name: str
    source_url: str
    image_url: Optional[str] = None
    published_at: str
    read_minutes: int
    title: str
    summary: str
    key_points: List[str]
    why_it_matters: str = ""


class TopicDigest(BaseModel):
    """Serialized topic section containing at most 10 English articles."""

    id: str
    name: str
    description: str
    accent_hex: str
    overview: str
    article_count: int
    articles: List[NewsArticle]


def truncate_cleanly(text: str, max_chars: int) -> str:
    """Truncate text within max_chars at sentence or word boundaries."""
    cleaned = re.sub(r"[ \t]+", " ", (text or "").strip())
    cleaned = re.sub(r"\n{3,}", "\n\n", cleaned)
    if len(cleaned) <= max_chars:
        return cleaned

    slice_ = cleaned[: max_chars - 1]
    last_sentence = max(slice_.rfind("."), slice_.rfind("!"), slice_.rfind("?"))
    if last_sentence >= int(max_chars * 0.65):
        return slice_[: last_sentence + 1].strip()

    last_space = slice_.rfind(" ")
    if last_space >= int(max_chars * 0.5):
        return slice_[:last_space].rstrip(" ,;:-") + "…"
    return slice_.strip() + "…"


def estimate_read_minutes(summary: str, key_points: Sequence[str], why_it_matters: str = "") -> int:
    """Estimate compact reading time; bounded to 1-2 minutes for <=2 mobile pages."""
    total_words = len((summary + " " + " ".join(key_points) + " " + why_it_matters).split())
    return 1 if total_words <= 175 else 2


def _normalize_for_match(text: str) -> str:
    return NORMALIZE_RE.sub(" ", (text or "").lower()).strip()


def _extract_summary_and_points(title: str, raw_summary: str) -> Tuple[str, List[str]]:
    """Format RSS excerpt into 1-2 short paragraphs and up to 3 non-redundant takeaways."""
    cleaned_raw = re.sub(r"[ \t]+", " ", (raw_summary or "").strip())
    cleaned_raw = re.sub(r"\n+", " ", cleaned_raw).strip()
    if not cleaned_raw:
        return truncate_cleanly(title, MAX_SUMMARY_CHARS), []

    raw_sentences = [
        s.strip() for s in SENTENCE_SPLIT_RE.split(cleaned_raw) if len(s.strip()) >= 20
    ]

    norm_title = _normalize_for_match(title)
    distinct_sentences: List[str] = []
    seen_norms: set[str] = set()
    for sentence in raw_sentences:
        norm_s = _normalize_for_match(sentence)
        if not norm_s or norm_s in seen_norms:
            continue
        seen_norms.add(norm_s)
        distinct_sentences.append(sentence)

    # Drop a leading sentence that simply echoes the headline if richer sentences follow.
    body_sentences = [
        s for s in distinct_sentences if _normalize_for_match(s) != norm_title
    ]
    chosen = body_sentences if body_sentences else distinct_sentences

    if not chosen:
        summary_text = cleaned_raw
    elif len(chosen) >= 4:
        first_para = " ".join(chosen[:2])
        second_para = " ".join(chosen[2:5])
        summary_text = f"{first_para}\n\n{second_para}"
    else:
        summary_text = " ".join(chosen)

    summary_budgeted = truncate_cleanly(summary_text, MAX_SUMMARY_CHARS)

    # Only add bullet takeaways when the source contains >= 3 distinct body sentences,
    # avoiding repetitive single-line headline mirrors.
    key_points: List[str] = []
    if len(chosen) >= 3:
        for sentence in chosen[:MAX_KEY_POINTS]:
            bullet = truncate_cleanly(sentence, MAX_KEY_POINT_CHARS)
            if bullet and _normalize_for_match(bullet) != norm_title:
                key_points.append(bullet)

    return summary_budgeted, key_points[:MAX_KEY_POINTS]


def summarize_topic(
    topic: TopicConfig,
    candidates: Sequence[RawArticle],
    max_articles: int = MAX_ARTICLES_PER_TOPIC,
) -> TopicDigest:
    """Create concise, budget-enforced English RSS digest for up to 10 top stories."""
    if not candidates:
        return TopicDigest(
            id=topic.id,
            name=topic.name,
            description=topic.description,
            accent_hex=topic.accent_hex,
            overview=f"No fresh {topic.name} stories available in this update.",
            article_count=0,
            articles=[],
        )

    capped_limit = min(max_articles, MAX_ARTICLES_PER_TOPIC)
    selected = list(candidates[:capped_limit])
    articles: List[NewsArticle] = []

    for rank, cand in enumerate(selected, start=1):
        title = truncate_cleanly(cand.title, MAX_TITLE_CHARS)
        summary, key_points = _extract_summary_and_points(title, cand.raw_summary)

        articles.append(
            NewsArticle(
                id=cand.id,
                topic_id=topic.id,
                rank=rank,
                source_name=cand.source_name,
                source_url=cand.url,
                image_url=cand.image_url,
                published_at=cand.published_at.isoformat(),
                read_minutes=estimate_read_minutes(summary, key_points),
                title=title,
                summary=summary,
                key_points=key_points,
                why_it_matters="",
            )
        )

    unique_sources: List[str] = []
    for article in articles:
        if article.source_name not in unique_sources:
            unique_sources.append(article.source_name)
        if len(unique_sources) >= 3:
            break

    sources_label = ", ".join(unique_sources)
    overview = truncate_cleanly(
        f"Top {len(articles)} {topic.name} stories curated from {sources_label}."
        if sources_label
        else f"Top {len(articles)} {topic.name} updates.",
        320,
    )

    return TopicDigest(
        id=topic.id,
        name=topic.name,
        description=topic.description,
        accent_hex=topic.accent_hex,
        overview=overview,
        article_count=len(articles),
        articles=articles,
    )
