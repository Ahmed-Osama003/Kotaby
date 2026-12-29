package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.PageProgress;
import com.graduation.Kotaby.DTO.RecitationResult;
import com.graduation.Kotaby.DTO.WordResult;
import com.graduation.Kotaby.DTO.WordStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CheckerServiceImpl implements CheckerService {
    private static final double SIMILARITY_THRESHOLD = 0.8;
    private static final int MATCH_SCORE = 2;
    private static final int MISTAKE_SCORE = -1;

    private final MemorizationService memorizationService;

    public CheckerServiceImpl(MemorizationService memorizationService) {
        this.memorizationService = memorizationService;
    }

    @Override
    public RecitationResult check(List<String> userWords, List<String> pageWords, int userID, int page) {
        int savedWord = memorizationService.getLastWord(userID, page);
        boolean review = savedWord >= pageWords.size();
        int start = review ? 0 : savedWord;
        List<Word> spoken = splitWords(userWords, 0);
        List<Word> expected = splitWords(pageWords, start);

        List<WordResult> words = align(spoken, expected);
        int lastWord = review ? pageWords.size() : findLastWord(words, expected, pageWords.size());
        List<String> correctWords = words.stream()
                .takeWhile(word -> word.status() == WordStatus.CORRECT || word.status() == WordStatus.EXTRA)
                .filter(word -> word.status() == WordStatus.CORRECT)
                .map(WordResult::spoken)
                .toList();

        memorizationService.save(userID, page, lastWord);
        return new RecitationResult(correctWords, words, lastWord, findProgress(words, expected, review, lastWord == pageWords.size()));
    }

    private PageProgress findProgress(List<WordResult> words, List<Word> expected, boolean review, boolean completed) {
        if (!review) {
            return completed ? PageProgress.MEMORIZED : PageProgress.IN_PROGRESS;
        }
        long checkedWords = words.stream().filter(word -> word.status() != WordStatus.EXTRA).count();
        return checkedWords == expected.size() ? PageProgress.REVIEWED : PageProgress.IN_PROGRESS;
    }

    private List<WordResult> align(List<Word> spoken, List<Word> expected) {
        int n = spoken.size();
        int m = expected.size();
        boolean[][] matches = new boolean[n][m];
        int[][] scores = new int[n + 1][m + 1];

        for (int i = n - 1; i >= 0; i--) {
            scores[i][m] = scores[i + 1][m] + MISTAKE_SCORE;
            for (int j = m - 1; j >= 0; j--) {
                matches[i][j] = isSameWord(spoken.get(i), expected.get(j));
                int pair = scores[i + 1][j + 1] + (matches[i][j] ? MATCH_SCORE : MISTAKE_SCORE);
                int extra = scores[i + 1][j] + MISTAKE_SCORE;
                int missing = scores[i][j + 1] + MISTAKE_SCORE;
                scores[i][j] = Math.max(pair, Math.max(extra, missing));
            }
        }

        List<WordResult> words = new ArrayList<>();
        int i = 0;
        int j = 0;
        while (i < n) {
            if (j < m && scores[i][j] == scores[i + 1][j + 1] + (matches[i][j] ? MATCH_SCORE : MISTAKE_SCORE)) {
                WordStatus status = matches[i][j] ? WordStatus.CORRECT : WordStatus.WRONG;
                words.add(new WordResult(status, expected.get(j).text(), spoken.get(i).text(), expected.get(j).position()));
                i++;
                j++;
            } else if (scores[i][j] == scores[i + 1][j] + MISTAKE_SCORE) {
                words.add(new WordResult(WordStatus.EXTRA, null, spoken.get(i).text(), null));
                i++;
            } else {
                words.add(new WordResult(WordStatus.MISSING, expected.get(j).text(), null, expected.get(j).position()));
                j++;
            }
        }
        return words;
    }

    private int findLastWord(List<WordResult> words, List<Word> expected, int pageSize) {
        int correct = 0;
        for (WordResult word : words) {
            if (word.status() == WordStatus.WRONG || word.status() == WordStatus.MISSING) {
                break;
            }
            if (word.status() == WordStatus.CORRECT) {
                correct++;
            }
        }
        return correct < expected.size() ? expected.get(correct).position() : pageSize;
    }

    private List<Word> splitWords(List<String> texts, int start) {
        List<Word> words = new ArrayList<>();
        for (int position = start; position < texts.size(); position++) {
            for (String text : texts.get(position).trim().split("\\s+")) {
                String normalized = normalize(text);
                if (!normalized.isEmpty()) {
                    words.add(new Word(text, normalized, position));
                }
            }
        }
        return words;
    }

    private String normalize(String text) {
        return text.replaceAll("[ٱأإآ]", "ا")
                .replaceAll("[^\u0621-\u063A\u0641-\u064A]", "");
    }

    private boolean isSameWord(Word spoken, Word expected) {
        String first = spoken.normalized();
        String second = expected.normalized();
        if (first.equals(second)) {
            return true;
        }
        if (first.startsWith("ال") && second.startsWith("ال")) {
            first = first.substring(2);
            second = second.substring(2);
        }
        return calculateSimilarity(first, second) >= SIMILARITY_THRESHOLD;
    }

    private double calculateSimilarity(String str1, String str2) {
        int lcsLength = getLCSLength(str1, str2);
        int maxLength = Math.max(str1.length(), str2.length());
        return maxLength > 0 ? (double) lcsLength / maxLength : 1.0;
    }

    private int getLCSLength(String str1, String str2) {
        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            for (int j = 0; j <= n; j++) {
                if (i == 0 || j == 0) {
                    dp[i][j] = 0;
                } else if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[m][n];
    }

    private record Word(String text, String normalized, int position) {
    }
}
