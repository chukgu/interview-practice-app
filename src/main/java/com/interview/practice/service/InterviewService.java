package com.interview.practice.service;

import com.interview.practice.domain.Answer;
import com.interview.practice.domain.InterviewSession;
import com.interview.practice.domain.Question;
import com.interview.practice.dto.AnswerSubmitRequest;
import com.interview.practice.dto.AnswerSubmitResponse;
import com.interview.practice.dto.AnswerRevealResponse;
import com.interview.practice.dto.CategorySwitchResponse;
import com.interview.practice.dto.InterviewStartResponse;
import com.interview.practice.dto.QuestionDto;
import com.interview.practice.repository.AnswerRepository;
import com.interview.practice.repository.InterviewSessionRepository;
import com.interview.practice.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class InterviewService {

    private final InterviewSessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final OpenAiFollowUpService openAiFollowUpService;
    private final BestAnswerTemplateService bestAnswerTemplateService;

    public InterviewService(InterviewSessionRepository sessionRepository,
                            QuestionRepository questionRepository,
                            AnswerRepository answerRepository,
                            OpenAiFollowUpService openAiFollowUpService,
                            BestAnswerTemplateService bestAnswerTemplateService) {
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.openAiFollowUpService = openAiFollowUpService;
        this.bestAnswerTemplateService = bestAnswerTemplateService;
    }

    @Transactional
    public InterviewStartResponse startInterview(String candidateName) {
        InterviewSession session = new InterviewSession();
        session.setCandidateName(candidateName);
        session.setStatus("IN_PROGRESS");
        
        // Pick a random root question to start
        List<Question> rootQuestions = questionRepository.findByParentQuestionIdIsNull();
        if (rootQuestions.isEmpty()) {
            throw new IllegalStateException("No starting questions found! Run data initializer first.");
        }

        Question firstQuestion = rootQuestions.get(
                ThreadLocalRandom.current().nextInt(rootQuestions.size())
        );
        session.setCurrentQuestionId(firstQuestion.getId());
        session = sessionRepository.save(session);
        
        return new InterviewStartResponse(
                session.getId(),
                convertToDto(firstQuestion)
        );
    }

    @Transactional
    public AnswerSubmitResponse submitAnswer(Long sessionId, AnswerSubmitRequest request) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        
        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Interview session is already " + session.getStatus());
        }

        Question currentQuestion = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new IllegalStateException("Current question not found"));

        // 1. Evaluate answer (Simple keyword matching for POC)
        EvaluationResult evaluation = evaluateAnswer(currentQuestion, request.getContent());
        String feedback = buildFeedback(currentQuestion, evaluation);

        // 2. Save Answer
        Answer answer = new Answer();
        answer.setSessionId(sessionId);
        answer.setQuestionId(currentQuestion.getId());
        answer.setContent(request.getContent());
        answer.setFeedback(feedback);
        answer.setPassed(evaluation.passed());
        answerRepository.save(answer);

        // 3. Find next question (quality-based difficulty branching)
        boolean keepDifficulty = request.getKeepDifficulty() != null && request.getKeepDifficulty();
        int targetDifficulty = keepDifficulty
                ? currentQuestion.getDifficultyLevel()
                : determineTargetDifficulty(currentQuestion.getDifficultyLevel(), evaluation.qualityScore());

        Question nextQuestion;
        if (keepDifficulty) {
            nextQuestion = openAiFollowUpService.generateFollowUpQuestion(
                    currentQuestion,
                    request.getContent(),
                    evaluation.qualityScore(),
                    targetDifficulty
            ).map(generated -> {
                generated.setParentQuestionId(currentQuestion.getId());
                return questionRepository.save(generated);
            }).orElseGet(() -> choosePassReplacementQuestion(currentQuestion, targetDifficulty, true));
        } else {
            nextQuestion = openAiFollowUpService.generateFollowUpQuestion(
                    currentQuestion,
                    request.getContent(),
                    evaluation.qualityScore(),
                    targetDifficulty
            ).map(generated -> {
                generated.setParentQuestionId(currentQuestion.getId());
                return questionRepository.save(generated);
            }).orElseGet(() -> chooseNextQuestionFromDb(currentQuestion, targetDifficulty));
        }

        if (nextQuestion == null) {
            // No more follow-ups in this topic tree. For POC, end interview.
            session.setStatus("COMPLETED");
            session.setCurrentQuestionId(null);
            sessionRepository.save(session);

            return new AnswerSubmitResponse(feedback + " 수고하셨습니다. 면접이 종료되었습니다.", evaluation.passed(), null, true);
        }

        session.setCurrentQuestionId(nextQuestion.getId());
        sessionRepository.save(session);

        String feedbackWithMode = keepDifficulty
                ? feedback + " (난이도 유지 모드)"
                : feedback;
        return new AnswerSubmitResponse(feedbackWithMode, evaluation.passed(), convertToDto(nextQuestion), false);
    }

    @Transactional
    public AnswerSubmitResponse passQuestion(Long sessionId, boolean keepDifficulty) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Interview session is already " + session.getStatus());
        }

        Question currentQuestion = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new IllegalStateException("Current question not found"));

        int targetDifficulty = keepDifficulty
                ? currentQuestion.getDifficultyLevel()
                : Math.min(3, currentQuestion.getDifficultyLevel() + 1);

        Question nextQuestion = choosePassReplacementQuestion(currentQuestion, targetDifficulty, keepDifficulty);
        if (nextQuestion == null) {
            session.setStatus("COMPLETED");
            session.setCurrentQuestionId(null);
            sessionRepository.save(session);
            return new AnswerSubmitResponse("질문을 pass 처리했습니다. 더 이상 진행할 질문이 없어 면접이 종료되었습니다.", false, null, true);
        }

        Answer answer = new Answer();
        answer.setSessionId(sessionId);
        answer.setQuestionId(currentQuestion.getId());
        answer.setContent("[PASS]");
        answer.setFeedback("질문을 pass 했습니다.");
        answer.setPassed(false);
        answerRepository.save(answer);

        session.setCurrentQuestionId(nextQuestion.getId());
        sessionRepository.save(session);

        String feedback = keepDifficulty
                ? "질문을 pass 했습니다. 난이도를 유지한 다음 질문으로 이동합니다."
                : "질문을 pass 했습니다. 다음 질문은 난이도를 조정해 제공합니다.";
        return new AnswerSubmitResponse(feedback, false, convertToDto(nextQuestion), false);
    }

    @Transactional
    public AnswerSubmitResponse moveToNextQuestion(Long sessionId, Integer level) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Interview session is already " + session.getStatus());
        }

        Question currentQuestion = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new IllegalStateException("Current question not found"));

        int targetDifficulty = level == null ? currentQuestion.getDifficultyLevel() : level;
        if (targetDifficulty < 1 || targetDifficulty > 3) {
            throw new IllegalArgumentException("level must be between 1 and 3");
        }

        Question nextQuestion = chooseExactLevelReplacementQuestion(currentQuestion, targetDifficulty);
        if (nextQuestion == null) {
            session.setStatus("COMPLETED");
            session.setCurrentQuestionId(null);
            sessionRepository.save(session);
            return new AnswerSubmitResponse(
                    "선택한 레벨(" + targetDifficulty + ")에 해당하는 다음 질문이 없어 면접이 종료되었습니다.",
                    false,
                    null,
                    true
            );
        }

        session.setCurrentQuestionId(nextQuestion.getId());
        sessionRepository.save(session);

        String message = "레벨 " + targetDifficulty + " 질문으로 이동했습니다.";

        return new AnswerSubmitResponse(message, false, convertToDto(nextQuestion), false);
    }

    @Transactional
    public CategorySwitchResponse switchCategory(Long sessionId, String preferredTopic) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Interview session is already " + session.getStatus());
        }

        Question currentQuestion = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new IllegalStateException("Current question not found"));

        List<Question> rootQuestions = questionRepository.findByParentQuestionIdIsNull();
        if (rootQuestions.isEmpty()) {
            throw new IllegalStateException("No root questions available.");
        }

        String currentTopic = currentQuestion.getTopic();
        List<Question> candidates;

        if (preferredTopic != null && !preferredTopic.isBlank()) {
            String targetTopic = preferredTopic.trim();
            candidates = rootQuestions.stream()
                    .filter(q -> sameTopic(q.getTopic(), targetTopic))
                    .toList();

            if (candidates.isEmpty()) {
                throw new IllegalArgumentException("Requested topic not found: " + targetTopic);
            }

            if (sameTopic(currentTopic, targetTopic)) {
                candidates = rootQuestions.stream()
                        .filter(q -> !sameTopic(q.getTopic(), currentTopic))
                        .toList();
            }
        } else {
            candidates = rootQuestions.stream()
                    .filter(q -> !sameTopic(q.getTopic(), currentTopic))
                    .toList();
        }

        if (candidates.isEmpty()) {
            throw new IllegalStateException("No alternative category question is available right now.");
        }

        Question nextQuestion = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        session.setCurrentQuestionId(nextQuestion.getId());
        sessionRepository.save(session);

        String message = "카테고리를 변경했습니다: " + currentTopic + " -> " + nextQuestion.getTopic();
        return new CategorySwitchResponse(
                message,
                currentTopic,
                nextQuestion.getTopic(),
                convertToDto(nextQuestion)
        );
    }

    @Transactional
    public AnswerSubmitResponse deleteCurrentQuestion(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Interview session is already " + session.getStatus());
        }

        if (session.getCurrentQuestionId() == null) {
            throw new IllegalStateException("No current question in this session.");
        }

        Question currentQuestion = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new IllegalStateException("Current question not found"));

        Set<Long> questionIdsToDelete = collectSubtreeQuestionIds(currentQuestion.getId());
        questionRepository.deleteAllById(questionIdsToDelete);

        Question nextQuestion = chooseReplacementAfterDelete(currentQuestion);
        if (nextQuestion == null) {
            session.setStatus("COMPLETED");
            session.setCurrentQuestionId(null);
            sessionRepository.save(session);
            return new AnswerSubmitResponse(
                    "질문을 삭제했습니다. 더 이상 진행할 질문이 없어 면접이 종료되었습니다.",
                    false,
                    null,
                    true
            );
        }

        session.setCurrentQuestionId(nextQuestion.getId());
        sessionRepository.save(session);

        return new AnswerSubmitResponse(
                "질문을 삭제했습니다. 삭제한 질문은 이후 리스트에서 제외됩니다.",
                false,
                convertToDto(nextQuestion),
                false
        );
    }

    @Transactional(readOnly = true)
    public AnswerRevealResponse revealCurrentQuestionGuide(Long sessionId) {
        Question currentQuestion = getCurrentQuestionBySession(sessionId);
        String answerGuide = buildLocalAnswerGuide(currentQuestion);

        return new AnswerRevealResponse(
                currentQuestion.getId(),
                currentQuestion.getTopic(),
                answerGuide,
                null
        );
    }

    @Transactional(readOnly = true)
    public QuestionDto getCurrentQuestion(Long sessionId) {
        Question currentQuestion = getCurrentQuestionBySession(sessionId);
        return convertToDto(currentQuestion);
    }

    @Transactional(readOnly = true)
    public List<Long> getAskedQuestionIds(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        Set<Long> asked = new HashSet<>();
        answerRepository.findBySessionId(sessionId).stream()
                .map(Answer::getQuestionId)
                .filter(Objects::nonNull)
                .forEach(asked::add);

        if (session.getCurrentQuestionId() != null) {
            asked.add(session.getCurrentQuestionId());
        }

        return asked.stream().toList();
    }

    @Transactional
    public QuestionDto setCurrentQuestion(Long sessionId, Long questionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Interview session is already " + session.getStatus());
        }

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found: " + questionId));

        session.setCurrentQuestionId(question.getId());
        sessionRepository.save(session);

        return convertToDto(question);
    }

    @Transactional
    public AnswerRevealResponse revealCurrentQuestionBestAnswer(Long sessionId) {
        Question currentQuestion = getCurrentQuestionBySession(sessionId);
        String bestAnswer = getStoredBestAnswer(currentQuestion);

        return new AnswerRevealResponse(
                currentQuestion.getId(),
                currentQuestion.getTopic(),
                null,
                bestAnswer
        );
    }

    @Transactional
    public AnswerRevealResponse regenerateCurrentQuestionBestAnswer(Long sessionId) {
        Question currentQuestion = getCurrentQuestionBySession(sessionId);

        String regenerated = openAiFollowUpService.generateBestAnswer(currentQuestion)
                .orElseThrow(() -> new IllegalStateException("AI 기반 답변 재생성에 실패했습니다. 잠시 후 다시 시도해 주세요."));

        currentQuestion.setBestAnswer(regenerated);
        questionRepository.save(currentQuestion);

        return new AnswerRevealResponse(
                currentQuestion.getId(),
                currentQuestion.getTopic(),
                null,
                regenerated
        );
    }

    private String getStoredBestAnswer(Question question) {
        if (question.getBestAnswer() != null && !question.getBestAnswer().isBlank()) {
            return question.getBestAnswer();
        }
        String bestAnswer = openAiFollowUpService.generateBestAnswer(question)
                .orElseGet(() -> bestAnswerTemplateService.build(question));
        question.setBestAnswer(bestAnswer);
        questionRepository.save(question);
        return bestAnswer;
    }

    private Question getCurrentQuestionBySession(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (session.getCurrentQuestionId() == null) {
            throw new IllegalStateException("No current question in this session.");
        }

        return questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new IllegalStateException("Current question not found"));
    }

    private String buildBestAnswerFallbackMessage() {
        if (!openAiFollowUpService.isEnabled()) {
            return "AI 연동이 비활성화되어 있습니다. 설정을 확인해 주세요.";
        }
        if (!openAiFollowUpService.hasApiKey()) {
            if ("gemini".equalsIgnoreCase(openAiFollowUpService.currentProvider())) {
                return "GEMINI_API_KEY가 설정되지 않아 Best 답변을 생성할 수 없습니다.";
            }
            return "OPENAI_API_KEY가 설정되지 않아 Best 답변을 생성할 수 없습니다.";
        }
        if ("gemini".equalsIgnoreCase(openAiFollowUpService.currentProvider())) {
            return "Gemini 호출 중 오류가 발생해 Best 답변을 생성하지 못했습니다. 잠시 후 다시 시도해 주세요.";
        }
        return "OpenAI 호출 중 오류가 발생해 Best 답변을 생성하지 못했습니다. 잠시 후 다시 시도해 주세요.";
    }

    private Question chooseNextQuestionFromDb(Question currentQuestion, int targetDifficulty) {
        List<Question> followUpQuestions = questionRepository.findByParentQuestionId(currentQuestion.getId());

        if (followUpQuestions.isEmpty()) {
            return null;
        }

        List<Question> closestByDifficulty = followUpQuestions.stream()
                .filter(q -> q.getDifficultyLevel() == targetDifficulty)
                .toList();

        if (closestByDifficulty.isEmpty()) {
            int minDistance = followUpQuestions.stream()
                    .mapToInt(q -> Math.abs(q.getDifficultyLevel() - targetDifficulty))
                    .min()
                    .orElse(0);

            closestByDifficulty = followUpQuestions.stream()
                    .filter(q -> Math.abs(q.getDifficultyLevel() - targetDifficulty) == minDistance)
                    .toList();
        }

        return closestByDifficulty.get(ThreadLocalRandom.current().nextInt(closestByDifficulty.size()));
    }

    private Question choosePassReplacementQuestion(Question currentQuestion, int targetDifficulty, boolean keepDifficulty) {
        List<Question> siblingQuestions = questionRepository.findByParentQuestionId(currentQuestion.getParentQuestionId()).stream()
                .filter(q -> !q.getId().equals(currentQuestion.getId()))
                .toList();

        Question fromSiblings = chooseClosestByDifficulty(siblingQuestions, targetDifficulty);
        if (fromSiblings != null) {
            return fromSiblings;
        }

        List<Question> sameTopic = questionRepository.findByTopicAndDifficultyLevel(
                currentQuestion.getTopic(),
                targetDifficulty
        ).stream().filter(q -> !q.getId().equals(currentQuestion.getId())).toList();
        if (!sameTopic.isEmpty()) {
            return sameTopic.get(ThreadLocalRandom.current().nextInt(sameTopic.size()));
        }

        if (!keepDifficulty) {
            List<Question> fallbackSameDiff = questionRepository.findByTopicAndDifficultyLevel(
                    currentQuestion.getTopic(),
                    currentQuestion.getDifficultyLevel()
            ).stream().filter(q -> !q.getId().equals(currentQuestion.getId())).toList();
            if (!fallbackSameDiff.isEmpty()) {
                return fallbackSameDiff.get(ThreadLocalRandom.current().nextInt(fallbackSameDiff.size()));
            }
        }

        List<Question> rootAlternatives = questionRepository.findByParentQuestionIdIsNull().stream()
                .filter(q -> !q.getId().equals(currentQuestion.getId()))
                .filter(q -> q.getDifficultyLevel() == targetDifficulty)
                .toList();

        if (!rootAlternatives.isEmpty()) {
            return rootAlternatives.get(ThreadLocalRandom.current().nextInt(rootAlternatives.size()));
        }

        return null;
    }

    private Question chooseExactLevelReplacementQuestion(Question currentQuestion, int targetDifficulty) {
        List<Question> siblingQuestions = questionRepository.findByParentQuestionId(currentQuestion.getParentQuestionId()).stream()
                .filter(q -> !q.getId().equals(currentQuestion.getId()))
                .filter(q -> q.getDifficultyLevel() == targetDifficulty)
                .toList();
        if (!siblingQuestions.isEmpty()) {
            return siblingQuestions.get(ThreadLocalRandom.current().nextInt(siblingQuestions.size()));
        }

        List<Question> sameTopic = questionRepository.findByTopicAndDifficultyLevel(
                currentQuestion.getTopic(),
                targetDifficulty
        ).stream()
                .filter(q -> !q.getId().equals(currentQuestion.getId()))
                .toList();
        if (!sameTopic.isEmpty()) {
            return sameTopic.get(ThreadLocalRandom.current().nextInt(sameTopic.size()));
        }

        List<Question> anyExactLevel = questionRepository.findAll().stream()
                .filter(q -> !q.getId().equals(currentQuestion.getId()))
                .filter(q -> q.getDifficultyLevel() == targetDifficulty)
                .toList();
        if (!anyExactLevel.isEmpty()) {
            return anyExactLevel.get(ThreadLocalRandom.current().nextInt(anyExactLevel.size()));
        }

        return null;
    }

    private Question chooseClosestByDifficulty(List<Question> questions, int targetDifficulty) {
        if (questions.isEmpty()) {
            return null;
        }

        List<Question> exact = questions.stream()
                .filter(q -> q.getDifficultyLevel() == targetDifficulty)
                .toList();
        if (!exact.isEmpty()) {
            return exact.get(ThreadLocalRandom.current().nextInt(exact.size()));
        }

        int minDistance = questions.stream()
                .mapToInt(q -> Math.abs(q.getDifficultyLevel() - targetDifficulty))
                .min()
                .orElse(0);

        List<Question> closest = questions.stream()
                .filter(q -> Math.abs(q.getDifficultyLevel() - targetDifficulty) == minDistance)
                .toList();

        return closest.get(ThreadLocalRandom.current().nextInt(closest.size()));
    }

    private Set<Long> collectSubtreeQuestionIds(Long rootQuestionId) {
        List<Question> allQuestions = questionRepository.findAll();
        Set<Long> toDelete = new HashSet<>();
        toDelete.add(rootQuestionId);

        boolean changed;
        do {
            changed = false;
            for (Question question : allQuestions) {
                Long parentId = question.getParentQuestionId();
                if (parentId != null && toDelete.contains(parentId) && toDelete.add(question.getId())) {
                    changed = true;
                }
            }
        } while (changed);

        return toDelete;
    }

    private Question chooseReplacementAfterDelete(Question deletedQuestion) {
        List<Question> remainingQuestions = questionRepository.findAll();
        if (remainingQuestions.isEmpty()) {
            return null;
        }

        List<Question> siblings = remainingQuestions.stream()
                .filter(q -> Objects.equals(q.getParentQuestionId(), deletedQuestion.getParentQuestionId()))
                .toList();
        Question fromSiblings = chooseClosestByDifficulty(siblings, deletedQuestion.getDifficultyLevel());
        if (fromSiblings != null) {
            return fromSiblings;
        }

        List<Question> sameTopic = remainingQuestions.stream()
                .filter(q -> sameTopic(q.getTopic(), deletedQuestion.getTopic()))
                .toList();
        Question fromSameTopic = chooseClosestByDifficulty(sameTopic, deletedQuestion.getDifficultyLevel());
        if (fromSameTopic != null) {
            return fromSameTopic;
        }

        List<Question> roots = remainingQuestions.stream()
                .filter(q -> q.getParentQuestionId() == null)
                .toList();
        if (roots.isEmpty()) {
            return null;
        }
        return roots.get(ThreadLocalRandom.current().nextInt(roots.size()));
    }

    private boolean sameTopic(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.equalsIgnoreCase(b);
    }

    private String buildLocalAnswerGuide(Question question) {
        if (question.getExpectedKeywords() == null || question.getExpectedKeywords().isBlank()) {
            return "핵심 키워드 2~3개를 먼저 말하고, 각 키워드를 한 문장씩 설명한 뒤 마지막에 트레이드오프를 한 문장으로 정리해 보세요.";
        }

        List<String> keywords = java.util.Arrays.stream(question.getExpectedKeywords().split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();

        if (keywords.isEmpty()) {
            return "핵심 키워드 2~3개를 먼저 말하고, 각 키워드를 한 문장씩 설명한 뒤 마지막에 트레이드오프를 한 문장으로 정리해 보세요.";
        }

        String keywordLine = String.join(", ", keywords);
        String firstKeyword = keywords.get(0);
        String secondKeyword = keywords.size() > 1 ? keywords.get(1) : keywords.get(0);

        return """
                답변 가이드:
                핵심 키워드: %s
                간단 문장 예시: "%s를 먼저 정의하고, %s가 실제 동작에서 어떤 역할을 하는지 설명한 뒤, 마지막에 트레이드오프를 정리하세요."
                """.formatted(keywordLine, firstKeyword, secondKeyword);
    }

    private String buildFeedback(Question question, EvaluationResult evaluation) {
        String qualityText = switch (evaluation.qualityTier()) {
            case "HIGH" -> "상";
            case "MEDIUM" -> "중";
            default -> "하";
        };

        if (evaluation.passed()) {
            return "좋은 답변입니다! 핵심 키워드가 잘 포함되어 있습니다. "
                    + "(품질 점수: %.2f, 등급: %s)".formatted(evaluation.qualityScore(), qualityText);
        }

        return "기대하는 핵심 키워드(" + question.getExpectedKeywords() + ")가 부족합니다. "
                + "(품질 점수: %.2f, 등급: %s)".formatted(evaluation.qualityScore(), qualityText);
    }

    private int determineTargetDifficulty(int currentDifficulty, double qualityScore) {
        if (qualityScore >= 0.80) {
            return Math.min(3, currentDifficulty + 2);
        }
        if (qualityScore >= 0.50) {
            return Math.min(3, currentDifficulty + 1);
        }
        return Math.max(1, currentDifficulty);
    }

    // Simple naive evaluation logic with score
    private EvaluationResult evaluateAnswer(Question question, String answerContent) {
        if (question.getExpectedKeywords() == null || question.getExpectedKeywords().isBlank()) {
            return new EvaluationResult(true, 1.0, "HIGH");
        }

        String[] keywords = question.getExpectedKeywords().split(",");
        int matchCount = 0;
        String contentLower = answerContent == null ? "" : answerContent.toLowerCase(Locale.ROOT);

        for (String keyword : keywords) {
            // Trim and convert to lower case for naive matching
            if (contentLower.contains(keyword.trim().toLowerCase(Locale.ROOT))) {
                matchCount++;
            }
        }

        double qualityScore = keywords.length == 0 ? 0 : (double) matchCount / keywords.length;
        boolean passed = qualityScore >= 0.50;
        String qualityTier = qualityScore >= 0.80 ? "HIGH" : (qualityScore >= 0.50 ? "MEDIUM" : "LOW");

        return new EvaluationResult(passed, qualityScore, qualityTier);
    }

    private QuestionDto convertToDto(Question q) {
        return new QuestionDto(q.getId(), q.getContent(), q.getTopic(), q.getDifficultyLevel());
    }

    private record EvaluationResult(boolean passed, double qualityScore, String qualityTier) {
    }
}
