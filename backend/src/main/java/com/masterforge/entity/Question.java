package com.masterforge.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions", uniqueConstraints = @UniqueConstraint(
        name = "uk_questions_quiz_position", columnNames = {"quiz_id", "position"}))
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "position", nullable = false)
    private int position;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnswerOption> options = new ArrayList<>();

    protected Question() { }

    public Question(String content, int position) {
        this.content = content;
        this.position = position;
    }

    void assignTo(Quiz quiz) { this.quiz = quiz; }

    public void updateDetails(String content, int position) {
        this.content = content;
        this.position = position;
    }

    public void addOption(AnswerOption option) {
        options.add(option);
        option.assignTo(this);
    }

    public void removeOption(AnswerOption option) {
        options.remove(option);
        option.assignTo(null);
    }

    public Long getId() { return id; }
    public Quiz getQuiz() { return quiz; }
    public String getContent() { return content; }
    public int getPosition() { return position; }
    public List<AnswerOption> getOptions() { return List.copyOf(options); }
}
