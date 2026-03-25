package com.interview.practice.service;

import com.interview.practice.domain.InterviewSession;
import com.interview.practice.domain.Question;
import com.interview.practice.dto.BestAnswerCacheResponse;
import com.interview.practice.dto.QuestionDeleteResponse;
import com.interview.practice.dto.QuestionManageDto;
import com.interview.practice.repository.AnswerRepository;
import com.interview.practice.repository.InterviewSessionRepository;
import com.interview.practice.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class QuestionAdminService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final InterviewSessionRepository sessionRepository;
    private final OpenAiFollowUpService openAiFollowUpService;
    private final BestAnswerTemplateService bestAnswerTemplateService;

    public QuestionAdminService(QuestionRepository questionRepository,
                                AnswerRepository answerRepository,
                                InterviewSessionRepository sessionRepository,
                                OpenAiFollowUpService openAiFollowUpService,
                                BestAnswerTemplateService bestAnswerTemplateService) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.sessionRepository = sessionRepository;
        this.openAiFollowUpService = openAiFollowUpService;
        this.bestAnswerTemplateService = bestAnswerTemplateService;
    }

    @Transactional(readOnly = true)
    public List<QuestionManageDto> listQuestions() {
        return questionRepository.findAllByOrderByTopicAscDifficultyLevelAscIdAsc().stream()
                .map(this::toManageDto)
                .toList();
    }

    @Transactional
    public QuestionDeleteResponse deleteQuestion(Long questionId) {
        Question target = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));

        Set<Long> idsToDelete = collectSubtreeQuestionIds(target.getId());
        List<InterviewSession> activeSessions = sessionRepository.findByStatus("IN_PROGRESS");

        List<InterviewSession> impactedSessions = activeSessions.stream()
                .filter(s -> s.getCurrentQuestionId() != null && idsToDelete.contains(s.getCurrentQuestionId()))
                .collect(Collectors.toList());

        answerRepository.deleteByQuestionIdIn(idsToDelete);
        questionRepository.deleteAllById(idsToDelete);

        List<Question> remaining = questionRepository.findAll();
        for (InterviewSession session : impactedSessions) {
            Question replacement = chooseReplacementQuestion(remaining);
            if (replacement == null) {
                session.setCurrentQuestionId(null);
                session.setStatus("COMPLETED");
            } else {
                session.setCurrentQuestionId(replacement.getId());
            }
        }
        if (!impactedSessions.isEmpty()) {
            sessionRepository.saveAll(impactedSessions);
        }

        return new QuestionDeleteResponse(
                "질문을 삭제했습니다. 삭제된 질문은 앱 재실행 후에도 다시 나타나지 않습니다.",
                idsToDelete.size(),
                impactedSessions.size()
        );
    }

    @Transactional
    public BestAnswerCacheResponse cacheMissingBestAnswers() {
        boolean aiAvailable = openAiFollowUpService.isEnabled() && openAiFollowUpService.hasApiKey();

        int generated = 0;
        int skipped = 0;
        List<Question> questions = questionRepository.findAll();
        for (Question question : questions) {
            if (question.getBestAnswer() != null && !question.getBestAnswer().isBlank()) {
                skipped++;
                continue;
            }

            String bestAnswer = aiAvailable
                    ? openAiFollowUpService.generateBestAnswer(question)
                        .orElseGet(() -> bestAnswerTemplateService.build(question))
                    : bestAnswerTemplateService.build(question);

            question.setBestAnswer(bestAnswer);
            questionRepository.save(question);
            generated++;
        }

        return new BestAnswerCacheResponse(
                aiAvailable
                        ? "Best 답변 저장 생성을 완료했습니다."
                        : "AI 키 없이 로컬 템플릿 기반 Best 답변 저장을 완료했습니다.",
                generated,
                skipped
        );
    }

    @Transactional
    public BestAnswerCacheResponse regenerateTemplatedBestAnswers(int limit) {
        int target = Math.max(1, limit);
        int regenerated = 0;
        int skipped = 0;

        List<Question> templated = questionRepository.findAll().stream()
                .filter(this::isTemplatedBestAnswer)
                .limit(target)
                .toList();

        if (templated.isEmpty()) {
            return new BestAnswerCacheResponse("재생성 대상 템플릿 Best 답변이 없습니다.", 0, 0);
        }

        boolean aiAvailable = openAiFollowUpService.isEnabled() && openAiFollowUpService.hasApiKey();
        for (Question question : templated) {
            if (!aiAvailable) {
                skipped++;
                continue;
            }

            var generated = openAiFollowUpService.generateBestAnswer(question);
            if (generated.isPresent()) {
                question.setBestAnswer(generated.get());
                questionRepository.save(question);
                regenerated++;
            } else {
                skipped++;
            }
        }

        return new BestAnswerCacheResponse(
                aiAvailable
                        ? "템플릿 Best 답변 재생성을 완료했습니다."
                        : "AI 키가 없어 템플릿 Best 답변 재생성을 건너뛰었습니다.",
                regenerated,
                skipped
        );
    }

    @Transactional
    public QuestionManageDto updateBestAnswer(Long questionId, String bestAnswer) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));

        String normalized = bestAnswer == null ? null : bestAnswer.trim();
        question.setBestAnswer((normalized == null || normalized.isBlank()) ? null : bestAnswer);
        questionRepository.save(question);

        return toManageDto(question);
    }

    private boolean isTemplatedBestAnswer(Question question) {
        if (question.getBestAnswer() == null) {
            return false;
        }
        String text = question.getBestAnswer().trim();
        return text.startsWith("이 질문은 ")
                && text.contains("관점에서 설명하면 좋습니다.");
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

    private Question chooseReplacementQuestion(List<Question> remainingQuestions) {
        if (remainingQuestions.isEmpty()) {
            return null;
        }

        List<Question> roots = remainingQuestions.stream()
                .filter(q -> q.getParentQuestionId() == null)
                .toList();
        List<Question> candidates = roots.isEmpty() ? remainingQuestions : roots;
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    private QuestionManageDto toManageDto(Question q) {
        return new QuestionManageDto(
                q.getId(),
                q.getContent(),
                q.getTopic(),
                q.getDifficultyLevel(),
                q.getParentQuestionId(),
                q.getBestAnswer()
        );
    }
}
