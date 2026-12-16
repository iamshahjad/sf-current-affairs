from datetime import datetime
from typing import List, Optional
from pydantic import BaseModel, Field, HttpUrl


class ArticleFeedItem(BaseModel):
    id: str
    date: str
    category: str = "NATIONAL"
    title_en: str
    title_hi: str = ""
    summary_points_en: List[str] = Field(default_factory=list)
    summary_points_hi: List[str] = Field(default_factory=list)
    detailed_notes_en: str = ""
    detailed_notes_hi: str = ""
    source_name: str = "Verified Official Source"
    source_url: str = ""
    status: str = "PUBLISHED"


class McqFeedItem(BaseModel):
    id: str
    article_id: Optional[str] = None
    date: str
    category: str = "NATIONAL"
    question_en: str
    question_hi: str = ""
    options_en: List[str] = Field(min_length=4, max_length=4)
    options_hi: List[str] = Field(default_factory=list)
    correct_index: int = Field(ge=0, le=3)
    explanation_en: str = ""
    explanation_hi: str = ""
    status: str = "PUBLISHED"


class OneLinerFeedItem(BaseModel):
    id: str
    date: str
    category: str = "NATIONAL"
    text_en: str
    text_hi: str = ""
    status: str = "PUBLISHED"


class DailyFeedResponse(BaseModel):
    generated_at: str
    articles: List[ArticleFeedItem]
    mcqs: List[McqFeedItem]
    one_liners: List[OneLinerFeedItem]


class AdminReviewActionRequest(BaseModel):
    new_status: str = Field(
        pattern="^(PENDING_REVIEW|UNDER_REVIEW|NEEDS_CORRECTION|APPROVED|SCHEDULED|PUBLISHED|REJECTED)$"
    )
    review_notes: str = ""
    scheduled_publish_at: Optional[datetime] = None


class AiGenerateRequest(BaseModel):
    topic_or_source_text: str = Field(min_length=12, max_length=8000)
    category_id: str = "NATIONAL"
    source_name: str = "PIB India"
    source_url: HttpUrl


class BroadcastNotificationRequest(BaseModel):
    title: str = Field(min_length=3, max_length=120)
    body: str = Field(min_length=5, max_length=400)
    topic: str = "daily_current_affairs"
    target_article_id: Optional[str] = None
