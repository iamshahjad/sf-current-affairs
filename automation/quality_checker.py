import re
from dataclasses import dataclass
from typing import Dict, List


@dataclass
class QualityReport:
    passed: bool
    score: float
    flags: List[str]


def validate_draft_quality(draft: Dict, existing_titles: set[str] | None = None) -> QualityReport:
    """Validates generated drafts for duplicates, source citations, bilingual completeness, and claim safety."""
    flags: List[str] = []
    score = 10.0

    title_en = (draft.get("title_en") or "").strip()
    title_hi = (draft.get("title_hi") or "").strip()
    source_url = (draft.get("source_url") or "").strip()

    if not title_en or not title_hi:
        flags.append("MISSING_BILINGUAL_TITLE")
        score -= 3.0

    if existing_titles and title_en.lower() in existing_titles:
        flags.append("DUPLICATE_HEADLINE")
        score -= 4.0

    if not source_url.startswith("https://") and not source_url.startswith("http://"):
        flags.append("MISSING_VALID_SOURCE_URL")
        score -= 3.0

    # Ensure Devanagari characters exist in Hindi fields
    if title_hi and not re.search(r"[\u0900-\u097F]", title_hi):
        flags.append("HINDI_DEVANAGARI_MISSING")
        score -= 2.0

    mcqs = draft.get("mcqs") or []
    if len(mcqs) < 1:
        flags.append("NO_MCQS_GENERATED")
        score -= 2.0
    else:
        for idx, mcq in enumerate(mcqs):
            if len(mcq.get("options_en", [])) != 4 or len(mcq.get("options_hi", [])) != 4:
                flags.append(f"MCQ_{idx}_INVALID_OPTION_COUNT")
                score -= 1.5
            if mcq.get("correct_index") not in (0, 1, 2, 3):
                flags.append(f"MCQ_{idx}_INVALID_ANSWER_INDEX")
                score -= 2.0

    # Flag risky unverified superlative or speculative language for human check
    combined = f"{title_en} {draft.get('detailed_explanation_en', '')}".lower()
    for phrase in ("rumor", "unconfirmed", "leaked", "allegedly"):
        if phrase in combined:
            flags.append(f"SPECULATIVE_TERM_{phrase.upper()}")
            score -= 1.5

    clamped = max(0.0, round(score, 2))
    return QualityReport(passed=(clamped >= 7.0 and "DUPLICATE_HEADLINE" not in flags), score=clamped, flags=flags)
