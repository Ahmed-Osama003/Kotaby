package com.graduation.Kotaby.repository;

import com.graduation.Kotaby.entity.primary.PasswordResetCode;

import java.util.Optional;

public interface PasswordResetCodeDAO {

    Optional<PasswordResetCode> findByUserId(long userId);

    void save(PasswordResetCode code);

    void delete(PasswordResetCode code);
}
