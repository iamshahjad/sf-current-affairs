from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def test_health_endpoint_returns_ok():
    res = client.get("/api/v1/health")
    assert res.status_code == 200
    body = res.json()
    assert body["status"] == "ok"
    assert body["service"] == "SF Current Affairs API"


def test_admin_pending_requires_bearer_token():
    res = client.get("/api/v1/admin/approvals/pending")
    assert res.status_code == 401
