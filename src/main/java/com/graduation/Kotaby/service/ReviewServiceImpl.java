package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.ReviewResponse;
import com.graduation.Kotaby.entity.primary.PageReview;
import com.graduation.Kotaby.repository.PageReviewDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional("primaryTransactionManager")
public class ReviewServiceImpl implements ReviewService {

    private static final double INITIAL_EASE = 2.5;
    private static final double MIN_EASE = 1.3;
    private static final int FIRST_INTERVAL = 1;
    private static final int SECOND_INTERVAL = 6;
    private static final int MAX_INTERVAL = 90;
    private static final int PASSING_QUALITY = 3;

    private final PageReviewDAO pageReviewDAO;
    private final Clock clock;

    public ReviewServiceImpl(PageReviewDAO pageReviewDAO, Clock clock) {
        this.pageReviewDAO = pageReviewDAO;
        this.clock = clock;
    }

    @Override
    public void startReviewing(long userId, int page) {
        if (pageReviewDAO.find(userId, page).isEmpty()) {
            pageReviewDAO.save(new PageReview(userId, page, 1, FIRST_INTERVAL, INITIAL_EASE, today().plusDays(FIRST_INTERVAL)));
        }
    }

    @Override
    public void recordReview(long userId, int page, double accuracy) {
        PageReview review = pageReviewDAO.find(userId, page)
                .orElseGet(() -> new PageReview(userId, page, 0, 0, INITIAL_EASE, today()));
        int quality = toQuality(accuracy);
        review.setLastAccuracy(accuracy);

        if (quality < PASSING_QUALITY) {
            review.setRepetitions(0);
            schedule(review, FIRST_INTERVAL);
        } else if (!today().isBefore(review.getDueDate())) {
            review.setRepetitions(review.getRepetitions() + 1);
            schedule(review, nextInterval(review));
            review.setEaseFactor(nextEase(review.getEaseFactor(), quality));
        }
        pageReviewDAO.save(review);
    }

    @Override
    public List<ReviewResponse> getTodayReviews(long userId) {
        return pageReviewDAO.findDue(userId, today()).stream().map(ReviewResponse::from).toList();
    }

    @Override
    public List<ReviewResponse> getSchedule(long userId) {
        return pageReviewDAO.findAll(userId).stream().map(ReviewResponse::from).toList();
    }

    private void schedule(PageReview review, int days) {
        review.setIntervalDays(days);
        review.setDueDate(today().plusDays(days));
    }

    private int nextInterval(PageReview review) {
        return switch (review.getRepetitions()) {
            case 1 -> FIRST_INTERVAL;
            case 2 -> SECOND_INTERVAL;
            default -> (int) Math.min(MAX_INTERVAL, Math.round(review.getIntervalDays() * review.getEaseFactor()));
        };
    }

    private double nextEase(double ease, int quality) {
        int distance = 5 - quality;
        return Math.max(MIN_EASE, ease + 0.1 - distance * (0.08 + distance * 0.02));
    }

    private int toQuality(double accuracy) {
        if (accuracy >= 98) {
            return 5;
        }
        if (accuracy >= 90) {
            return 4;
        }
        return accuracy >= 80 ? 3 : 2;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
