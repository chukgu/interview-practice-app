package com.interview.practice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.practice.domain.Question;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class OpenAiFollowUpService {

    private static final Logger log = LoggerFactory.getLogger(OpenAiFollowUpService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String provider;
    private final boolean openAiEnabled;
    private final String openAiApiKey;
    private final String openAiModel;
    private final String openAiBaseUrl;
    private final String geminiApiKey;
    private final String geminiModel;
    private final String geminiBaseUrl;

    public OpenAiFollowUpService(
            ObjectMapper objectMapper,
            @Value("${interview.ai.provider:openai}") String provider,
            @Value("${interview.openai.enabled:true}") boolean openAiEnabled,
            @Value("${interview.openai.api-key:}") String openAiApiKey,
            @Value("${interview.openai.model:gpt-4.1-mini}") String openAiModel,
            @Value("${interview.openai.base-url:https://api.openai.com/v1/responses}") String openAiBaseUrl,
            @Value("${interview.gemini.api-key:}") String geminiApiKey,
            @Value("${interview.gemini.model:gemini-1.5-flash}") String geminiModel,
            @Value("${interview.gemini.base-url:https://generativelanguage.googleapis.com/v1beta/models}") String geminiBaseUrl
    ) {
        this.objectMapper = objectMapper;
        this.provider = provider == null ? "openai" : provider.toLowerCase(Locale.ROOT);
        this.openAiEnabled = openAiEnabled;
        this.openAiApiKey = openAiApiKey;
        this.openAiModel = openAiModel;
        this.openAiBaseUrl = openAiBaseUrl;
        this.geminiApiKey = geminiApiKey;
        this.geminiModel = geminiModel;
        this.geminiBaseUrl = geminiBaseUrl;
        this.restClient = RestClient.builder()
                .build();
    }

    public Optional<Question> generateFollowUpQuestion(
            Question currentQuestion,
            String answerContent,
            double qualityScore,
            int targetDifficulty
    ) {
        if (!isEnabled() || !hasApiKey()) {
            return Optional.empty();
        }

        try {
            String prompt = buildFollowUpPrompt(currentQuestion, answerContent, qualityScore, targetDifficulty);
            String rawText = generateText(prompt);
            if (rawText == null || rawText.isBlank()) {
                return Optional.empty();
            }

            Question generated = toQuestion(currentQuestion.getTopic(), targetDifficulty, rawText);
            return Optional.of(generated);
        } catch (Exception e) {
            log.warn("OpenAI follow-up generation failed. Falling back to DB follow-up tree: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public boolean isEnabled() {
        if (isGeminiProvider()) {
            return true;
        }
        return openAiEnabled;
    }

    public boolean hasApiKey() {
        if (isGeminiProvider()) {
            return geminiApiKey != null && !geminiApiKey.isBlank();
        }
        return openAiApiKey != null && !openAiApiKey.isBlank();
    }

    public String currentProvider() {
        return provider;
    }

    public Optional<String> generateBestAnswer(Question question) {
        if (!isEnabled() || !hasApiKey()) {
            return Optional.empty();
        }

        try {
            String prompt = """
                    너는 시니어 백엔드 기술면접관이다.
                    아래 질문에 대해 모범 답변을 5~7문장으로 작성해라.
                    핵심 근거와 트레이드오프를 포함하고, 한국어로 작성한다.
                                        
                    질문: %s
                    핵심 키워드: %s
                    """.formatted(question.getContent(), question.getExpectedKeywords());

            String text = generateText(prompt);
            if (text == null || text.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(text.trim());
        } catch (Exception e) {
            log.warn("OpenAI best answer generation failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String buildFollowUpPrompt(
            Question currentQuestion,
            String answerContent,
            double qualityScore,
            int targetDifficulty
    ) {
        return """
                너는 8년차 백엔드 기술면접관이다.
                이전 질문: %s
                지원자 답변: %s
                답변 품질 점수(0~1): %.2f
                다음 목표 난이도(1~3): %d
                                
                위 정보를 바탕으로 꼬리질문 1개를 생성해라.
                출력은 반드시 JSON 한 줄로만 작성:
                {"question":"질문 내용","keywords":"키워드1, 키워드2, 키워드3"}
                """.formatted(currentQuestion.getContent(), answerContent, qualityScore, targetDifficulty);
    }

    private String generateText(String prompt) {
        if (isGeminiProvider()) {
            return callGemini(prompt);
        }
        return callOpenAi(prompt);
    }

    private String callOpenAi(String prompt) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", openAiModel);
        body.put("input", prompt);

        JsonNode response = restClient.post()
                .uri(openAiBaseUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + openAiApiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            return null;
        }

        return extractOutputText(response);
    }

    private String callGemini(String prompt) {
        Map<String, Object> part = new LinkedHashMap<>();
        part.put("text", prompt);

        Map<String, Object> content = new LinkedHashMap<>();
        content.put("parts", java.util.List.of(part));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("contents", java.util.List.of(content));

        String uri = geminiBaseUrl + "/" + geminiModel + ":generateContent?key=" + geminiApiKey;
        JsonNode response = restClient.post()
                .uri(uri)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            return null;
        }
        return extractGeminiOutputText(response);
    }

    private boolean isGeminiProvider() {
        return "gemini".equalsIgnoreCase(provider);
    }

    private String extractGeminiOutputText(JsonNode root) {
        JsonNode candidates = root.path("candidates");
        if (!candidates.isArray()) {
            return null;
        }

        for (JsonNode candidate : candidates) {
            JsonNode parts = candidate.path("content").path("parts");
            if (!parts.isArray()) {
                continue;
            }
            for (JsonNode p : parts) {
                String text = p.path("text").asText();
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
        }
        return null;
    }

    private Question toQuestion(String topic, int difficultyLevel, String rawText) throws Exception {
        String cleaned = stripCodeFence(rawText).trim();
        JsonNode node = objectMapper.readTree(cleaned);

        String questionContent = node.path("question").asText();
        if (questionContent == null || questionContent.isBlank()) {
            throw new IllegalArgumentException("Missing 'question' in OpenAI response.");
        }
        if (questionContent.length() > 1000) {
            questionContent = questionContent.substring(0, 1000);
        }

        Question question = new Question();
        question.setTopic(topic);
        question.setDifficultyLevel(difficultyLevel);
        question.setContent(questionContent);
        question.setExpectedKeywords(node.path("keywords").asText(""));
        return question;
    }

    private String stripCodeFence(String text) {
        String trimmed = text.trim();
        if (!trimmed.startsWith("```")) {
            return trimmed;
        }

        String noFront = trimmed.replaceFirst("^```(?:json)?\\s*", "");
        return noFront.replaceFirst("\\s*```$", "");
    }

    private String extractOutputText(JsonNode root) {
        JsonNode outputText = root.path("output_text");
        if (!outputText.isMissingNode() && !outputText.isNull() && !outputText.asText().isBlank()) {
            return outputText.asText();
        }

        JsonNode output = root.path("output");
        if (!output.isArray()) {
            return null;
        }

        for (JsonNode item : output) {
            JsonNode content = item.path("content");
            if (!content.isArray()) {
                continue;
            }
            for (JsonNode c : content) {
                String text = c.path("text").asText();
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
        }
        return null;
    }
}
