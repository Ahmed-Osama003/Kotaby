package com.graduation.Kotaby.entity.primary;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "page_reviews",
        uniqueConstraints = @UniqueConstraint(name = "uk_reviews_user_page", columnNames = {"user_id", "page"}),
        indexes = @Index(name = "idx_reviews_user_due", columnList = "user_id, due_date"))
public class PageReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "page", nullable = false)
    private int page;

    @Column(name = "repetitions", nullable = false)
    private int repetitions;

    @Column(name = "interval_days", nullable = false)
    private int intervalDays;

    @Column(name = "ease_factor", nullable = false)
    private double easeFactor;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "last_accuracy")
    private Double lastAccuracy;

    protected PageReview() {
    }

    public PageReview(Long userId, int page, int repetitions, int intervalDays, double easeFactor, LocalDate dueDate) {
        this.userId = userId;
        this.page = page;
        this.repetitions = repetitions;
        this.intervalDays = intervalDays;
        this.easeFactor = easeFactor;
        this.dueDate = dueDate;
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

    public int getRepetitions() {
        return repetitions;
    }

    public void setRepetitions(int repetitions) {
        this.repetitions = repetitions;
    }

    public int getIntervalDays() {
        return intervalDays;
    }

    public void setIntervalDays(int intervalDays) {
        this.intervalDays = intervalDays;
    }

    public double getEaseFactor() {
        return easeFactor;
    }

    public void setEaseFactor(double easeFactor) {
        this.easeFactor = easeFactor;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Double getLastAccuracy() {
        return lastAccuracy;
    }

    public void setLastAccuracy(Double lastAccuracy) {
        this.lastAccuracy = lastAccuracy;
    }
}
