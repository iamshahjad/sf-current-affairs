from typing import Optional
from supabase import Client, create_client
from .config import get_settings

_supabase_client: Optional[Client] = None


def get_supabase_admin() -> Client:
    """Returns a Supabase client configured with the server-side service role key."""
    global _supabase_client
    if _supabase_client is None:
        settings = get_settings()
        if not settings.supabase_url or not settings.supabase_service_role_key:
            raise RuntimeError(
                "SUPABASE_URL and SUPABASE_SERVICE_ROLE_KEY must be set in environment variables."
            )
        _supabase_client = create_client(
            settings.supabase_url,
            settings.supabase_service_role_key,
        )
    return _supabase_client
