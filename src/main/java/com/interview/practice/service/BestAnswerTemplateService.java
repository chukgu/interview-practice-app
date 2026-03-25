package com.interview.practice.service;

import com.interview.practice.domain.Question;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class BestAnswerTemplateService {

    public String build(Question question) {
        List<String> keywords = extractKeywords(question.getExpectedKeywords());
        String keywordLine = keywords.isEmpty() ? "핵심 개념, 동작 원리, 장단점" : String.join(", ", keywords);
        String first = keywords.isEmpty() ? "핵심 개념" : keywords.get(0);
        String second = keywords.size() > 1 ? keywords.get(1) : "동작 원리";

        return """
                이 질문은 %s 관점에서 설명하면 좋습니다.
                먼저 %s를 간단히 정의하고, %s가 실제 동작에서 어떤 역할을 하는지 순서대로 설명하세요.
                이후 실무에서 발생할 수 있는 트레이드오프(성능, 복잡도, 안정성)를 함께 언급하면 답변 완성도가 높아집니다.
                마지막으로 적용 사례나 장애 대응 경험을 한 줄로 덧붙이면 설득력이 좋아집니다.

                핵심 키워드: %s
                """.formatted(question.getTopic() == null ? "기술면접" : question.getTopic(), first, second, keywordLine).trim();
    }

    private List<String> extractKeywords(String expectedKeywords) {
        if (expectedKeywords == null || expectedKeywords.isBlank()) {
            return List.of();
        }

        return Arrays.stream(expectedKeywords.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .limit(5)
                .toList();
    }
}
