package com.graduation.Kotaby.repository;

import com.graduation.Kotaby.DTO.FrequentMistake;
import com.graduation.Kotaby.DTO.RecitationTotals;
import com.graduation.Kotaby.entity.primary.RecitationAttempt;

import java.util.List;

public interface RecitationDAO {

    void save(RecitationAttempt attempt);

    List<RecitationAttempt> findAttempts(long userId, int offset, int limit);

    RecitationTotals getTotals(long userId);

    List<FrequentMistake> findFrequentMistakes(long userId, int limit);
}
