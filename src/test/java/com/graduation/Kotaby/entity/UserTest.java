package com.graduation.Kotaby.entity;

import com.graduation.Kotaby.entity.primary.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void toStringDoesNotContainPassword() {
        User user = new User("user", "secret-hash", "user@example.com");

        String text = user.toString();

        assertTrue(text.contains("user@example.com"));
        assertFalse(text.contains("secret-hash"));
    }
}
