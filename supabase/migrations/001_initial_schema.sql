-- SF Current Affairs — Complete PostgreSQL / Supabase Production Schema
-- Covers all 22 core tables, constraints, indexes, RBAC helpers, and Row Level Security (RLS).

create extension if not exists "pgcrypto";

-- ============================================================================
-- 1. ENUMS & HELPER FUNCTIONS
-- ============================================================================
create type content_status_enum as enum (
    'PENDING_REVIEW',
    'UNDER_REVIEW',
    'NEEDS_CORRECTION',
    'APPROVED',
    'SCHEDULED',
    'PUBLISHED',
    'REJECTED'
);

create type admin_role_enum as enum (
    'SUPER_ADMIN',
    'EDITOR',
    'REVIEWER',
    'AI_PIPELINE'
);

create or replace function public.set_updated_at()
returns trigger as $$
begin
    new.updated_at = timezone('utc', now());
    return new;
end;
$$ language plpgsql;

-- ============================================================================
-- 2. USERS, PROFILES & EXAM PREFERENCES
-- ============================================================================
create table if not exists public.users (
    id uuid primary key references auth.users(id) on delete cascade,
    email text unique,
    phone text,
    is_active boolean not null default true,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create table if not exists public.user_profiles (
    user_id uuid primary key references public.users(id) on delete cascade,
    full_name text not null default 'Aspirant',
    preferred_language text not null default 'BOTH' check (preferred_language in ('ENGLISH', 'HINDI', 'BOTH')),
    dark_mode boolean not null default false,
    study_streak_days integer not null default 0 check (study_streak_days >= 0),
    last_active_date date,
    fcm_token text,
    is_premium boolean not null default false,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create table if not exists public.exam_preferences (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.users(id) on delete cascade,
    target_exam text not null check (target_exam in (
        'UPSC', 'BPSC', 'BSSC', 'SSC', 'RAILWAY', 'BANKING', 'STATE_PCS', 'BIHAR_POLICE', 'TEACHING', 'OTHER'
    )),
    is_primary boolean not null default true,
    notify_daily_digest boolean not null default true,
    notify_quiz_reminder boolean not null default true,
    notify_exam_alerts boolean not null default true,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now()),
    unique (user_id, target_exam)
);

-- ============================================================================
-- 3. ADMIN USERS & RBAC
-- ============================================================================
create table if not exists public.admin_users (
    id uuid primary key default gen_random_uuid(),
    user_id uuid unique references public.users(id) on delete cascade,
    email text not null unique,
    display_name text not null,
    role admin_role_enum not null default 'REVIEWER',
    is_active boolean not null default true,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create or replace function public.is_active_admin(uid uuid)
returns boolean as $$
    select exists (
        select 1 from public.admin_users
        where user_id = uid and is_active = true
    );
$$ language sql stable security definer;

-- ============================================================================
-- 4. CATEGORIES & CURRENT AFFAIRS ARTICLES
-- ============================================================================
create table if not exists public.categories (
    id text primary key,
    slug text not null unique,
    title_en text not null,
    title_hi text not null,
    sort_order integer not null default 0,
    is_active boolean not null default true,
    created_at timestamptz not null default timezone('utc', now())
);

insert into public.categories (id, slug, title_en, title_hi, sort_order) values
    ('NATIONAL', 'national-affairs', 'National Affairs', 'राष्ट्रीय मामले', 1),
    ('INTERNATIONAL', 'international-affairs', 'International Affairs', 'अंतर्राष्ट्रीय मामले', 2),
    ('ECONOMY', 'economy-banking', 'Economy and Banking', 'अर्थव्यवस्था एवं बैंकिंग', 3),
    ('SCIENCE_TECH', 'science-technology', 'Science and Technology', 'विज्ञान एवं प्रौद्योगिकी', 4),
    ('ENVIRONMENT', 'environment-ecology', 'Environment and Ecology', 'पर्यावरण एवं पारिस्थितिकी', 5),
    ('DEFENCE', 'defence-security', 'Defence and Security', 'रक्षा एवं सुरक्षा', 6),
    ('SPORTS', 'sports', 'Sports', 'खेल', 7),
    ('AWARDS', 'awards-honours', 'Awards and Honours', 'पुरस्कार एवं सम्मान', 8),
    ('APPOINTMENTS', 'appointments', 'Appointments', 'नियुक्तियाँ', 9),
    ('SCHEMES', 'government-schemes', 'Government Schemes', 'सरकारी योजनाएँ', 10),
    ('IMPORTANT_DAYS', 'important-days', 'Important Days', 'महत्वपूर्ण दिवस', 11),
    ('SUMMITS', 'summits-conferences', 'Summits and Conferences', 'शिखर सम्मेलन', 12),
    ('REPORTS', 'reports-indexes', 'Reports and Indexes', 'रिपोर्ट एवं सूचकांक', 13),
    ('BOOKS_AUTHORS', 'books-authors', 'Books and Authors', 'पुस्तकें एवं लेखक', 14),
    ('PERSONALITIES', 'important-personalities', 'Important Personalities', 'प्रमुख व्यक्तित्व', 15),
    ('STATE_GK', 'bihar-current-affairs', 'Bihar Current Affairs', 'बिहार समसामयिकी', 16)
on conflict (id) do nothing;

create table if not exists public.current_affairs (
    id text primary key,
    published_date date not null,
    category_id text not null references public.categories(id),
    exam_tags text[] not null default array['UPSC', 'BPSC', 'SSC'],
    personalities text[] not null default array[]::text[],
    locations text[] not null default array[]::text[],
    related_schemes text[] not null default array[]::text[],
    is_bihar_special boolean not null default false,
    is_important boolean not null default false,
    is_ai_generated boolean not null default false,
    verification_status text not null default 'PENDING_SOURCE_CHECK',
    status content_status_enum not null default 'PENDING_REVIEW',
    scheduled_publish_at timestamptz,
    published_at timestamptz,
    created_by uuid references public.admin_users(id),
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create table if not exists public.article_translations (
    id uuid primary key default gen_random_uuid(),
    article_id text not null references public.current_affairs(id) on delete cascade,
    lang text not null check (lang in ('en', 'hi')),
    title text not null,
    summary_points text[] not null default array[]::text[],
    why_in_news text not null default '',
    background_info text not null default '',
    detailed_explanation text not null default '',
    exam_importance text not null default '',
    important_facts text[] not null default array[]::text[],
    related_static_gk text not null default '',
    one_liner text not null default '',
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now()),
    unique (article_id, lang)
);

create table if not exists public.article_sources (
    id uuid primary key default gen_random_uuid(),
    article_id text not null references public.current_affairs(id) on delete cascade,
    source_name text not null,
    source_url text not null check (source_url ~ '^https?://'),
    is_official_govt boolean not null default true,
    verified_at timestamptz,
    created_at timestamptz not null default timezone('utc', now())
);

-- ============================================================================
-- 5. MCQS, OPTIONS, QUIZ SESSIONS & RESULTS
-- ============================================================================
create table if not exists public.mcq_questions (
    id text primary key,
    article_id text references public.current_affairs(id) on delete set null,
    category_id text not null references public.categories(id),
    published_date date not null,
    topic text not null default 'Current Affairs',
    exam_tags text[] not null default array['UPSC', 'BPSC', 'SSC'],
    difficulty text not null default 'MEDIUM' check (difficulty in ('EASY', 'MEDIUM', 'HARD')),
    is_pyq boolean not null default false,
    pyq_year text,
    question_en text not null,
    question_hi text not null,
    explanation_en text not null,
    explanation_hi text not null,
    why_others_incorrect_en text not null default '',
    why_others_incorrect_hi text not null default '',
    source_reference text not null default 'Verified Official Source',
    is_ai_generated boolean not null default false,
    status content_status_enum not null default 'PENDING_REVIEW',
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create table if not exists public.mcq_options (
    id uuid primary key default gen_random_uuid(),
    mcq_id text not null references public.mcq_questions(id) on delete cascade,
    option_index smallint not null check (option_index between 0 and 3),
    option_text_en text not null,
    option_text_hi text not null,
    is_correct boolean not null default false,
    unique (mcq_id, option_index)
);

create table if not exists public.mock_tests (
    id text primary key,
    title text not null,
    test_type text not null check (test_type in ('DAILY_MINI', 'WEEKLY', 'MONTHLY', 'FULL_LENGTH', 'SUBJECT_WISE', 'PYQ')),
    exam_tag text not null,
    duration_minutes integer not null check (duration_minutes > 0),
    positive_marks numeric(5,2) not null default 2.00,
    negative_marks numeric(5,2) not null default 0.66,
    is_premium boolean not null default false,
    status content_status_enum not null default 'PUBLISHED',
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create table if not exists public.mock_test_questions (
    mock_test_id text not null references public.mock_tests(id) on delete cascade,
    mcq_id text not null references public.mcq_questions(id) on delete cascade,
    question_order integer not null,
    primary key (mock_test_id, mcq_id)
);

create table if not exists public.quiz_sessions (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.users(id) on delete cascade,
    mock_test_id text references public.mock_tests(id) on delete set null,
    session_type text not null default 'DAILY_PRACTICE',
    started_at timestamptz not null default timezone('utc', now()),
    submitted_at timestamptz,
    answers_json jsonb not null default '{}'::jsonb,
    marked_for_review jsonb not null default '[]'::jsonb
);

create table if not exists public.quiz_results (
    id uuid primary key default gen_random_uuid(),
    session_id uuid unique not null references public.quiz_sessions(id) on delete cascade,
    user_id uuid not null references public.users(id) on delete cascade,
    total_questions integer not null check (total_questions > 0),
    correct_count integer not null check (correct_count >= 0),
    incorrect_count integer not null check (incorrect_count >= 0),
    unattempted_count integer not null check (unattempted_count >= 0),
    score_obtained numeric(7,2) not null,
    max_score numeric(7,2) not null,
    accuracy_percent numeric(5,2) not null check (accuracy_percent between 0 and 100),
    time_taken_seconds integer not null check (time_taken_seconds >= 0),
    topic_breakdown jsonb not null default '{}'::jsonb,
    created_at timestamptz not null default timezone('utc', now())
);

-- ============================================================================
-- 6. BOOKMARKS, PROGRESS & SPACED REPETITION SCHEDULE
-- ============================================================================
create table if not exists public.bookmarks (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.users(id) on delete cascade,
    entity_type text not null check (entity_type in ('ARTICLE', 'MCQ', 'ONE_LINER', 'BIHAR_NOTE')),
    entity_id text not null,
    personal_note text not null default '',
    created_at timestamptz not null default timezone('utc', now()),
    unique (user_id, entity_type, entity_id)
);

create table if not exists public.user_progress (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.users(id) on delete cascade,
    article_id text not null references public.current_affairs(id) on delete cascade,
    read_seconds integer not null default 0,
    is_completed boolean not null default false,
    last_read_at timestamptz not null default timezone('utc', now()),
    unique (user_id, article_id)
);

create table if not exists public.revision_schedule (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.users(id) on delete cascade,
    mcq_id text not null references public.mcq_questions(id) on delete cascade,
    interval_days integer not null default 1 check (interval_days in (1, 7, 15, 30)),
    times_wrong integer not null default 0,
    next_review_at timestamptz not null,
    last_reviewed_at timestamptz,
    unique (user_id, mcq_id)
);

-- ============================================================================
-- 7. PDF MAGAZINES & NOTIFICATIONS
-- ============================================================================
create table if not exists public.pdf_documents (
    id text primary key,
    month_label text not null,
    title_en text not null,
    title_hi text not null,
    lang text not null default 'en' check (lang in ('en', 'hi', 'both')),
    storage_path text not null,
    public_url text,
    article_count integer not null default 0,
    mcq_count integer not null default 0,
    is_premium boolean not null default false,
    status content_status_enum not null default 'PUBLISHED',
    created_at timestamptz not null default timezone('utc', now())
);

create table if not exists public.notifications (
    id uuid primary key default gen_random_uuid(),
    title text not null,
    body text not null,
    topic text not null default 'daily_current_affairs',
    target_article_id text references public.current_affairs(id) on delete set null,
    sent_by uuid references public.admin_users(id),
    sent_count integer not null default 0,
    created_at timestamptz not null default timezone('utc', now())
);

-- ============================================================================
-- 8. RSS AUTOMATION, LOGS & HUMAN-IN-THE-LOOP APPROVALS
-- ============================================================================
create table if not exists public.rss_sources (
    id uuid primary key default gen_random_uuid(),
    name text not null,
    feed_url text not null unique,
    default_category_id text not null references public.categories(id),
    source_authority text not null default 'OFFICIAL_GOVT',
    is_active boolean not null default true,
    last_fetched_at timestamptz,
    created_at timestamptz not null default timezone('utc', now())
);

insert into public.rss_sources (name, feed_url, default_category_id) values
    ('PIB India Press Releases', 'https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3', 'NATIONAL'),
    ('RBI Press Releases', 'https://www.rbi.org.in/pressreleases_rss.xml', 'ECONOMY'),
    ('ISRO Official Updates', 'https://www.isro.gov.in/RSS.xml', 'SCIENCE_TECH'),
    ('PRS Legislative Research', 'https://prsindia.org/rss.xml', 'NATIONAL'),
    ('Bihar IPRD Official News', 'https://state.bihar.gov.in/prdbihar/rss.xml', 'STATE_GK')
on conflict (feed_url) do nothing;

create table if not exists public.automation_logs (
    id uuid primary key default gen_random_uuid(),
    run_started_at timestamptz not null default timezone('utc', now()),
    run_finished_at timestamptz,
    source_name text not null,
    items_fetched integer not null default 0,
    drafts_created integer not null default 0,
    duplicates_skipped integer not null default 0,
    quality_flags jsonb not null default '[]'::jsonb,
    status text not null default 'RUNNING' check (status in ('RUNNING', 'SUCCESS', 'PARTIAL', 'FAILED')),
    error_message text
);

create table if not exists public.content_approvals (
    id uuid primary key default gen_random_uuid(),
    entity_type text not null check (entity_type in ('ARTICLE', 'MCQ', 'PDF')),
    entity_id text not null,
    previous_status content_status_enum,
    new_status content_status_enum not null,
    reviewer_id uuid references public.admin_users(id),
    review_notes text not null default '',
    quality_score numeric(4,2),
    created_at timestamptz not null default timezone('utc', now())
);

-- ============================================================================
-- 9. INDEXES & TRIGGERS
-- ============================================================================
create index if not exists idx_ca_date_status on public.current_affairs (published_date desc, status);
create index if not exists idx_ca_category on public.current_affairs (category_id, published_date desc);
create index if not exists idx_ca_exam_tags on public.current_affairs using gin (exam_tags);
create index if not exists idx_mcq_date_cat_status on public.mcq_questions (published_date desc, category_id, status);
create index if not exists idx_mcq_exam_tags on public.mcq_questions using gin (exam_tags);
create index if not exists idx_bookmarks_user on public.bookmarks (user_id, entity_type);
create index if not exists idx_revision_due on public.revision_schedule (user_id, next_review_at);
create index if not exists idx_approvals_entity on public.content_approvals (entity_type, entity_id, created_at desc);

create trigger trg_users_updated before update on public.users for each row execute function public.set_updated_at();
create trigger trg_profiles_updated before update on public.user_profiles for each row execute function public.set_updated_at();
create trigger trg_prefs_updated before update on public.exam_preferences for each row execute function public.set_updated_at();
create trigger trg_ca_updated before update on public.current_affairs for each row execute function public.set_updated_at();
create trigger trg_trans_updated before update on public.article_translations for each row execute function public.set_updated_at();
create trigger trg_mcq_updated before update on public.mcq_questions for each row execute function public.set_updated_at();

-- ============================================================================
-- 10. ZERO-TRUST ROW LEVEL SECURITY (RLS)
-- ============================================================================
alter table public.users enable row level security;
alter table public.user_profiles enable row level security;
alter table public.exam_preferences enable row level security;
alter table public.admin_users enable row level security;
alter table public.categories enable row level security;
alter table public.current_affairs enable row level security;
alter table public.article_translations enable row level security;
alter table public.article_sources enable row level security;
alter table public.mcq_questions enable row level security;
alter table public.mcq_options enable row level security;
alter table public.mock_tests enable row level security;
alter table public.mock_test_questions enable row level security;
alter table public.quiz_sessions enable row level security;
alter table public.quiz_results enable row level security;
alter table public.bookmarks enable row level security;
alter table public.user_progress enable row level security;
alter table public.revision_schedule enable row level security;
alter table public.pdf_documents enable row level security;
alter table public.notifications enable row level security;
alter table public.rss_sources enable row level security;
alter table public.automation_logs enable row level security;
alter table public.content_approvals enable row level security;

-- Public read access strictly for PUBLISHED educational content
create policy "Public read active categories" on public.categories
    for select using (is_active = true);

create policy "Public read published articles" on public.current_affairs
    for select using (status = 'PUBLISHED' or public.is_active_admin(auth.uid()));

create policy "Public read published translations" on public.article_translations
    for select using (
        exists (
            select 1 from public.current_affairs ca
            where ca.id = article_id and (ca.status = 'PUBLISHED' or public.is_active_admin(auth.uid()))
        )
    );

create policy "Public read published sources" on public.article_sources
    for select using (
        exists (
            select 1 from public.current_affairs ca
            where ca.id = article_id and (ca.status = 'PUBLISHED' or public.is_active_admin(auth.uid()))
        )
    );

create policy "Public read published mcqs" on public.mcq_questions
    for select using (status = 'PUBLISHED' or public.is_active_admin(auth.uid()));

create policy "Public read published mcq options" on public.mcq_options
    for select using (
        exists (
            select 1 from public.mcq_questions q
            where q.id = mcq_id and (q.status = 'PUBLISHED' or public.is_active_admin(auth.uid()))
        )
    );

create policy "Public read published mock tests" on public.mock_tests
    for select using (status = 'PUBLISHED' or public.is_active_admin(auth.uid()));

create policy "Public read mock test questions" on public.mock_test_questions
    for select using (
        exists (
            select 1 from public.mock_tests mt
            where mt.id = mock_test_id and (mt.status = 'PUBLISHED' or public.is_active_admin(auth.uid()))
        )
    );

create policy "Public read published pdfs" on public.pdf_documents
    for select using (status = 'PUBLISHED' or public.is_active_admin(auth.uid()));

-- User-owned private data policies (auth.uid() = user_id)
create policy "Users manage own record" on public.users
    for all using (auth.uid() = id) with check (auth.uid() = id);

create policy "Users manage own profile" on public.user_profiles
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own exam preferences" on public.exam_preferences
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own quiz sessions" on public.quiz_sessions
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own quiz results" on public.quiz_results
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own bookmarks" on public.bookmarks
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own progress" on public.user_progress
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "Users manage own revision schedule" on public.revision_schedule
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- Admin-only management policies
create policy "Admins manage current affairs" on public.current_affairs
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins manage translations" on public.article_translations
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins manage sources" on public.article_sources
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins manage mcqs" on public.mcq_questions
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins manage mcq options" on public.mcq_options
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins manage rss sources" on public.rss_sources
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins read automation logs" on public.automation_logs
    for select using (public.is_active_admin(auth.uid()));

create policy "Admins manage approvals" on public.content_approvals
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));

create policy "Admins manage notifications" on public.notifications
    for all using (public.is_active_admin(auth.uid())) with check (public.is_active_admin(auth.uid()));
