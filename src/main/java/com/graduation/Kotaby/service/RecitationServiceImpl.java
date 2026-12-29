package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.AttemptResponse;
import com.graduation.Kotaby.DTO.FrequentMistake;
import com.graduation.Kotaby.DTO.PageProgress;
import com.graduation.Kotaby.DTO.RecitationResult;
import com.graduation.Kotaby.DTO.RecitationStats;
import com.graduation.Kotaby.DTO.RecitationTotals;
import com.graduation.Kotaby.DTO.WordResult;
import com.graduation.Kotaby.DTO.WordStatus;
import com.graduation.Kotaby.entity.primary.RecitationAttempt;
import com.graduation.Kotaby.entity.primary.RecitationMistake;
import com.graduation.Kotaby.repository.RecitationDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
@Transactional("primaryTransactionManager")
public class RecitationServiceImpl implements RecitationService {

    private static final int RECENT_ATTEMPTS = 10;

    private final RecitationDAO recitationDAO;
    private final ReviewService reviewService;
    private final Clock clock;

    public RecitationServiceImpl(RecitationDAO recitationDAO, ReviewService reviewService, Clock clock) {
        this.recitationDAO = recitationDAO;
        this.reviewService = reviewService;
        this.clock = clock;
    }

    @Override
    public void save(long userId, int page, RecitationResult result) {
        if (result.words().isEmpty()) {
            return;
        }
        RecitationAttempt attempt = new RecitationAttempt(userId, page,
                count(result, WordStatus.CORRECT), count(result, WordStatus.WRONG),
                count(result, WordStatus.MISSING), count(result, WordStatus.EXTRA), clock.instant());
        for (WordResult word : result.words()) {
            if (word.status() == WordStatus.WRONG || word.status() == WordStatus.MISSING) {
                attempt.addMistake(new RecitationMistake(word.status(), word.position(), word.expected(), word.spoken()));
            }
        }
        recitationDAO.save(attempt);

        if (result.progress() == PageProgress.MEMORIZED) {
            reviewService.startReviewing(userId, page);
        } else if (result.progress() == PageProgress.REVIEWED) {
            reviewService.recordReview(userId, page, AttemptResponse.from(attempt).accuracy());
        }
    }

    @Override
    public List<AttemptResponse> getHistory(long userId, int offset, int limit) {
        return recitationDAO.findAttempts(userId, offset, limit).stream()
                .map(AttemptResponse::from)
                .toList();
    }

    @Override
    public RecitationStats getStats(long userId) {
        RecitationTotals totals = recitationDAO.getTotals(userId);
        List<AttemptResponse> recent = getHistory(userId, 0, RECENT_ATTEMPTS);
        long recentCorrect = recent.stream().mapToLong(AttemptResponse::correct).sum();
        long recentTotal = recent.stream()
                .mapToLong(attempt -> attempt.correct() + attempt.wrong() + attempt.missing() + attempt.extra())
                .sum();
        return new RecitationStats(totals.attempts(),
                RecitationStats.percentage(totals.correctWords(), totals.totalWords()),
                RecitationStats.percentage(recentCorrect, recentTotal));
    }

    @Override
    public List<FrequentMistake> getFrequentMistakes(long userId, int limit) {
        return recitationDAO.findFrequentMistakes(userId, limit);
    }

    private int count(RecitationResult result, WordStatus status) {
        return (int) result.words().stream().filter(word -> word.status() == status).count();
    }
}
