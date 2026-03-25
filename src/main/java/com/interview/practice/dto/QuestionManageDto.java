package com.interview.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuestionManageDto {
    private Long questionId;
    private String content;
    private String topic;
    private int difficultyLevel;
    private Long parentQuestionId;
    private String bestAnswer;
}
