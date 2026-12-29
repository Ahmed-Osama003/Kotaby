package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.DTO.ReviewResponse;
import com.graduation.Kotaby.service.ReviewService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reviews/user/{userId}")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping
    public List<ReviewResponse> getSchedule(@PathVariable long userId) {
        return reviewService.getSchedule(userId);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping("/today")
    public List<ReviewResponse> getTodayReviews(@PathVariable long userId) {
        return reviewService.getTodayReviews(userId);
    }
}
