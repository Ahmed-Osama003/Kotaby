package com.graduation.Kotaby.service;

import com.graduation.Kotaby.entity.primary.PasswordResetCode;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.exception.BadRequestException;
import com.graduation.Kotaby.repository.PasswordResetCodeDAO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class PasswordResetService {

    static final int MAX_ATTEMPTS = 5;
    static final Duration RESEND_DELAY = Duration.ofMinutes(1);
    private static final String INVALID_CODE = "The code is wrong or has expired";

    private final SecureRandom random = new SecureRandom();
    private final UserService userService;
    private final PasswordResetCodeDAO resetCodeDAO;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final Clock clock;
    private final Duration expiration;

    public PasswordResetService(UserService userService, PasswordResetCodeDAO resetCodeDAO,
                                PasswordEncoder passwordEncoder, EmailService emailService, Clock clock,
                                @Value("${password-reset.expiration}") Duration expiration) {
        this.userService = userService;
        this.resetCodeDAO = resetCodeDAO;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.clock = clock;
        this.expiration = expiration;
    }

    @Transactional("primaryTransactionManager")
    public void sendCode(String email) {
        User user = userService.getUserByEmail(email);
        if (user == null) {
            return;
        }
        Instant now = clock.instant();
        PasswordResetCode resetCode = resetCodeDAO.findByUserId(user.getId())
                .orElseGet(() -> new PasswordResetCode(user.getId()));
        if (resetCode.getCreatedAt() != null && resetCode.getCreatedAt().plus(RESEND_DELAY).isAfter(now)) {
            return;
        }
        String code = String.format("%06d", random.nextInt(1_000_000));
        resetCode.setCodeHash(passwordEncoder.encode(code));
        resetCode.setCreatedAt(now);
        resetCode.setExpiresAt(now.plus(expiration));
        resetCode.setAttempts(0);
        resetCodeDAO.save(resetCode);
        emailService.sendPasswordResetCode(user.getEmail(), code);
    }

    @Transactional(value = "primaryTransactionManager", noRollbackFor = BadRequestException.class)
    public void resetPassword(String email, String code, String newPassword) {
        User user = userService.getUserByEmail(email);
        if (user == null) {
            throw new BadRequestException(INVALID_CODE);
        }
        PasswordResetCode resetCode = resetCodeDAO.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException(INVALID_CODE));
        if (resetCode.getAttempts() >= MAX_ATTEMPTS || !resetCode.getExpiresAt().isAfter(clock.instant())) {
            throw new BadRequestException(INVALID_CODE);
        }
        if (!passwordEncoder.matches(code, resetCode.getCodeHash())) {
            resetCode.setAttempts(resetCode.getAttempts() + 1);
            resetCodeDAO.save(resetCode);
            throw new BadRequestException(INVALID_CODE);
        }
        userService.changePassword(user, newPassword);
        resetCodeDAO.delete(resetCode);
    }
}
