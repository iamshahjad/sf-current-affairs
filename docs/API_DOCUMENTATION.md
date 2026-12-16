# SF Current Affairs — REST API Documentation

Base URL: `https://<your-fastapi-domain>` (local dev: `http://localhost:8000`)

## Public Endpoints (No Auth Required)

### `GET /api/v1/health`
Returns service health and UTC timestamp.

### `GET /api/v1/feed`
Returns the latest `PUBLISHED` articles, MCQs, and one-liners in the schema consumed by Android (`FeedPayloadDto`).
- Query params:
  - `limit` (int, default `30`, max `100`)
  - `category` (optional string, e.g. `STATE_GK`, `ECONOMY`)
  - `exam` (optional string, e.g. `BPSC`, `UPSC`, `SSC`)

### `GET /api/v1/mock-tests`
Lists published mock tests (`DAILY_MINI`, `WEEKLY`, `MONTHLY`, `FULL_LENGTH`, `PYQ`).

### `GET /api/v1/magazines`
Lists published monthly current affairs PDF digests.

---

## Protected Admin Endpoints (`Authorization: Bearer <Supabase_JWT>`)
Requires active membership in `public.admin_users`.

### `GET /api/v1/admin/approvals/pending`
Fetches all items in `PENDING_REVIEW`, `UNDER_REVIEW`, or `NEEDS_CORRECTION`.

### `POST /api/v1/admin/approvals/articles/{article_id}`
Transitions article status (`PUBLISHED`, `APPROVED`, `SCHEDULED`, `NEEDS_CORRECTION`, `REJECTED`) and writes an audit record in `content_approvals`.

### `POST /api/v1/admin/ai-generate`
Generates a structured bilingual current affairs + MCQ draft using Gemini and stages it strictly as `PENDING_REVIEW`.

### `POST /api/v1/admin/notifications/broadcast`
Sends a topic notification via Firebase Cloud Messaging and logs it to `notifications`.

### `GET /api/v1/admin/analytics`
Returns live published/pending counts and recent `automation_logs`.
