package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.entity.primary.Streak;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.entity.primary.UserDetails;
import com.graduation.Kotaby.service.JwtService;
import com.graduation.Kotaby.service.PasswordResetService;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.UserDetailsService;
import com.graduation.Kotaby.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    private static final String EMAIL = "user@example.com";
    private static final String CREDENTIALS = """
            {"userName": "user", "email": "user@example.com", "password": "secret123"}
            """;

    private final UserService userService = mock(UserService.class);
    private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
    private final StreakService streakService = mock(StreakService.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final PasswordResetService passwordResetService = mock(PasswordResetService.class);
    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new UserController(userService, userDetailsService, streakService, jwtService,
                        passwordResetService))
                .build();
        user = new User("user", "secret123", EMAIL);
        user.setId(1L);
        when(userDetailsService.getUserDetails(1)).thenReturn(new UserDetails());
        when(jwtService.generateToken(any())).thenReturn("test-token");
    }

    @Test
    void loginReturnsTokenWithoutPassword() throws Exception {
        when(userService.getUserByEmail(EMAIL)).thenReturn(user);
        when(userService.checkPassword(user, "secret123")).thenReturn(true);
        when(streakService.getStreak(1)).thenReturn(Optional.of(new Streak()));

        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON).content(CREDENTIALS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-token"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void loginWithWrongPasswordIsRejected() throws Exception {
        when(userService.getUserByEmail(EMAIL)).thenReturn(user);
        when(userService.checkPassword(user, "secret123")).thenReturn(false);

        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON).content(CREDENTIALS))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("incorrect email or password"));
    }

    @Test
    void updateWithoutPasswordKeepsTheCurrentOne() throws Exception {
        when(userService.getUser(1)).thenReturn(user);

        mockMvc.perform(post("/users/1/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\": \"new name\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("new name"));

        verify(userService).updateUser(user);
        verify(userService, never()).changePassword(any(), any());
    }

    @Test
    void registerSavesPasswordButDoesNotReturnIt() throws Exception {
        doAnswer(invocation -> {
            invocation.<User>getArgument(0).setId(1L);
            return null;
        }).when(userService).saveUser(any());

        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON).content(CREDENTIALS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-token"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.password").doesNotExist());

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userService).saveUser(savedUser.capture());
        assertEquals("secret123", savedUser.getValue().getPassword());
    }

    @Test
    void registerWithExistingEmailDoesNotExposeTheAccount() throws Exception {
        when(userService.getUserByEmail(EMAIL)).thenReturn(user);

        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON).content(CREDENTIALS))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email is already registered"))
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userService, never()).saveUser(any());
    }

    @Test
    void getUserDoesNotReturnPassword() throws Exception {
        when(userService.getUser(1)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}
