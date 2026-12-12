package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.service.CheckerService;
import com.graduation.Kotaby.service.MemorizationService;
import com.graduation.Kotaby.service.ModelService;
import com.graduation.Kotaby.service.WordsService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/memo")
public class ModelController {
    private final ModelService modelService;
    private final WordsService wordsService;
    private final CheckerService checkerService;
    private final MemorizationService memorizationService;

    public ModelController(ModelService modelService, WordsService wordsService, CheckerService checkerService, MemorizationService memorizationService) {
        this.modelService = modelService;
        this.wordsService = wordsService;
        this.checkerService = checkerService;
        this.memorizationService = memorizationService;
    }

    @GetMapping("/test-cors")
    public ResponseEntity<Map<String, String>> testCorsEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "CORS is working!");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userID)")
    @PostMapping(path = "/transcribe",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> transcribeAudio(
            @RequestParam("file") MultipartFile audioFile,
            @RequestParam("id") int userID,
            @RequestParam("page") @Min(value = 1, message = "Page number must be between 1 and 604") @Max(value = 604, message = "Page number must be between 1 and 604") int page) throws IOException {
        String text = modelService.audioToText(audioFile);
        List<String> userWords = Arrays.asList(text.split(" "));
        List<String> pageWords = wordsService.getWordsByPage(page);
        
        List<String> result = checkerService.check(userWords, pageWords, userID, page);
        
        Map<String, Object> response = new HashMap<>();
        response.put("transcription", text);
        response.put("result", result);
        
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("@accessService.isCurrentUser(#userID)")
    @PostMapping(path = "/save")
    public ResponseEntity<?> saveWork(@RequestParam("id") int userID,
                                      @RequestParam("page") @Min(value = 1, message = "Page number must be between 1 and 604") @Max(value = 604, message = "Page number must be between 1 and 604") int page,
                                      @RequestParam("last") @Min(value = 0, message = "Word position cannot be negative") int lastWord) {
        memorizationService.save(userID, page, lastWord);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Work saved successfully");
        return ResponseEntity.ok(response);
    }
}

