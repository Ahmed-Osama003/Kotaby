package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.config.SecurityConfig;
import com.graduation.Kotaby.entity.primary.Streak;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.service.AccessService;
import com.graduation.Kotaby.service.CheckerService;
import com.graduation.Kotaby.service.JwtService;
import com.graduation.Kotaby.service.PasswordResetService;
import com.graduation.Kotaby.service.MemorizationService;
import com.graduation.Kotaby.service.ModelService;
import com.graduation.Kotaby.service.RecitationService;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.TaskService;
import com.graduation.Kotaby.service.UserDetailsService;
import com.graduation.Kotaby.service.UserService;
import com.graduation.Kotaby.service.WordsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UserController.class, QuranController.class, StreakController.class,
        TaskController.class, ModelController.class, RecitationController.class},
        properties = {"jwt.secret=test-secret-that-is-long-enough-123", "jwt.expiration=1h"})
@Import({SecurityConfig.class, JwtService.class, AccessService.class})
class ValidationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private PasswordResetService passwordResetService;
    @MockitoBean
    private UserDetailsService userDetailsService;
    @MockitoBean
    private StreakService streakService;
    @MockitoBean
    private TaskService taskService;
    @MockitoBean
    private WordsService wordsService;
    @MockitoBean
    private MemorizationService memorizationService;
    @MockitoBean
    private ModelService modelService;
    @MockitoBean
    private CheckerService checkerService;
    @MockitoBean
    private RecitationService recitationService;

    @Test
    void registerRejectsInvalidData() throws Exception {
        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\": \"\", \"email\": \"not-an-email\", \"password\": \"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please check the information you entered"))
                .andExpect(jsonPath("$.errors.userName").value("Please enter your name"))
                .andExpect(jsonPath("$.errors.email").value("Please enter a valid email address"))
                .andExpect(jsonPath("$.errors.password").value("Password must be between 8 and 72 characters"));

        verify(userService, never()).saveUser(any());
    }

    @Test
    void registerRejectsEmptyBody() throws Exception {
        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verify(userService, never()).saveUser(any());
    }

    @Test
    void loginRejectsMissingFields() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Please enter your email"))
                .andExpect(jsonPath("$.errors.password").value("Please enter your password"));
    }

    @Test
    void loginAcceptsOldShortPasswords() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"user@example.com\", \"password\": \"123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void resetPasswordRejectsShortPassword() throws Exception {
        mockMvc.perform(post("/users/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"user@example.com\", \"code\": \"12345\", \"password\": \"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.code").value("The code must be 6 digits"))
                .andExpect(jsonPath("$.errors.password").exists());

        verifyNoInteractions(passwordResetService);
    }

    @Test
    void updateRejectsShortPassword() throws Exception {
        mockMvc.perform(post("/users/1/update").header(HttpHeaders.AUTHORIZATION, token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\": \"user\", \"password\": \"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void updateAllowsEmptyPassword() throws Exception {
        when(userService.getUser(1)).thenReturn(user());

        mockMvc.perform(post("/users/1/update").header(HttpHeaders.AUTHORIZATION, token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\": \"user\", \"password\": \"\"}"))
                .andExpect(status().isOk());

        verify(userService, never()).changePassword(any(), any());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 605})
    void quranPageMustBeInRange(int page) throws Exception {
        mockMvc.perform(get("/quran/page/" + page))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.pageNumber").value("Page number must be between 1 and 604"));

        verifyNoInteractions(wordsService);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 605})
    void readingPlanDaysMustBeInRange(int days) throws Exception {
        mockMvc.perform(post("/tasks/create-reading-plan?userId=1&days=" + days).header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.days").exists());

        verify(taskService, never()).createQuranReadingPlan(anyInt(), anyInt());
    }

    @Test
    void taskProgressMustBeInRange() throws Exception {
        mockMvc.perform(put("/tasks/1/progress?progress=101").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void savedWordPositionCannotBeNegative() throws Exception {
        mockMvc.perform(post("/memo/save?id=1&page=1&last=-1").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.last").value("Word position cannot be negative"));

        verifyNoInteractions(memorizationService);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 101})
    void recitationHistoryLimitMustBeInRange(int limit) throws Exception {
        mockMvc.perform(get("/recitations/user/1?limit=" + limit).header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.limit").value("Limit must be between 1 and 100"));

        verifyNoInteractions(recitationService);
    }

    @Test
    void streakRejectsInvalidSurah() throws Exception {
        mockMvc.perform(post("/streak/update/1").header(HttpHeaders.AUTHORIZATION, token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lastSurah\": 115, \"lastAyah\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.lastSurah").value("Surah number must be between 1 and 114"));

        verifyNoInteractions(streakService);
    }

    @Test
    void streakWithoutLastReadKeepsTheOldOne() throws Exception {
        when(streakService.getStreak(1)).thenReturn(Optional.of(new Streak()));

        mockMvc.perform(post("/streak/update/1").header(HttpHeaders.AUTHORIZATION, token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        verify(userService, never()).updateLastRead(anyInt(), anyInt(), anyInt());
    }

    private String token() {
        return "Bearer " + jwtService.generateToken(user());
    }

    private User user() {
        User user = new User("user", "secret123", "user@example.com");
        user.setId(1L);
        return user;
    }
}
