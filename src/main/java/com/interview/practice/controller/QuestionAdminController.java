package com.interview.practice.controller;

import com.interview.practice.dto.BestAnswerCacheResponse;
import com.interview.practice.dto.QuestionBestAnswerUpdateRequest;
import com.interview.practice.dto.QuestionDeleteResponse;
import com.interview.practice.dto.QuestionManageDto;
import com.interview.practice.service.QuestionAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionAdminController {

    private final QuestionAdminService questionAdminService;

    public QuestionAdminController(QuestionAdminService questionAdminService) {
        this.questionAdminService = questionAdminService;
    }

    @GetMapping
    public ResponseEntity<List<QuestionManageDto>> listQuestions() {
        return ResponseEntity.ok(questionAdminService.listQuestions());
    }

    @DeleteMapping("/{questionId}")
    public ResponseEntity<QuestionDeleteResponse> deleteQuestion(@PathVariable Long questionId) {
        return ResponseEntity.ok(questionAdminService.deleteQuestion(questionId));
    }

    @PutMapping("/{questionId}/best-answer")
    public ResponseEntity<QuestionManageDto> updateBestAnswer(
            @PathVariable Long questionId,
            @RequestBody QuestionBestAnswerUpdateRequest request) {
        return ResponseEntity.ok(questionAdminService.updateBestAnswer(questionId, request.getBestAnswer()));
    }

    @PostMapping("/cache-best-answers")
    public ResponseEntity<BestAnswerCacheResponse> cacheBestAnswers() {
        return ResponseEntity.ok(questionAdminService.cacheMissingBestAnswers());
    }

    @PostMapping("/regenerate-templated-best-answers")
    public ResponseEntity<BestAnswerCacheResponse> regenerateTemplatedBestAnswers(
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(questionAdminService.regenerateTemplatedBestAnswers(limit));
    }
}
