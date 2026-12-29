package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.DTO.AttemptResponse;
import com.graduation.Kotaby.DTO.FrequentMistake;
import com.graduation.Kotaby.DTO.RecitationStats;
import com.graduation.Kotaby.service.RecitationService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/recitations/user/{userId}")
public class RecitationController {

    private final RecitationService recitationService;

    public RecitationController(RecitationService recitationService) {
        this.recitationService = recitationService;
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping
    public List<AttemptResponse> getHistory(
            @PathVariable long userId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Offset cannot be negative") int offset,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Limit must be between 1 and 100") @Max(value = 100, message = "Limit must be between 1 and 100") int limit) {
        return recitationService.getHistory(userId, offset, limit);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping("/stats")
    public RecitationStats getStats(@PathVariable long userId) {
        return recitationService.getStats(userId);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping("/mistakes")
    public List<FrequentMistake> getFrequentMistakes(
            @PathVariable long userId,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Limit must be between 1 and 100") @Max(value = 100, message = "Limit must be between 1 and 100") int limit) {
        return recitationService.getFrequentMistakes(userId, limit);
    }
}
