package com.graduation.Kotaby.DTO;

import java.util.List;

public record RecitationResult(List<String> correctWords, List<WordResult> words, int lastWord, PageProgress progress) {
}
