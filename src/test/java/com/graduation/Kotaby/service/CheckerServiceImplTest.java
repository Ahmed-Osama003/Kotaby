package com.graduation.Kotaby.service;

import com.graduation.Kotaby.DTO.PageProgress;
import com.graduation.Kotaby.DTO.RecitationResult;
import com.graduation.Kotaby.DTO.WordResult;
import com.graduation.Kotaby.DTO.WordStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static com.graduation.Kotaby.DTO.WordStatus.CORRECT;
import static com.graduation.Kotaby.DTO.WordStatus.EXTRA;
import static com.graduation.Kotaby.DTO.WordStatus.MISSING;
import static com.graduation.Kotaby.DTO.WordStatus.WRONG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckerServiceImplTest {

    private static final List<String> PAGE = List.of("الْحَمْدُ", "لِلَّهِ", "رَبِّ", "الْعَالَمِينَ", "الرَّحْمَٰنِ", "الرَّحِيمِ");

    @Mock
    private MemorizationService memorizationService;

    @InjectMocks
    private CheckerServiceImpl checkerService;

    @Test
    void acceptsCorrectRecitationWithoutTashkeel() {
        RecitationResult result = check("الحمد لله رب العالمين الرحمن الرحيم", PAGE);

        assertStatuses(result, CORRECT, CORRECT, CORRECT, CORRECT, CORRECT, CORRECT);
        assertSaved(result, 6);
    }

    @Test
    void doesNotCountTheRestOfThePageAsMissing() {
        RecitationResult result = check("الحمد لله", PAGE);

        assertStatuses(result, CORRECT, CORRECT);
        assertSaved(result, 2);
    }

    @Test
    void findsMissingWordAndKeepsChecking() {
        RecitationResult result = check("الحمد رب العالمين", PAGE);

        assertStatuses(result, CORRECT, MISSING, CORRECT, CORRECT);
        assertEquals(new WordResult(MISSING, "لِلَّهِ", null, 1), result.words().get(1));
        assertEquals(List.of("الحمد"), result.correctWords());
        assertSaved(result, 1);
    }

    @Test
    void findsWrongWordAndKeepsChecking() {
        RecitationResult result = check("الحمد لله ملك العالمين الرحمن", PAGE);

        assertStatuses(result, CORRECT, CORRECT, WRONG, CORRECT, CORRECT);
        assertEquals(new WordResult(WRONG, "رَبِّ", "ملك", 2), result.words().get(2));
        assertSaved(result, 2);
    }

    @Test
    void extraWordDoesNotStopProgress() {
        RecitationResult result = check("الحمد لله لله رب العالمين", PAGE);

        assertStatuses(result, CORRECT, CORRECT, EXTRA, CORRECT, CORRECT);
        assertEquals(List.of("الحمد", "لله", "رب", "العالمين"), result.correctWords());
        assertSaved(result, 4);
    }

    @Test
    void findsSkippedAyah() {
        RecitationResult result = check("الرحمن الرحيم", PAGE);

        assertStatuses(result, MISSING, MISSING, MISSING, MISSING, CORRECT, CORRECT);
        assertSaved(result, 0);
    }

    @Test
    void acceptsSmallTranscriptionMistake() {
        RecitationResult result = check("الحمد لله رب العلمين", PAGE);

        assertStatuses(result, CORRECT, CORRECT, CORRECT, CORRECT);
    }

    @Test
    void rejectsDifferentWordWithSimilarLetters() {
        RecitationResult result = check("الحمد لله رب العالمين الرحمن الكريم", PAGE);

        assertStatuses(result, CORRECT, CORRECT, CORRECT, CORRECT, CORRECT, WRONG);
        assertSaved(result, 5);
    }

    @Test
    void continuesFromLastSavedWord() {
        when(memorizationService.getLastWord(1, 1)).thenReturn(4);

        RecitationResult result = check("الرحمن الرحيم", PAGE);

        assertStatuses(result, CORRECT, CORRECT);
        assertEquals(4, result.words().get(0).position());
        assertSaved(result, 6);
    }

    @Test
    void finishingThePageMarksItAsMemorized() {
        when(memorizationService.getLastWord(1, 1)).thenReturn(4);

        assertEquals(PageProgress.MEMORIZED, check("الرحمن الرحيم", PAGE).progress());
    }

    @Test
    void unfinishedPageStaysInProgress() {
        assertEquals(PageProgress.IN_PROGRESS, check("الحمد لله", PAGE).progress());
    }

    @Test
    void memorizedPageIsReviewedFromTheStart() {
        when(memorizationService.getLastWord(1, 1)).thenReturn(6);

        RecitationResult result = check("الحمد لله ملك العالمين الرحمن الرحيم", PAGE);

        assertStatuses(result, CORRECT, CORRECT, WRONG, CORRECT, CORRECT, CORRECT);
        assertEquals(PageProgress.REVIEWED, result.progress());
        assertSaved(result, 6);
    }

    @Test
    void partOfThePageIsNotACompleteReview() {
        when(memorizationService.getLastWord(1, 1)).thenReturn(50);

        RecitationResult result = check("الحمد لله", PAGE);

        assertStatuses(result, CORRECT, CORRECT);
        assertEquals(PageProgress.IN_PROGRESS, result.progress());
        assertSaved(result, 6);
    }

    @Test
    void ignoresSpacesAndPauseMarksInPageWords() {
        RecitationResult result = check("لا ريب فيه", List.of("لَا", "رَيْبَ ۛ", "فِيهِ ۛ"));

        assertStatuses(result, CORRECT, CORRECT, CORRECT);
        assertSaved(result, 3);
    }

    @Test
    void matchesTwoWordsStoredTogether() {
        RecitationResult result = check("يا ايها الناس", List.of("يَا أَيُّهَا", "النَّاسُ"));

        assertStatuses(result, CORRECT, CORRECT, CORRECT);
        assertSaved(result, 2);
    }

    @Test
    void doesNotSkipHalfOfTwoWordsStoredTogether() {
        RecitationResult result = check("يا", List.of("يَا أَيُّهَا", "النَّاسُ"));

        assertStatuses(result, CORRECT);
        assertSaved(result, 0);
    }

    @Test
    void emptyRecitationKeepsProgress() {
        when(memorizationService.getLastWord(1, 1)).thenReturn(3);

        RecitationResult result = check("", PAGE);

        assertTrue(result.words().isEmpty());
        assertSaved(result, 3);
    }

    private RecitationResult check(String text, List<String> pageWords) {
        return checkerService.check(Arrays.asList(text.split(" ")), pageWords, 1, 1);
    }

    private void assertStatuses(RecitationResult result, WordStatus... statuses) {
        assertEquals(List.of(statuses), result.words().stream().map(WordResult::status).toList());
    }

    private void assertSaved(RecitationResult result, int lastWord) {
        assertEquals(lastWord, result.lastWord());
        verify(memorizationService).save(1, 1, lastWord);
    }
}
