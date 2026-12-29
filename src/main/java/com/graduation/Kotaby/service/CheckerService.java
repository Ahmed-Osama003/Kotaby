package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.RecitationResult;

import java.util.List;

public interface CheckerService {
    RecitationResult check(List<String> userWords, List<String> pageWords, int userID, int page);
}
