import argparse
from datetime import date, datetime, timezone
import json
import os
from pathlib import Path
from typing import Dict, List
from automation.collector import fetch_rss_items
from automation.gemini_pipeline import generate_structured_exam_draft
from automation.quality_checker import validate_draft_quality


def run_daily_pipeline(dry_run: bool = False, max_items: int = 8) -> Dict:
    """
    Executes daily news collection -> Gemini structured generation -> quality check.
    All generated articles and MCQs are strictly marked PENDING_REVIEW for human approval.
    """
    started_at = datetime.now(timezone.utc).isoformat()
    today_iso = date.today().isoformat()
    raw_items = fetch_rss_items(limit_per_source=3)[:max_items]

    drafts: List[Dict] = []
    flagged: List[str] = []
    seen_titles: set[str] = set()

    for raw in raw_items:
        try:
            draft = generate_structured_exam_draft(
                raw_text=f"{raw.title}\n\n{raw.summary}",
                category_id=raw.category_id,
                source_name=raw.source_name,
                source_url=raw.source_url,
            )
            draft["id"] = raw.item_id
            draft["published_date"] = raw.published_date or today_iso
            draft["exam_tags"] = raw.exam_tags

            report = validate_draft_quality(draft, existing_titles=seen_titles)
            draft["quality_score"] = report.score
            draft["quality_flags"] = report.flags
            draft["status"] = "PENDING_REVIEW" if report.passed else "NEEDS_CORRECTION"
            seen_titles.add(draft["title_en"].lower())
            drafts.append(draft)
            if report.flags:
                flagged.extend([f"{raw.item_id}:{f}" for f in report.flags])
        except Exception as exc:
            flagged.append(f"{raw.item_id}:ERROR:{exc}")

    output_path = Path(__file__).resolve().parent / "latest_pending_drafts.json"
    summary = {
        "started_at": started_at,
        "finished_at": datetime.now(timezone.utc).isoformat(),
        "items_fetched": len(raw_items),
        "drafts_created": len(drafts),
        "quality_flags": flagged,
        "auto_published": False,
        "drafts": drafts,
    }

    if not dry_run:
        output_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
        if os.getenv("SUPABASE_URL") and os.getenv("SUPABASE_SERVICE_ROLE_KEY"):
            from backend.app.database import get_supabase_admin

            sb = get_supabase_admin()
            sb.table("automation_logs").insert(
                {
                    "run_started_at": started_at,
                    "run_finished_at": summary["finished_at"],
                    "source_name": "Multi-Source Official RSS Pipeline",
                    "items_fetched": len(raw_items),
                    "drafts_created": len(drafts),
                    "quality_flags": flagged,
                    "status": "SUCCESS" if drafts else "PARTIAL",
                }
            ).execute()

    return summary


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="SF Current Affairs Daily RSS + Gemini Automation")
    parser.add_argument("--dry-run", action="store_true", help="Run without writing output files or database logs")
    parser.add_argument("--max-items", type=int, default=8)
    args = parser.parse_args()
    result = run_daily_pipeline(dry_run=args.dry_run, max_items=args.max_items)
    print(json.dumps({"items_fetched": result["items_fetched"], "drafts_created": result["drafts_created"]}, indent=2))
