package com.interview.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnswerRevealResponse {
    private Long questionId;
    private String topic;
    private String answerGuide;
    private String bestAnswer;
}
