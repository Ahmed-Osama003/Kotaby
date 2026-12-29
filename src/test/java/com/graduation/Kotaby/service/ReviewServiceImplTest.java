package com.graduation.Kotaby.service;

import com.graduation.Kotaby.entity.primary.PageReview;
import com.graduation.Kotaby.repository.PageReviewDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReviewServiceImplTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    private final FakePageReviewDAO dao = new FakePageReviewDAO();
    private ReviewServiceImpl reviewService;

    @BeforeEach
    void setUp() {
        setToday(START);
    }

    @Test
    void memorizedPageIsReviewedTomorrow() {
        reviewService.startReviewing(1, 5);

        assertEquals(START.plusDays(1), review().getDueDate());
        assertTrue(reviewService.getTodayReviews(1).isEmpty());

        setToday(START.plusDays(1));
        assertEquals(5, reviewService.getTodayReviews(1).get(0).page());
    }

    @Test
    void goodReviewsMakeTheIntervalLonger() {
        reviewService.startReviewing(1, 5);

        List<Integer> intervals = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            setToday(review().getDueDate());
            reviewService.recordReview(1, 5, 100);
            intervals.add(review().getIntervalDays());
        }

        assertEquals(List.of(6, 16, 43, 90, 90), intervals);
    }

    @Test
    void weakReviewStartsAgainTomorrow() {
        reviewService.startReviewing(1, 5);
        setToday(START.plusDays(1));
        reviewService.recordReview(1, 5, 100);

        setToday(review().getDueDate());
        reviewService.recordReview(1, 5, 60);

        assertEquals(1, review().getIntervalDays());
        assertEquals(0, review().getRepetitions());
        assertEquals(START.plusDays(8), review().getDueDate());
    }

    @Test
    void goodReviewBeforeDueDateKeepsTheSchedule() {
        reviewService.startReviewing(1, 5);

        reviewService.recordReview(1, 5, 100);
        reviewService.recordReview(1, 5, 100);

        assertEquals(START.plusDays(1), review().getDueDate());
        assertEquals(100, review().getLastAccuracy());
    }

    @Test
    void weakReviewBeforeDueDateBringsThePageBackTomorrow() {
        dao.save(new PageReview(1L, 5, 3, 16, 2.5, START.plusDays(16)));

        reviewService.recordReview(1, 5, 50);

        assertEquals(START.plusDays(1), review().getDueDate());
    }

    @ParameterizedTest
    @CsvSource({"100, 2.6", "95, 2.5", "85, 2.36", "70, 2.5"})
    void accuracyChangesTheEaseFactor(double accuracy, double ease) {
        dao.save(new PageReview(1L, 5, 2, 6, 2.5, START));

        reviewService.recordReview(1, 5, accuracy);

        assertEquals(ease, review().getEaseFactor(), 0.001);
    }

    @Test
    void easeFactorHasMinimum() {
        dao.save(new PageReview(1L, 5, 2, 6, 1.3, START));

        reviewService.recordReview(1, 5, 80);

        assertEquals(1.3, review().getEaseFactor());
    }

    @Test
    void reviewWithoutScheduleCreatesOne() {
        reviewService.recordReview(1, 5, 100);

        assertEquals(START.plusDays(1), review().getDueDate());
    }

    private PageReview review() {
        return dao.find(1, 5).orElseThrow();
    }

    private void setToday(LocalDate date) {
        Instant now = date.atStartOfDay().toInstant(ZoneOffset.UTC);
        reviewService = new ReviewServiceImpl(dao, Clock.fixed(now, ZoneOffset.UTC));
    }

    private static class FakePageReviewDAO implements PageReviewDAO {

        private final List<PageReview> reviews = new ArrayList<>();

        @Override
        public Optional<PageReview> find(long userId, int page) {
            return reviews.stream().filter(r -> r.getUserId() == userId && r.getPage() == page).findFirst();
        }

        @Override
        public List<PageReview> findAll(long userId) {
            return reviews.stream().filter(r -> r.getUserId() == userId).toList();
        }

        @Override
        public List<PageReview> findDue(long userId, LocalDate date) {
            return findAll(userId).stream().filter(r -> !r.getDueDate().isAfter(date)).toList();
        }

        @Override
        public void save(PageReview review) {
            if (!reviews.contains(review)) {
                reviews.add(review);
            }
        }
    }
}
