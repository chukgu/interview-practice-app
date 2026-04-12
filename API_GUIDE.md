# Technical Interview Practice App API Guide

## Quick Start On Another PC
For the minimum run steps on a new machine:
1. Clone and enter project.
2. Create `.env.local` from `.env.example`.
3. Set `GEMINI_API_KEY` or `OPENAI_API_KEY`.
4. Load env vars in terminal.
5. Run `./gradlew bootRun`.

Detailed guide: `RUN_GUIDE.md`

## Interview Question Set
The app seeds senior-level follow-up question trees on first startup for these topics:
- Java
- Spring
- Spring Boot
- Redis Cache
- Database
- JPA/ORM
- System Design
- JVM
- Troubleshooting
- Engineering

Each topic is composed as a tail-question chain (difficulty 1 -> 2 -> 3) so that deeper probing can continue based on previous answers.

## 1. Start a New Interview
Starts a new interview session.
```bash
curl -X POST "http://localhost:8080/api/interviews/start?candidateName=YourName"
```
**Example Response:**
```json
{
  "sessionId": 1,
  "firstQuestion": {
    "questionId": 1,
    "content": "대규모 트래픽을 처리하는 분산 환경에서 Rate Limiter를 설계하려고 합니다. 어떤 알고리즘과 저장소를 사용하시겠습니까?",
    "topic": "System Design",
    "difficultyLevel": 1
  }
}
```

## 2. Submit an Answer
Submit an answer to the current question for the session.

```bash
curl -X POST "http://localhost:8080/api/interviews/1/answer" \
     -H "Content-Type: application/json" \
     -d '{
           "content": "Redis와 Token Bucket 알고리즘을 사용하겠습니다.",
           "keepDifficulty": true
         }'
```

**Example Response:**
```json
{
  "feedback": "좋은 답변입니다! 핵심 키워드가 잘 포함되어 있습니다.",
  "passed": true,
  "nextQuestion": {
    "questionId": 2,
    "content": "Redis를 사용하여 Token Bucket을 구현할 때, 동시성 문제는 어떻게 해결할 수 있을까요?",
    "topic": "System Design",
    "difficultyLevel": 2
  },
  "finished": false
}
```

## 2-1. Pass Current Question
If the question is too difficult or not aligned with your expectation, pass it and move to another question.

```bash
curl -X POST "http://localhost:8080/api/interviews/1/pass?keepDifficulty=true"
```

**Example Response:**
```json
{
  "feedback": "질문을 pass 했습니다. 난이도를 유지한 다음 질문으로 이동합니다.",
  "passed": false,
  "nextQuestion": {
    "questionId": 20,
    "content": "Next-Key Lock이 데드락을 유발하는 대표 시나리오와 대응 전략은 무엇인가요?",
    "topic": "Database",
    "difficultyLevel": 2
  },
  "finished": false
}
```

## 2-2. Reveal Answer Guide (On Demand)
If you are stuck, you can request an answer guide for the current question.

```bash
curl -X GET "http://localhost:8080/api/interviews/1/answer-guide"
```

**Example Response:**
```json
{
  "questionId": 28,
  "topic": "Database",
  "answerGuide": "답변 가이드:\n핵심 키워드: ...\n간단 문장 예시: ..."
}
```

## 2-3. Reveal Best Answer (On Demand)
If you want to check the model answer, request best answer separately.

```bash
curl -X GET "http://localhost:8080/api/interviews/1/best-answer"
```

## 2-3-1. Regenerate Best Answer
If current best answer is not satisfactory, force-regenerate via AI and update DB.

```bash
curl -X POST "http://localhost:8080/api/interviews/1/best-answer/regenerate"
```

**Example Response:**
```json
{
  "questionId": 28,
  "topic": "Database",
  "bestAnswer": "실무 기준으로 보면 ..."
}
```
Best 답변은 질문 요청 시점에 생성하지 않고, DB에 저장된 `questions.best_answer` 값만 반환합니다.
`interview.best-answer.preload-on-startup=true`이면 앱 시작 시 누락된 Best 답변을 미리 생성해 저장합니다.

## 2-4. Get Current Question
Fetch the current active question for a specific session (useful for UI sync after admin deletion).

```bash
curl -X GET "http://localhost:8080/api/interviews/1/current-question"
```

## 3. Switch to Another Category
If the current category is not desired, switch to a different category question.

```bash
curl -X POST "http://localhost:8080/api/interviews/1/switch-category"
```

Optionally request a specific category:
```bash
curl -X POST "http://localhost:8080/api/interviews/1/switch-category?topic=Database"
```

**Example Response:**
```json
{
  "message": "카테고리를 변경했습니다: Spring -> Database",
  "switchedFromTopic": "Spring",
  "switchedToTopic": "Database",
  "nextQuestion": {
    "questionId": 19,
    "content": "MySQL InnoDB 엔진에서 Repeatable Read 격리 수준과 Phantom Read의 관계를 설명해 주세요.",
    "topic": "Database",
    "difficultyLevel": 1
  }
}
```

## 4. Delete Current Question Permanently
Delete the current question (including its follow-up subtree). Deleted questions are removed from DB and will not reappear after app restart.

```bash
curl -X DELETE "http://localhost:8080/api/interviews/1/current-question"
```

**Example Response:**
```json
{
  "feedback": "질문을 삭제했습니다. 삭제한 질문은 이후 리스트에서 제외됩니다.",
  "passed": false,
  "nextQuestion": {
    "questionId": 19,
    "content": "MySQL InnoDB 엔진에서 Repeatable Read 격리 수준과 Phantom Read의 관계를 설명해 주세요.",
    "topic": "Database",
    "difficultyLevel": 1
  },
  "finished": false
}
```

## 5. Question Management (List / Delete)
List all questions currently stored in DB:

```bash
curl -X GET "http://localhost:8080/api/questions"
```

Delete a specific question (including follow-up subtree):

```bash
curl -X DELETE "http://localhost:8080/api/questions/19"
```

**Example Response:**
```json
{
  "message": "질문을 삭제했습니다. 삭제된 질문은 앱 재실행 후에도 다시 나타나지 않습니다.",
  "deletedCount": 3,
  "affectedSessionCount": 1
}
```

Generate and persist missing best answers in batch:

```bash
curl -X POST "http://localhost:8080/api/questions/cache-best-answers"
```
이 API는 누락된 Best 답변을 미리 저장하는 용도이며, 이후 면접 진행 중에는 저장된 답변만 사용합니다.

## Notes
- Start questions and follow-up questions are selected dynamically, so returned questions vary by session.
- Seed data is inserted only when `questions` table is empty.
- 기본 DB는 파일 기반 H2(`./data/interviewdb`)로 설정되어 앱을 재시작해도 질문 삭제 내역이 유지됩니다.
- 답변 품질 점수(키워드 매칭 비율)에 따라 다음 질문 목표 난이도를 분기합니다.
  - score >= 0.80: 난이도 +2 (최대 3)
  - score >= 0.50: 난이도 +1 (최대 3)
  - score < 0.50: 현재 난이도 유지
- `keepDifficulty=true`를 사용하면 답변 제출/Pass 시 다음 질문 난이도를 현재 레벨로 유지합니다.
- 답변 가이드와 Best 답변은 분리되어 있으며, 각각 `answer-guide`, `best-answer` API를 호출할 때만 조회됩니다.
- OpenAI 연동이 활성화되어 있으면, 위 점수를 기반으로 맞춤 꼬리질문을 동적으로 생성합니다.
- OpenAI 호출이 실패하거나 비활성화되어 있으면 DB에 저장된 꼬리질문 트리로 자동 fallback 됩니다.

## OpenAI Integration
`application.yml` 또는 환경변수로 아래 값을 설정하세요.

```yaml
interview:
  openai:
    enabled: true
    api-key: ${OPENAI_API_KEY}
    model: gpt-4.1-mini
    base-url: https://api.openai.com/v1/responses
```

Before running:
```bash
export OPENAI_API_KEY="sk-..."
```

## Gemini Integration
`application.yml`에서 provider를 `gemini`로 변경하고 Gemini 키를 설정하세요.

```yaml
interview:
  ai:
    provider: gemini
  gemini:
    api-key: ${GEMINI_API_KEY}
    model: gemini-2.5-flash
    base-url: https://generativelanguage.googleapis.com/v1beta/models
```

Before running:
```bash
export GEMINI_API_KEY="AIza..."
```

## Runtime Requirements
- JDK 21
- Gradle Wrapper (`./gradlew`)
