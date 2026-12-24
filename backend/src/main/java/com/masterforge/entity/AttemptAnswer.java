package com.masterforge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "attempt_answers", uniqueConstraints = @UniqueConstraint(
        name = "uk_attempt_answers_attempt_question", columnNames = {"attempt_id", "question_id"}))
public class AttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToMany
    @JoinTable(name = "attempt_answer_options",
            joinColumns = @JoinColumn(name = "attempt_answer_id"),
            inverseJoinColumns = @JoinColumn(name = "answer_option_id"))
    private Set<AnswerOption> selectedOptions = new LinkedHashSet<>();

    protected AttemptAnswer() { }

    public AttemptAnswer(QuizAttempt attempt, Question question, Set<AnswerOption> selectedOptions) {
        this.attempt = attempt;
        this.question = question;
        this.selectedOptions = new LinkedHashSet<>(selectedOptions);
    }

    public Long getId() { return id; }
    public QuizAttempt getAttempt() { return attempt; }
    public Question getQuestion() { return question; }
    public Set<AnswerOption> getSelectedOptions() { return Set.copyOf(selectedOptions); }
}
