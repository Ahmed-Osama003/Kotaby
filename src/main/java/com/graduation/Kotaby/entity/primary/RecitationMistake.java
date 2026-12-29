package com.graduation.Kotaby.entity.primary;

import com.graduation.Kotaby.DTO.WordStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "recitation_mistakes")
public class RecitationMistake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private RecitationAttempt attempt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private WordStatus status;

    @Column(name = "word_position", nullable = false)
    private int position;

    @Column(name = "expected", nullable = false)
    private String expected;

    @Column(name = "spoken")
    private String spoken;

    protected RecitationMistake() {
    }

    public RecitationMistake(WordStatus status, int position, String expected, String spoken) {
        this.status = status;
        this.position = position;
        this.expected = expected;
        this.spoken = spoken;
    }

    void setAttempt(RecitationAttempt attempt) {
        this.attempt = attempt;
    }

    public Long getId() {
        return id;
    }

    public RecitationAttempt getAttempt() {
        return attempt;
    }

    public WordStatus getStatus() {
        return status;
    }

    public int getPosition() {
        return position;
    }

    public String getExpected() {
        return expected;
    }

    public String getSpoken() {
        return spoken;
    }
}
