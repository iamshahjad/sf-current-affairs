# SF Current Affairs — Platform Architecture

## 1. High-Level System Overview
SF Current Affairs is built as a modular, offline-first competitive exam platform with strict human-in-the-loop editorial verification:

1. **Android Client (`app/`)**:
   - **UI Layer**: Jetpack Compose + Material 3 (Light/Dark) with 5-tab navigation (`Home`, `Affairs`, `Practice`, `Study`, `Profile`), custom Royal Purple/Lavender aesthetic, and local fonts (`Plus Jakarta Sans`, `Inter`, `Hind`).
   - **Architecture**: MVVM (`MainViewModel` + `StateFlow`) backed by `CurrentAffairsRepository`.
   - **Offline Storage**: Room Database v2 (`articles`, `mcqs`, `one_liners`, `mock_tests`, `mock_test_results`, `monthly_magazines`, `bihar_special_notes`, `user_notes`) + Jetpack DataStore preferences.
   - **On-Device AI**: Firebase AI Logic (`Firebase.ai`) protected by Firebase App Check (`PlayIntegrity` / `DebugAppCheckProviderFactory` in debug). AI-generated drafts strictly enter `PENDING_REVIEW` and never auto-publish.
   - **Background Sync & Offline Media**: WorkManager (`DailySyncWorker`), Retrofit/OkHttp JSON feed sync (`BackendApiService` & `FeedRemoteDataSource`), Android `PdfDocument` offline bilingual PDF generator (`OfflinePdfGenerator`), and `TextToSpeech` + offline WAV audio briefing synthesis (`AudioBriefingPlayer`).

2. **Database (`supabase/migrations/001_initial_schema.sql`)**:
   - 22 normalized PostgreSQL tables with GIN indexes on `exam_tags`, audit trails (`content_approvals`, `automation_logs`), and Row Level Security (RLS) restricting public reads strictly to `PUBLISHED` records.

3. **Backend API (`backend/`)**:
   - Python FastAPI REST service with Supabase JWT + `admin_users` RBAC validation, SlowAPI rate limiting, APScheduler 05:30 IST daily automation cron trigger, and Firebase Cloud Messaging (`fcm_service.py`) push broadcasts.

4. **Automation Engine (`automation/`)**:
   - Fetches official RSS feeds (`PIB`, `RBI`, `ISRO`, `PRS India`, `ECI`, `Bihar IPRD`, `BPSC`), runs structured Gemini bilingual extraction + 5-MCQ generation (`gemini_pipeline.py`), and executes automated quality checks (`quality_checker.py`) before staging items as `PENDING_REVIEW`.

5. **Web Admin Panel (`admin-web/`)**:
   - Responsive Next.js + Tailwind dashboard for editorial review, AI draft staging, content calendar, RSS monitoring, and FCM notifications.
