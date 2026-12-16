# SF Current Affairs — Testing & Verification Guide

## 1. Android Unit Tests (JVM)
Run fast JVM tests covering bilingual seeders, JSON feed parsing (`FeedRemoteDataSource`), 16 categories, and 10 target exams:
```bash
./gradlew :app:testDebugUnitTest --tests com.example.ExampleUnitTest
```
*Note: `ExampleRobolectricTest.kt` is provided for CI environments with Maven Central network access.*

## 2. FastAPI Backend Tests
```bash
cd backend
pytest tests/test_api_validation.py
```

## 3. Automation Quality Checker Test
```bash
PYTHONPATH=. python3 -c "from automation.quality_checker import validate_draft_quality; print(validate_draft_quality({'title_en':'Sample','title_hi':'नमूना','source_url':'https://pib.gov.in/','mcqs':[{'options_en':['a','b','c','d'],'options_hi':['क','ख','ग','घ'],'correct_index':0}]}))"
```

## 4. Human-in-the-Loop Safety Verification
- Verify AI drafts generated in-app (`Profile -> Admin Review Panel -> AI Drafts`) or via `automation/daily_runner.py` always start in `PENDING_REVIEW` and never appear on the student `Home` or `Affairs` tabs until manually approved via `APPROVE & PUBLISH`.
