from datetime import datetime, timezone
import sys
from pathlib import Path
from fastapi import APIRouter, Depends, HTTPException, status
from ..auth import get_current_admin
from ..database import get_supabase_admin
from ..schemas import (
    AdminReviewActionRequest,
    AiGenerateRequest,
    BroadcastNotificationRequest,
)
from ..services.fcm_service import send_topic_notification

# Allow importing sibling automation pipeline when run from repo root or backend/
REPO_ROOT = Path(__file__).resolve().parents[3]
if str(REPO_ROOT) not in sys.path:
    sys.path.append(str(REPO_ROOT))

router = APIRouter(prefix="/api/v1/admin", tags=["Admin"])


@router.get("/approvals/pending")
def list_pending_articles(admin: dict = Depends(get_current_admin)):
    """Lists all drafts awaiting human admin review before publication."""
    sb = get_supabase_admin()
    articles = (
        sb.table("current_affairs")
        .select("*, article_translations(*), article_sources(*)")
        .in_("status", ["PENDING_REVIEW", "UNDER_REVIEW", "NEEDS_CORRECTION"])
        .order("created_at", desc=True)
        .execute()
        .data
        or []
    )
    return {"reviewer": admin["email"], "pending_articles": articles}


@router.post("/approvals/articles/{article_id}")
def review_article(
    article_id: str,
    payload: AdminReviewActionRequest,
    admin: dict = Depends(get_current_admin),
):
    """Transitions an article through the human-in-the-loop approval state machine."""
    sb = get_supabase_admin()
    existing = (
        sb.table("current_affairs")
        .select("id, status")
        .eq("id", article_id)
        .limit(1)
        .execute()
        .data
    )
    if not existing:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Article not found")

    prev_status = existing[0]["status"]
    update_fields: dict = {"status": payload.new_status}
    if payload.new_status == "PUBLISHED":
        update_fields["published_at"] = datetime.now(timezone.utc).isoformat()
        update_fields["verification_status"] = "HUMAN_VERIFIED"
    elif payload.new_status == "SCHEDULED" and payload.scheduled_publish_at:
        update_fields["scheduled_publish_at"] = payload.scheduled_publish_at.isoformat()

    sb.table("current_affairs").update(update_fields).eq("id", article_id).execute()
    if payload.new_status == "PUBLISHED":
        sb.table("mcq_questions").update({"status": "PUBLISHED"}).eq("article_id", article_id).execute()

    sb.table("content_approvals").insert(
        {
            "entity_type": "ARTICLE",
            "entity_id": article_id,
            "previous_status": prev_status,
            "new_status": payload.new_status,
            "reviewer_id": admin["id"],
            "review_notes": payload.review_notes,
        }
    ).execute()

    return {"id": article_id, "previous_status": prev_status, "new_status": payload.new_status}


@router.post("/ai-generate")
def generate_ai_draft(
    req: AiGenerateRequest,
    admin: dict = Depends(get_current_admin),
):
    """Generates a structured bilingual draft + MCQs via Gemini and strictly saves it as PENDING_REVIEW."""
    try:
        from automation.gemini_pipeline import generate_structured_exam_draft
    except ImportError as exc:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Automation Gemini pipeline unavailable",
        ) from exc

    draft = generate_structured_exam_draft(
        raw_text=req.topic_or_source_text,
        category_id=req.category_id,
        source_name=req.source_name,
        source_url=str(req.source_url),
    )
    return {
        "status": "PENDING_REVIEW",
        "auto_published": False,
        "generated_by_admin": admin["email"],
        "draft": draft,
    }


@router.post("/notifications/broadcast")
def broadcast_notification(
    req: BroadcastNotificationRequest,
    admin: dict = Depends(get_current_admin),
):
    sb = get_supabase_admin()
    delivery = send_topic_notification(
        title=req.title,
        body=req.body,
        topic=req.topic,
        article_id=req.target_article_id,
    )
    sb.table("notifications").insert(
        {
            "title": req.title,
            "body": req.body,
            "topic": req.topic,
            "target_article_id": req.target_article_id,
            "sent_by": admin["id"],
            "sent_count": 1 if delivery.get("delivered") else 0,
        }
    ).execute()
    return delivery


@router.get("/analytics")
def get_admin_analytics(admin: dict = Depends(get_current_admin)):
    sb = get_supabase_admin()
    published_count = (
        sb.table("current_affairs").select("id", count="exact").eq("status", "PUBLISHED").execute().count
        or 0
    )
    pending_count = (
        sb.table("current_affairs")
        .select("id", count="exact")
        .in_("status", ["PENDING_REVIEW", "UNDER_REVIEW", "NEEDS_CORRECTION"])
        .execute()
        .count
        or 0
    )
    logs = (
        sb.table("automation_logs")
        .select("*")
        .order("run_started_at", desc=True)
        .limit(15)
        .execute()
        .data
        or []
    )
    return {
        "published_articles": published_count,
        "pending_review_articles": pending_count,
        "recent_automation_logs": logs,
    }
