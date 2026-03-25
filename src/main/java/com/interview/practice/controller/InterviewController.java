package com.interview.practice.controller;

import com.interview.practice.dto.AnswerSubmitRequest;
import com.interview.practice.dto.AnswerSubmitResponse;
import com.interview.practice.dto.AnswerRevealResponse;
import com.interview.practice.dto.CategorySwitchResponse;
import com.interview.practice.dto.InterviewStartResponse;
import com.interview.practice.dto.QuestionDto;
import com.interview.practice.service.InterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/start")
    public ResponseEntity<InterviewStartResponse> startInterview(@RequestParam(defaultValue = "Candidate") String candidateName) {
        InterviewStartResponse response = interviewService.startInterview(candidateName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<AnswerSubmitResponse> submitAnswer(
            @PathVariable Long sessionId,
            @RequestBody AnswerSubmitRequest request) {
        AnswerSubmitResponse response = interviewService.submitAnswer(sessionId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/pass")
    public ResponseEntity<AnswerSubmitResponse> passQuestion(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "true") boolean keepDifficulty) {
        AnswerSubmitResponse response = interviewService.passQuestion(sessionId, keepDifficulty);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/next")
    public ResponseEntity<AnswerSubmitResponse> moveToNextQuestion(
            @PathVariable Long sessionId,
            @RequestParam(required = false) Integer level) {
        AnswerSubmitResponse response = interviewService.moveToNextQuestion(sessionId, level);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/answer-guide")
    public ResponseEntity<AnswerRevealResponse> revealAnswerGuide(@PathVariable Long sessionId) {
        AnswerRevealResponse response = interviewService.revealCurrentQuestionGuide(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/best-answer")
    public ResponseEntity<AnswerRevealResponse> revealBestAnswer(@PathVariable Long sessionId) {
        AnswerRevealResponse response = interviewService.revealCurrentQuestionBestAnswer(sessionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/best-answer/regenerate")
    public ResponseEntity<AnswerRevealResponse> regenerateBestAnswer(@PathVariable Long sessionId) {
        AnswerRevealResponse response = interviewService.regenerateCurrentQuestionBestAnswer(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/current-question")
    public ResponseEntity<QuestionDto> getCurrentQuestion(@PathVariable Long sessionId) {
        QuestionDto response = interviewService.getCurrentQuestion(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/asked-question-ids")
    public ResponseEntity<java.util.List<Long>> getAskedQuestionIds(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getAskedQuestionIds(sessionId));
    }

    @PutMapping("/{sessionId}/current-question")
    public ResponseEntity<QuestionDto> setCurrentQuestion(
            @PathVariable Long sessionId,
            @RequestParam Long questionId) {
        QuestionDto response = interviewService.setCurrentQuestion(sessionId, questionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/switch-category")
    public ResponseEntity<CategorySwitchResponse> switchCategory(
            @PathVariable Long sessionId,
            @RequestParam(required = false) String topic) {
        CategorySwitchResponse response = interviewService.switchCategory(sessionId, topic);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{sessionId}/current-question")
    public ResponseEntity<AnswerSubmitResponse> deleteCurrentQuestion(@PathVariable Long sessionId) {
        AnswerSubmitResponse response = interviewService.deleteCurrentQuestion(sessionId);
        return ResponseEntity.ok(response);
    }
}
