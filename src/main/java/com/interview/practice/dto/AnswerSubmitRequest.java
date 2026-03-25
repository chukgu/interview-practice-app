package com.interview.practice.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AnswerSubmitRequest {
    private String content;
    private Boolean keepDifficulty;
}
