package com.interview.practice.service;

import com.interview.practice.domain.Question;
import com.interview.practice.repository.QuestionRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class BestAnswerInitializer {

    private static final Logger log = LoggerFactory.getLogger(BestAnswerInitializer.class);

    private final QuestionRepository questionRepository;
    private final BestAnswerTemplateService bestAnswerTemplateService;
    private final OpenAiFollowUpService openAiFollowUpService;
    private final boolean preloadOnStartup;

    public BestAnswerInitializer(
            QuestionRepository questionRepository,
            BestAnswerTemplateService bestAnswerTemplateService,
            OpenAiFollowUpService openAiFollowUpService,
            @Value("${interview.best-answer.preload-on-startup:true}") boolean preloadOnStartup
    ) {
        this.questionRepository = questionRepository;
        this.bestAnswerTemplateService = bestAnswerTemplateService;
        this.openAiFollowUpService = openAiFollowUpService;
        this.preloadOnStartup = preloadOnStartup;
    }

    @PostConstruct
    @Transactional
    public void preloadBestAnswers() {
        if (!preloadOnStartup) {
            return;
        }
        List<Question> targets = questionRepository.findByBestAnswerIsNull();
        int generated = 0;
        int maxToGenerate = 20;

        for (Question question : targets) {
            if (generated >= maxToGenerate) {
                break;
            }
            String bestAnswer = openAiFollowUpService.generateBestAnswer(question)
                    .orElseGet(() -> bestAnswerTemplateService.build(question));
            question.setBestAnswer(bestAnswer);
            questionRepository.save(question);
            generated++;
        }

        log.info("Best answer preload finished. generated={}, skipped={}, mode={}",
                generated,
                Math.max(0, targets.size() - generated),
                "LLM (or Template Fallback)"
        );
    }
}
