package com.graduation.Kotaby.service;

import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.repository.UserDAO;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class UserServiceImplTest {

    private final UserDAO userDAO = mock(UserDAO.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final UserServiceImpl userService = new UserServiceImpl(userDAO, passwordEncoder);

    @Test
    void saveUserHashesPassword() {
        User user = userWithPassword("secret123");

        userService.saveUser(user);

        assertNotEquals("secret123", user.getPassword());
        assertTrue(passwordEncoder.matches("secret123", user.getPassword()));
        verify(userDAO).saveUser(user);
    }

    @Test
    void checkPasswordWorksWithHashedPassword() {
        User user = userWithPassword(passwordEncoder.encode("secret123"));

        assertTrue(userService.checkPassword(user, "secret123"));
        assertFalse(userService.checkPassword(user, "wrong"));
        verify(userDAO, never()).updateUser(any());
    }

    @Test
    void hashCannotBeUsedAsPassword() {
        String hash = passwordEncoder.encode("secret123");

        assertFalse(userService.checkPassword(userWithPassword(hash), hash));
    }

    @Test
    void oldPlainPasswordIsHashedAfterLogin() {
        User user = userWithPassword("secret123");

        assertTrue(userService.checkPassword(user, "secret123"));

        assertTrue(passwordEncoder.matches("secret123", user.getPassword()));
        verify(userDAO).updateUser(user);
    }

    @Test
    void wrongPasswordDoesNotChangeOldPlainPassword() {
        User user = userWithPassword("secret123");

        assertFalse(userService.checkPassword(user, "wrong"));

        assertEquals("secret123", user.getPassword());
        verify(userDAO, never()).updateUser(any());
    }

    @Test
    void missingPasswordIsRejected() {
        assertFalse(userService.checkPassword(userWithPassword(null), "secret123"));
        assertFalse(userService.checkPassword(userWithPassword("secret123"), null));
    }

    private User userWithPassword(String password) {
        return new User("user", password, "user@example.com");
    }
}
