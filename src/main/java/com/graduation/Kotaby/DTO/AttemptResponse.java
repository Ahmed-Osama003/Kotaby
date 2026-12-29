package com.graduation.Kotaby.DTO;

import com.graduation.Kotaby.entity.primary.RecitationAttempt;

import java.time.Instant;

public record AttemptResponse(Long id, int page, int correct, int wrong, int missing, int extra, double accuracy,
                              Instant createdAt) {

    public static AttemptResponse from(RecitationAttempt attempt) {
        long total = (long) attempt.getCorrect() + attempt.getWrong() + attempt.getMissing() + attempt.getExtra();
        return new AttemptResponse(attempt.getId(), attempt.getPage(), attempt.getCorrect(), attempt.getWrong(),
                attempt.getMissing(), attempt.getExtra(), RecitationStats.percentage(attempt.getCorrect(), total),
                attempt.getCreatedAt());
    }
}
