package com.interview.practice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String content;

    private String topic;

    private String expectedKeywords;

    private int difficultyLevel;

    // Optional logic: if this question is a follow-up, it can be linked to a parent question
    private Long parentQuestionId;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String bestAnswer;
}
