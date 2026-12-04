package com.masterforge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "answer_options", uniqueConstraints = @UniqueConstraint(
        name = "uk_answer_options_question_position", columnNames = {"question_id", "position"}))
public class AnswerOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "position", nullable = false)
    private int position;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    protected AnswerOption() { }

    public AnswerOption(String content, int position, boolean correct) {
        updateDetails(content, position, correct);
    }

    void assignTo(Question question) { this.question = question; }

    public void updateDetails(String content, int position, boolean correct) {
        this.content = content;
        this.position = position;
        this.correct = correct;
    }

    public Long getId() { return id; }
    public Question getQuestion() { return question; }
    public String getContent() { return content; }
    public int getPosition() { return position; }
    public boolean isCorrect() { return correct; }
}
