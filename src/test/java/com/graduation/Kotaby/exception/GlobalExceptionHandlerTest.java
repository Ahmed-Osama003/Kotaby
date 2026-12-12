package com.graduation.Kotaby.exception;

import com.graduation.Kotaby.config.SecurityConfig;
import com.graduation.Kotaby.controller.StreakController;
import com.graduation.Kotaby.controller.TaskController;
import com.graduation.Kotaby.controller.UserController;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.service.AccessService;
import com.graduation.Kotaby.service.JwtService;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.TaskService;
import com.graduation.Kotaby.service.UserDetailsService;
import com.graduation.Kotaby.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UserController.class, StreakController.class, TaskController.class},
        properties = {"jwt.secret=test-secret-that-is-long-enough-123", "jwt.expiration=1h"})
@Import({SecurityConfig.class, JwtService.class, AccessService.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserDetailsService userDetailsService;
    @MockitoBean
    private StreakService streakService;
    @MockitoBean
    private TaskService taskService;

    @Test
    void missingUserReturns404() throws Exception {
        mockMvc.perform(get("/users/1").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void missingStreakReturns404() throws Exception {
        when(streakService.getStreak(1)).thenReturn(Optional.empty());

        mockMvc.perform(get("/streak/1").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Streak not found"));
    }

    @Test
    void invalidDaysReturns400() throws Exception {
        mockMvc.perform(post("/tasks/create-reading-plan?userId=1&days=0").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Days must be greater than zero"));
    }

    @Test
    void wrongParameterTypeReturns400() throws Exception {
        mockMvc.perform(get("/tasks/user/abc").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void duplicateEmailInDatabaseReturns409() throws Exception {
        doThrow(new DataIntegrityViolationException("Duplicate entry")).when(userService).saveUser(any());

        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\": \"user\", \"email\": \"user@example.com\", \"password\": \"secret123\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().string(not(containsString("Duplicate entry"))));
    }

    @Test
    void unexpectedErrorDoesNotLeakDetails() throws Exception {
        when(taskService.getUserTasksAsDTO(1)).thenThrow(new IllegalStateException("database password is wrong"));

        mockMvc.perform(get("/tasks/user/1").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong, please try again later"))
                .andExpect(content().string(not(containsString("password"))));
    }

    @Test
    void accessDeniedReturns403WithMessage() throws Exception {
        mockMvc.perform(get("/users/2").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have access to this resource"));
    }

    @Test
    void unknownUrlReturns404() throws Exception {
        mockMvc.perform(get("/users").header(HttpHeaders.AUTHORIZATION, token()))
                .andExpect(status().isNotFound());
    }

    private String token() {
        User user = new User("user", "secret123", "user@example.com");
        user.setId(1L);
        return "Bearer " + jwtService.generateToken(user);
    }
}
