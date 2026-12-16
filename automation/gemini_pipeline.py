import json
import os
from typing import Any, Dict, List
from google import genai
from google.genai import types
from pydantic import BaseModel, Field


class GeneratedMcqDraft(BaseModel):
    question_en: str
    question_hi: str
    options_en: List[str] = Field(min_length=4, max_length=4)
    options_hi: List[str] = Field(min_length=4, max_length=4)
    correct_index: int = Field(ge=0, le=3)
    explanation_en: str
    explanation_hi: str
    why_others_incorrect_en: str
    difficulty: str = "MEDIUM"


class GeneratedArticleBundle(BaseModel):
    title_en: str
    title_hi: str
    summary_points_en: List[str]
    summary_points_hi: List[str]
    why_in_news_en: str
    why_in_news_hi: str
    background_en: str
    background_hi: str
    detailed_explanation_en: str
    detailed_explanation_hi: str
    important_facts_en: List[str]
    important_facts_hi: List[str]
    related_static_gk_en: str
    related_static_gk_hi: str
    one_liner_en: str
    one_liner_hi: str
    personalities: List[str] = Field(default_factory=list)
    locations: List[str] = Field(default_factory=list)
    related_schemes: List[str] = Field(default_factory=list)
    mcqs: List[GeneratedMcqDraft] = Field(min_length=1, max_length=5)


def generate_structured_exam_draft(
    raw_text: str,
    category_id: str,
    source_name: str,
    source_url: str,
) -> Dict[str, Any]:
    """Uses Gemini API on server-side automation to draft bilingual notes and MCQs (strictly PENDING_REVIEW)."""
    api_key = os.getenv("GEMINI_API_KEY", "").strip()
    if not api_key:
        raise RuntimeError("GEMINI_API_KEY is required on the backend/automation host.")

    client = genai.Client(api_key=api_key)
    prompt = f"""
You are a senior Indian competitive exam editor (UPSC, BPSC, BSSC, SSC, Banking).
Convert the verified source press release below into an accurate bilingual (English + natural Hindi Devanagari) exam study bundle.

STRICT RULES:
1. Do NOT invent statistics, dates, rankings, or names not grounded in the source text or established static GK.
2. Provide crisp bullet points, exam-oriented background, static GK links, 1 crisp bilingual One-Liner, and 5 exam-grade MCQs.
3. Every MCQ must have exactly 4 options in English and 4 matching options in Hindi, plus a clear explanation.

Category: {category_id}
Source: {source_name} ({source_url})

Source Content:
{raw_text[:6000]}
""".strip()

    response = client.models.generate_content(
        model="gemini-2.5-flash",
        contents=prompt,
        config=types.GenerateContentConfig(
            response_mime_type="application/json",
            response_schema=GeneratedArticleBundle,
            temperature=0.2,
        ),
    )

    bundle = GeneratedArticleBundle.model_validate_json(response.text)
    data = bundle.model_dump()
    data["category_id"] = category_id
    data["source_name"] = source_name
    data["source_url"] = source_url
    data["status"] = "PENDING_REVIEW"
    data["is_ai_generated"] = True
    return data
