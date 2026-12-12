package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.DTO.StreakRequest;
import com.graduation.Kotaby.entity.primary.Streak;
import com.graduation.Kotaby.exception.NotFoundException;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/streak")
public class StreakController {
    private final StreakService streakService;
    private final UserService userService;

    public StreakController(StreakService streakService, UserService userService) {
        this.streakService = streakService;
        this.userService = userService;
    }

    @PreAuthorize("@accessService.isCurrentUser(#userID)")
    @PostMapping("/update/{userID}")
    public Streak updateStreak(@PathVariable int userID, @Valid @RequestBody(required = false) StreakRequest streakRequest) {
        Date date = streakRequest != null && streakRequest.getDate() != null ? streakRequest.getDate() : new Date();
        streakService.update(userID, date);
        if (streakRequest != null && streakRequest.getLastSurah() != null && streakRequest.getLastAyah() != null) {
            userService.updateLastRead(userID, streakRequest.getLastSurah(), streakRequest.getLastAyah());
        }
        return streakService.getStreak(userID)
                .orElseThrow(() -> new NotFoundException("Streak not found"));
    }

    @PreAuthorize("@accessService.isCurrentUser(#userID)")
    @GetMapping("/{userID}")
    public Streak getStreak(@PathVariable int userID) {
        return streakService.getStreak(userID)
                .orElseThrow(() -> new NotFoundException("Streak not found"));
    }
}
