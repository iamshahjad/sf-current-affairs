from contextlib import asynccontextmanager
import logging
import sys
from pathlib import Path
from apscheduler.schedulers.background import BackgroundScheduler
from apscheduler.triggers.cron import CronTrigger
from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from slowapi import Limiter, _rate_limit_exceeded_handler
from slowapi.errors import RateLimitExceeded
from slowapi.util import get_remote_address
from .config import get_settings
from .routers import admin, public

logger = logging.getLogger("sf.api")
limiter = Limiter(key_func=get_remote_address, default_limits=["120/minute"])
scheduler = BackgroundScheduler(timezone="Asia/Kolkata")


def _scheduled_daily_collection_job():
    repo_root = Path(__file__).resolve().parents[2]
    if str(repo_root) not in sys.path:
        sys.path.append(str(repo_root))
    try:
        from automation.daily_runner import run_daily_pipeline

        logger.info("Running scheduled 05:30 IST RSS + Gemini draft pipeline...")
        run_daily_pipeline(dry_run=False)
    except Exception:
        logger.exception("Scheduled daily pipeline failed.")


@asynccontextmanager
async def lifespan(app: FastAPI):
    settings = get_settings()
    scheduler.add_job(
        _scheduled_daily_collection_job,
        CronTrigger(
            hour=settings.automation_cron_hour_ist,
            minute=settings.automation_cron_minute_ist,
            timezone="Asia/Kolkata",
        ),
        id="daily_current_affairs_collector",
        replace_existing=True,
    )
    scheduler.start()
    logger.info("APScheduler started for %02d:%02d IST.", settings.automation_cron_hour_ist, settings.automation_cron_minute_ist)
    yield
    scheduler.shutdown(wait=False)


settings = get_settings()
app = FastAPI(
    title=settings.app_name,
    version="1.0.0",
    description="Backend API for SF Current Affairs Android, Web Admin, and Daily AI Automation",
    lifespan=lifespan,
)

app.state.limiter = limiter
app.add_exception_handler(RateLimitExceeded, _rate_limit_exceeded_handler)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origin_list,
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "DELETE"],
    allow_headers=["Authorization", "Content-Type"],
)

app.include_router(public.router)
app.include_router(admin.router)


@app.get("/")
@limiter.limit("60/minute")
def root(request: Request):
    return {"app": settings.app_name, "docs": "/docs", "feed": "/api/v1/feed"}
