package com.interview.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnswerSubmitResponse {
    private String feedback;
    private boolean passed;
    private QuestionDto nextQuestion;
    private boolean isFinished;
}
