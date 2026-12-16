from datetime import datetime, timezone
from typing import Optional
from fastapi import APIRouter, Query
from ..database import get_supabase_admin
from ..schemas import (
    ArticleFeedItem,
    DailyFeedResponse,
    McqFeedItem,
    OneLinerFeedItem,
)

router = APIRouter(prefix="/api/v1", tags=["Public"])


@router.get("/health")
def health_check():
    return {
        "status": "ok",
        "service": "SF Current Affairs API",
        "timestamp_utc": datetime.now(timezone.utc).isoformat(),
    }


@router.get("/feed", response_model=DailyFeedResponse)
def get_daily_feed(
    limit: int = Query(default=30, ge=1, le=100),
    category: Optional[str] = Query(default=None),
    exam: Optional[str] = Query(default=None),
):
    """Returns PUBLISHED articles, MCQs, and one-liners formatted for the Android app."""
    sb = get_supabase_admin()

    article_query = (
        sb.table("current_affairs")
        .select("*, article_translations(*), article_sources(*)")
        .eq("status", "PUBLISHED")
        .order("published_date", desc=True)
        .limit(limit)
    )
    if category:
        article_query = article_query.eq("category_id", category.upper())
    if exam:
        article_query = article_query.contains("exam_tags", [exam.upper()])

    articles_raw = article_query.execute().data or []

    articles: list[ArticleFeedItem] = []
    one_liners: list[OneLinerFeedItem] = []

    for row in articles_raw:
        translations = {t["lang"]: t for t in (row.get("article_translations") or [])}
        en = translations.get("en", {})
        hi = translations.get("hi", {})
        sources = row.get("article_sources") or []
        first_src = sources[0] if sources else {}

        articles.append(
            ArticleFeedItem(
                id=row["id"],
                date=str(row["published_date"]),
                category=row["category_id"],
                title_en=en.get("title", ""),
                title_hi=hi.get("title", en.get("title", "")),
                summary_points_en=en.get("summary_points", []),
                summary_points_hi=hi.get("summary_points", []),
                detailed_notes_en=en.get("detailed_explanation", ""),
                detailed_notes_hi=hi.get("detailed_explanation", ""),
                source_name=first_src.get("source_name", "Verified Source"),
                source_url=first_src.get("source_url", ""),
                status="PUBLISHED",
            )
        )
        if en.get("one_liner"):
            one_liners.append(
                OneLinerFeedItem(
                    id=f"ol_{row['id']}",
                    date=str(row["published_date"]),
                    category=row["category_id"],
                    text_en=en.get("one_liner", ""),
                    text_hi=hi.get("one_liner", en.get("one_liner", "")),
                    status="PUBLISHED",
                )
            )

    mcq_raw = (
        sb.table("mcq_questions")
        .select("*, mcq_options(*)")
        .eq("status", "PUBLISHED")
        .order("published_date", desc=True)
        .limit(limit * 2)
        .execute()
        .data
        or []
    )

    mcqs: list[McqFeedItem] = []
    for q in mcq_raw:
        opts = sorted(q.get("mcq_options") or [], key=lambda o: o["option_index"])
        if len(opts) < 4:
            continue
        correct_idx = next((o["option_index"] for o in opts if o.get("is_correct")), 0)
        mcqs.append(
            McqFeedItem(
                id=q["id"],
                article_id=q.get("article_id"),
                date=str(q["published_date"]),
                category=q["category_id"],
                question_en=q["question_en"],
                question_hi=q["question_hi"],
                options_en=[o["option_text_en"] for o in opts[:4]],
                options_hi=[o["option_text_hi"] for o in opts[:4]],
                correct_index=correct_idx,
                explanation_en=q.get("explanation_en", ""),
                explanation_hi=q.get("explanation_hi", ""),
                status="PUBLISHED",
            )
        )

    return DailyFeedResponse(
        generated_at=datetime.now(timezone.utc).isoformat(),
        articles=articles,
        mcqs=mcqs,
        one_liners=one_liners,
    )


@router.get("/mock-tests")
def list_mock_tests():
    sb = get_supabase_admin()
    rows = sb.table("mock_tests").select("*").eq("status", "PUBLISHED").execute().data or []
    return {"mock_tests": rows}


@router.get("/magazines")
def list_monthly_magazines():
    sb = get_supabase_admin()
    rows = (
        sb.table("pdf_documents")
        .select("*")
        .eq("status", "PUBLISHED")
        .order("created_at", desc=True)
        .execute()
        .data
        or []
    )
    return {"magazines": rows}
