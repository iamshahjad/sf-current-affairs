# SF Current Affairs — Deployment Guide

## 1. Supabase Database
1. Create a Supabase project.
2. Apply `/supabase/migrations/001_initial_schema.sql` via Supabase SQL Editor or `supabase db push`.
3. Insert your super-admin row into `public.admin_users` referencing your `auth.users.id`.

## 2. FastAPI Backend + Daily Automation (`backend/` & `automation/`)
1. `cd backend && python3 -m venv .venv && source .venv/bin/activate`
2. `pip install -r requirements.txt`
3. Copy `.env.example` to `.env` and populate `SUPABASE_URL`, `SUPABASE_SERVICE_ROLE_KEY`, `SUPABASE_JWT_SECRET`, `GEMINI_API_KEY`, and `FIREBASE_CREDENTIALS_PATH`.
4. Start server: `uvicorn app.main:app --host 0.0.0.0 --port 8000`
5. Manual dry-run of automation: `PYTHONPATH=. python -m automation.daily_runner --dry-run`

## 3. Next.js Admin Panel (`admin-web/`)
1. `cd admin-web && npm install`
2. Configure `NEXT_PUBLIC_API_BASE_URL` pointing to your FastAPI URL.
3. Build and run: `npm run build && npm run start` (or deploy directly to Vercel).

## 4. Android App (`app/`)
1. Firebase AI Logic + App Check (`app/google-services.json`, `firebase_applet_config.xml`) are already wired.
2. Build release AAB: `./gradlew :app:bundleRelease` (using AI Studio Secrets / CI signing keystore).
3. Optionally point `Profile -> Feed & Sync Settings` in the Android app to `https://<your-domain>/api/v1/feed`.
