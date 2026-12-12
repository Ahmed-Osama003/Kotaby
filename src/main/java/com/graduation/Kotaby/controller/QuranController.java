package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.DTO.AyaResponse;
import com.graduation.Kotaby.service.MemorizationService;
import com.graduation.Kotaby.service.WordsService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/quran")
public class QuranController {
    private final WordsService wordsService;
    private final MemorizationService memorizationService;

    public QuranController(WordsService wordsService, MemorizationService memorizationService) {
        this.wordsService = wordsService;
        this.memorizationService = memorizationService;
    }
    @GetMapping("/page/{pageNumber}")
    public List<AyaResponse> getAyatByPage(@PathVariable @Min(value = 1, message = "Page number must be between 1 and 604") @Max(value = 604, message = "Page number must be between 1 and 604") int pageNumber) {
        return  wordsService.getAyatByPage(pageNumber);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userID)")
    @GetMapping("/progress/{userID}")
    public int getUserProgress(@PathVariable int userID) {
        return memorizationService.getUserProgress(userID);
    }
}
