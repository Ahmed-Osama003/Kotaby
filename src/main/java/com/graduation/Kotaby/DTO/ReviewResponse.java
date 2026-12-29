package com.graduation.Kotaby.DTO;

import com.graduation.Kotaby.entity.primary.PageReview;

import java.time.LocalDate;

public record ReviewResponse(int page, LocalDate dueDate, int intervalDays, Double lastAccuracy) {

    public static ReviewResponse from(PageReview review) {
        return new ReviewResponse(review.getPage(), review.getDueDate(), review.getIntervalDays(), review.getLastAccuracy());
    }
}
