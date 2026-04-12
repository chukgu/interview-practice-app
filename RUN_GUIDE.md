# Interview Practice App Run Guide

## 0) Quick Start On Another PC
```bash
git clone <REPO_URL>
cd interview-practice-app
cp .env.example .env.local
# edit .env.local and set GEMINI_API_KEY or OPENAI_API_KEY
set -a && source .env.local && set +a
./gradlew bootRun
```

## 1) Requirements
- JDK 21
- Git

## 2) Clone and move into project
```bash
git clone <REPO_URL>
cd interview-practice-app
```

## 3) Environment variables
This project keeps secret keys out of Git.

```bash
cp .env.example .env.local
```

Set keys in `.env.local`:
- `OPENAI_API_KEY` (when `interview.ai.provider=openai`)
- `GEMINI_API_KEY` (when `interview.ai.provider=gemini`)

For terminal-based run (macOS/Linux):
```bash
set -a
source .env.local
set +a
```

## 4) Choose AI provider
Set provider in `src/main/resources/application.yml`:
- `interview.ai.provider: openai` or `gemini`

## 5) Run app
```bash
./gradlew bootRun
```

App URL:
- http://localhost:8080

## 6) Notes
- DB is file-based H2 (`./data/interviewdb`) and is intentionally versioned in Git for shared baseline data.
- H2 console: http://localhost:8080/h2-console
