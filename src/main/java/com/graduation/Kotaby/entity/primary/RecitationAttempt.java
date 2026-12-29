package com.graduation.Kotaby.entity.primary;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recitation_attempts", indexes = @Index(name = "idx_attempts_user_date", columnList = "user_id, created_at"))
public class RecitationAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "page", nullable = false)
    private int page;

    @Column(name = "correct_words", nullable = false)
    private int correct;

    @Column(name = "wrong_words", nullable = false)
    private int wrong;

    @Column(name = "missing_words", nullable = false)
    private int missing;

    @Column(name = "extra_words", nullable = false)
    private int extra;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecitationMistake> mistakes = new ArrayList<>();

    protected RecitationAttempt() {
    }

    public RecitationAttempt(Long userId, int page, int correct, int wrong, int missing, int extra, Instant createdAt) {
        this.userId = userId;
        this.page = page;
        this.correct = correct;
        this.wrong = wrong;
        this.missing = missing;
        this.extra = extra;
        this.createdAt = createdAt;
    }

    public void addMistake(RecitationMistake mistake) {
        mistake.setAttempt(this);
        mistakes.add(mistake);
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public int getPage() {
        return page;
    }

    public int getCorrect() {
        return correct;
    }

    public int getWrong() {
        return wrong;
    }

    public int getMissing() {
        return missing;
    }

    public int getExtra() {
        return extra;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<RecitationMistake> getMistakes() {
        return mistakes;
    }
}
