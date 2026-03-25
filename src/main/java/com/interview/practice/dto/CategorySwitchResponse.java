package com.interview.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategorySwitchResponse {
    private String message;
    private String switchedFromTopic;
    private String switchedToTopic;
    private QuestionDto nextQuestion;
}
