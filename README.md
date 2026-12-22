# GlobalBrief — Daily English RSS News App for Android

GlobalBrief is an Android news briefing app (**Kotlin + Jetpack Compose + Material 3**) powered by an automated Python RSS pipeline running daily on GitHub Actions. No paid API keys or LLM translations required.

## Core Topics
1. **AI & Tech** (`ai`) — Frontier models, AI research, chips, and global regulation.
2. **Space Science** (`space`) — Space missions, telescopes, astronomy breakthroughs, and launches.
3. **Climate** (`climate`) — Climate milestones, extreme weather, emissions, and clean energy.
4. **Conflicts & War** (`conflict`) — Major armed conflicts, ceasefires, military shifts, and diplomacy.

## Content & Reader Guarantees
- **Max 10 top stories per topic** (up to 40 curated stories per day).
- **Compact length (≤ 2 mobile pages excluding images)** — Enforced character budgets for titles, summaries, and key takeaways.
- **Pure English RSS briefings** — Curated directly from verified sources (MIT Technology Review, The Verge AI, Ars Technica, Hugging Face, NASA, Space.com, Carbon Brief, The Guardian, BBC, Al Jazeera, and targeted Reuters/AP feeds).
- **Permanent Saved Vault & Markdown Export**:
  - Save individual stories or use multi-select mode (`Checklist` icon) to batch-save stories into the persistent **Saved** tab.
  - Mark **Important (★)**, add personal notes, filter by topic/importance/search query, and export saved items to `.md` files in device storage (`Downloads` / `Documents`).
  - Saved stories persist independently of daily feed refreshes until you explicitly delete and confirm.

---

## Project Structure

- `pipeline/` — Python RSS fetcher, boilerplate cleaner, deduplicator, ranker, and budget-enforced extractive summarizer (`generate_digest.py`).
- `data/` — Daily JSON output (`daily_digest.json`, `manifest.json`, and 30-day rolling `archive/YYYY-MM-DD.json`).
- `android/` — Native Android app (Kotlin, AGP 9.0, Compose Material 3, Coil 3, OkHttp, Kotlinx Serialization).
- `.github/workflows/`
  - `daily-news.yml` — Scheduled daily at **23:00 UTC (06:00 AM UTC+7)** (no secrets required).
  - `build-android.yml` — Runs unit tests and builds `app-debug.apk`.

---

## Local Testing & Digest Generation

```powershell
# Run Python pipeline unit tests
.\.venv\Scripts\python.exe -m pytest pipeline/tests -v

# Generate fresh English RSS digest and sync bundled Android sample
.\.venv\Scripts\python.exe pipeline/generate_digest.py --output-dir data --max-per-topic 10 --sync-android-asset android/app/src/main/assets/sample_digest.json
```
