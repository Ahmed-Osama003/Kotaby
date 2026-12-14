package com.graduation.Kotaby.service;

import com.graduation.Kotaby.entity.primary.PasswordResetCode;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.exception.BadRequestException;
import com.graduation.Kotaby.repository.PasswordResetCodeDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PasswordResetServiceTest {

    private static final String EMAIL = "user@example.com";

    private final UserService userService = mock(UserService.class);
    private final EmailService emailService = mock(EmailService.class);
    private final Clock clock = mock(Clock.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final InMemoryResetCodes resetCodes = new InMemoryResetCodes();
    private final PasswordResetService service = new PasswordResetService(
            userService, resetCodes, passwordEncoder, emailService, clock, Duration.ofMinutes(15));
    private final User user = new User("user", "old-password", EMAIL);
    private Instant now = Instant.parse("2026-01-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        user.setId(1L);
        when(userService.getUserByEmail(EMAIL)).thenReturn(user);
        when(clock.instant()).thenAnswer(invocation -> now);
    }

    @Test
    void unknownEmailSendsNothing() {
        service.sendCode("nobody@example.com");

        verify(emailService, never()).sendPasswordResetCode(anyString(), anyString());
        assertTrue(resetCodes.codes.isEmpty());
    }

    @Test
    void codeIsSixDigitsAndStoredHashed() {
        String code = requestCode();

        assertTrue(code.matches("\\d{6}"));
        String storedHash = resetCodes.codes.get(1L).getCodeHash();
        assertNotEquals(code, storedHash);
        assertTrue(passwordEncoder.matches(code, storedHash));
    }

    @Test
    void correctCodeChangesPasswordAndCanOnlyBeUsedOnce() {
        String code = requestCode();

        service.resetPassword(EMAIL, code, "new-password");

        verify(userService).changePassword(user, "new-password");
        assertThrows(BadRequestException.class, () -> service.resetPassword(EMAIL, code, "another-password"));
    }

    @Test
    void wrongCodeIsRejectedAndCounted() {
        String code = requestCode();

        assertThrows(BadRequestException.class, () -> service.resetPassword(EMAIL, otherCode(code), "new-password"));

        assertEquals(1, resetCodes.codes.get(1L).getAttempts());
        verify(userService, never()).changePassword(any(), any());
    }

    @Test
    void codeIsBlockedAfterTooManyWrongAttempts() {
        String code = requestCode();
        for (int i = 0; i < PasswordResetService.MAX_ATTEMPTS; i++) {
            assertThrows(BadRequestException.class, () -> service.resetPassword(EMAIL, otherCode(code), "new-password"));
        }

        assertThrows(BadRequestException.class, () -> service.resetPassword(EMAIL, code, "new-password"));
        verify(userService, never()).changePassword(any(), any());
    }

    @Test
    void expiredCodeIsRejected() {
        String code = requestCode();
        now = now.plus(Duration.ofMinutes(16));

        assertThrows(BadRequestException.class, () -> service.resetPassword(EMAIL, code, "new-password"));
        verify(userService, never()).changePassword(any(), any());
    }

    @Test
    void codeCannotBeRequestedTwiceWithinAMinute() {
        requestCode();
        now = now.plusSeconds(30);

        service.sendCode(EMAIL);

        verify(emailService, times(1)).sendPasswordResetCode(anyString(), anyString());
    }

    @Test
    void newCodeReplacesTheOldOne() {
        String firstCode = requestCode();
        now = now.plus(PasswordResetService.RESEND_DELAY).plusSeconds(1);

        service.sendCode(EMAIL);

        ArgumentCaptor<String> codes = ArgumentCaptor.forClass(String.class);
        verify(emailService, times(2)).sendPasswordResetCode(anyString(), codes.capture());
        String secondCode = codes.getAllValues().get(1);
        if (!firstCode.equals(secondCode)) {
            assertThrows(BadRequestException.class, () -> service.resetPassword(EMAIL, firstCode, "new-password"));
        }
        service.resetPassword(EMAIL, secondCode, "new-password");
        assertTrue(resetCodes.codes.isEmpty());
    }

    @Test
    void unknownEmailOnResetIsRejected() {
        assertThrows(BadRequestException.class, () -> service.resetPassword("nobody@example.com", "123456", "new-password"));
        assertFalse(resetCodes.codes.containsKey(2L));
    }

    private String requestCode() {
        service.sendCode(EMAIL);
        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendPasswordResetCode(eq(EMAIL), code.capture());
        return code.getValue();
    }

    private String otherCode(String code) {
        return code.equals("000000") ? "111111" : "000000";
    }

    private static class InMemoryResetCodes implements PasswordResetCodeDAO {

        private final Map<Long, PasswordResetCode> codes = new HashMap<>();

        @Override
        public Optional<PasswordResetCode> findByUserId(long userId) {
            return Optional.ofNullable(codes.get(userId));
        }

        @Override
        public void save(PasswordResetCode code) {
            codes.put(code.getUserId(), code);
        }

        @Override
        public void delete(PasswordResetCode code) {
            codes.remove(code.getUserId());
        }
    }
}
