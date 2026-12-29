package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.ReviewResponse;

import java.util.List;

public interface ReviewService {

    void startReviewing(long userId, int page);

    void recordReview(long userId, int page, double accuracy);

    List<ReviewResponse> getTodayReviews(long userId);

    List<ReviewResponse> getSchedule(long userId);
}
