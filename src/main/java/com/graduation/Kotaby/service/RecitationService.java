package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.AttemptResponse;
import com.graduation.Kotaby.DTO.FrequentMistake;
import com.graduation.Kotaby.DTO.RecitationResult;
import com.graduation.Kotaby.DTO.RecitationStats;

import java.util.List;

public interface RecitationService {

    void save(long userId, int page, RecitationResult result);

    List<AttemptResponse> getHistory(long userId, int offset, int limit);

    RecitationStats getStats(long userId);

    List<FrequentMistake> getFrequentMistakes(long userId, int limit);
}
