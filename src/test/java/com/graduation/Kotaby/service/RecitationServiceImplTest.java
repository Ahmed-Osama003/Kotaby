package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.AttemptResponse;
import com.graduation.Kotaby.DTO.PageProgress;
import com.graduation.Kotaby.DTO.RecitationResult;
import com.graduation.Kotaby.DTO.RecitationStats;
import com.graduation.Kotaby.DTO.RecitationTotals;
import com.graduation.Kotaby.DTO.WordResult;
import com.graduation.Kotaby.DTO.WordStatus;
import com.graduation.Kotaby.entity.primary.RecitationAttempt;
import com.graduation.Kotaby.entity.primary.RecitationMistake;
import com.graduation.Kotaby.repository.RecitationDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecitationServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    @Mock
    private RecitationDAO recitationDAO;
    @Mock
    private ReviewService reviewService;

    private RecitationServiceImpl recitationService;

    @BeforeEach
    void setUp() {
        recitationService = new RecitationServiceImpl(recitationDAO, reviewService, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void savesCountsAndMistakes() {
        RecitationResult result = new RecitationResult(List.of("الحمد"), List.of(
                new WordResult(WordStatus.CORRECT, "الْحَمْدُ", "الحمد", 0),
                new WordResult(WordStatus.MISSING, "لِلَّهِ", null, 1),
                new WordResult(WordStatus.WRONG, "رَبِّ", "ملك", 2),
                new WordResult(WordStatus.EXTRA, null, "ملك", null)), 1, PageProgress.IN_PROGRESS);

        recitationService.save(1, 5, result);

        ArgumentCaptor<RecitationAttempt> captor = ArgumentCaptor.forClass(RecitationAttempt.class);
        verify(recitationDAO).save(captor.capture());
        RecitationAttempt attempt = captor.getValue();
        assertEquals(1L, attempt.getUserId());
        assertEquals(5, attempt.getPage());
        assertEquals(1, attempt.getCorrect());
        assertEquals(1, attempt.getWrong());
        assertEquals(1, attempt.getMissing());
        assertEquals(1, attempt.getExtra());
        assertEquals(NOW, attempt.getCreatedAt());
        assertEquals(List.of("لِلَّهِ", "رَبِّ"), attempt.getMistakes().stream().map(RecitationMistake::getExpected).toList());
        assertSame(attempt, attempt.getMistakes().get(0).getAttempt());
        verifyNoInteractions(reviewService);
    }

    @Test
    void memorizedPageEntersTheReviewSchedule() {
        recitationService.save(1, 5, resultWith(PageProgress.MEMORIZED));

        verify(reviewService).startReviewing(1, 5);
    }

    @Test
    void reviewedPageUpdatesItsSchedule() {
        recitationService.save(1, 5, resultWith(PageProgress.REVIEWED));

        verify(reviewService).recordReview(1, 5, 50.0);
    }

    @Test
    void doesNotSaveEmptyRecitation() {
        recitationService.save(1, 5, new RecitationResult(List.of(), List.of(), 0, PageProgress.IN_PROGRESS));

        verifyNoInteractions(recitationDAO, reviewService);
    }

    @Test
    void historyShowsAccuracyOfEachAttempt() {
        when(recitationDAO.findAttempts(1, 0, 20)).thenReturn(List.of(new RecitationAttempt(1L, 5, 2, 1, 0, 0, NOW)));

        AttemptResponse attempt = recitationService.getHistory(1, 0, 20).get(0);

        assertEquals(66.7, attempt.accuracy());
        assertEquals(NOW, attempt.createdAt());
    }

    @Test
    void statsCompareRecentAttemptsWithAllAttempts() {
        when(recitationDAO.getTotals(1)).thenReturn(new RecitationTotals(12, 60, 100));
        when(recitationDAO.findAttempts(1, 0, 10)).thenReturn(List.of(
                new RecitationAttempt(1L, 5, 9, 1, 0, 0, NOW),
                new RecitationAttempt(1L, 5, 27, 1, 1, 1, NOW)));

        assertEquals(new RecitationStats(12, 60.0, 90.0), recitationService.getStats(1));
    }

    @Test
    void statsAreZeroForNewUser() {
        when(recitationDAO.getTotals(1)).thenReturn(new RecitationTotals(0, 0, 0));
        when(recitationDAO.findAttempts(1, 0, 10)).thenReturn(List.of());

        assertEquals(new RecitationStats(0, 0, 0), recitationService.getStats(1));
    }

    private RecitationResult resultWith(PageProgress progress) {
        return new RecitationResult(List.of("الحمد"), List.of(
                new WordResult(WordStatus.CORRECT, "الْحَمْدُ", "الحمد", 0),
                new WordResult(WordStatus.MISSING, "لِلَّهِ", null, 1)), 2, progress);
    }
}
