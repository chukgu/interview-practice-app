package com.interview.practice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/api/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", "interview-practice-app");
        body.put("message", "API server is running. Use endpoints below.");
        body.put("startInterview", "POST /api/interviews/start?candidateName=YourName");
        body.put("submitAnswer", "POST /api/interviews/{sessionId}/answer");
        body.put("currentQuestion", "GET /api/interviews/{sessionId}/current-question");
        body.put("questionList", "GET /api/questions");
        body.put("deleteQuestion", "DELETE /api/questions/{questionId}");
        body.put("cacheBestAnswers", "POST /api/questions/cache-best-answers");
        body.put("h2Console", "GET /h2-console");
        body.put("guide", "API_GUIDE.md");
        return ResponseEntity.ok(body);
    }
}
