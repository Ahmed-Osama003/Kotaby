package com.graduation.Kotaby.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final Duration codeExpiration;

    public EmailService(JavaMailSender mailSender,
                        @Value("${mail.from}") String from,
                        @Value("${password-reset.expiration}") Duration codeExpiration) {
        this.mailSender = mailSender;
        this.from = from;
        this.codeExpiration = codeExpiration;
    }

    @Async
    public void sendPasswordResetCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Your Kotaby password reset code");
        message.setText("Your password reset code is " + code + ".\n\n"
                + "It expires in " + codeExpiration.toMinutes() + " minutes. "
                + "If you did not ask to reset your password, you can ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Could not send password reset email", e);
        }
    }
}
