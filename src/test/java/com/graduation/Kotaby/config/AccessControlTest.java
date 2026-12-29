package com.graduation.Kotaby.config;

import com.graduation.Kotaby.controller.ModelController;
import com.graduation.Kotaby.controller.QuranController;
import com.graduation.Kotaby.controller.RecitationController;
import com.graduation.Kotaby.controller.ReviewController;
import com.graduation.Kotaby.controller.StreakController;
import com.graduation.Kotaby.controller.TaskController;
import com.graduation.Kotaby.controller.UserController;
import com.graduation.Kotaby.entity.primary.Task;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.service.AccessService;
import com.graduation.Kotaby.service.CheckerService;
import com.graduation.Kotaby.service.JwtService;
import com.graduation.Kotaby.service.PasswordResetService;
import com.graduation.Kotaby.service.MemorizationService;
import com.graduation.Kotaby.service.ModelService;
import com.graduation.Kotaby.service.RecitationService;
import com.graduation.Kotaby.service.ReviewService;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.TaskService;
import com.graduation.Kotaby.service.UserDetailsService;
import com.graduation.Kotaby.service.UserService;
import com.graduation.Kotaby.service.WordsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UserController.class, QuranController.class, StreakController.class,
        TaskController.class, ModelController.class, RecitationController.class,
        ReviewController.class},
        properties = {"jwt.secret=test-secret-that-is-long-enough-123", "jwt.expiration=1h"})
@Import({SecurityConfig.class, JwtService.class, AccessService.class})
class AccessControlTest {

    private static final int TASK_ID = 10;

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
    @MockitoBean
    private ReviewService reviewService;

    private final User owner = user(1);
    private final User otherUser = user(2);

    @BeforeEach
    void setUp() {
        Task task = new Task();
        task.setUser(owner);
        when(taskService.getTask(TASK_ID)).thenReturn(task);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /users/1",
            "POST, /users/1/update",
            "GET, /streak/1",
            "POST, /streak/update/1",
            "GET, /quran/progress/1",
            "POST, /memo/save?id=1&page=1&last=5",
            "POST, /tasks/create-reading-plan?userId=1&days=30",
            "GET, /tasks/user/1",
            "GET, /tasks/user/1/summary",
            "DELETE, /tasks/user/1",
            "PUT, /tasks/10/complete",
            "PUT, /tasks/10/progress?progress=50",
            "GET, /recitations/user/1",
            "GET, /recitations/user/1/stats",
            "GET, /recitations/user/1/mistakes",
            "GET, /reviews/user/1",
            "GET, /reviews/user/1/today"
    })
    void userCannotAccessAnotherUsersData(String method, String url) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(method), url)
                        .header(HttpHeaders.AUTHORIZATION, bearer(otherUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\": \"user\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService, streakService, memorizationService, recitationService, reviewService);
        verify(taskService, never()).completeTask(anyInt());
        verify(taskService, never()).deleteUserTasks(anyInt());
    }

    @Test
    void userCannotUploadFilesForAnotherUser() throws Exception {
        mockMvc.perform(multipart("/users/1/photo").file("file", new byte[]{1})
                        .header(HttpHeaders.AUTHORIZATION, bearer(otherUser)))
                .andExpect(status().isForbidden());
        mockMvc.perform(multipart("/memo/transcribe").file("file", new byte[]{1})
                        .param("id", "1").param("page", "1")
                        .header(HttpHeaders.AUTHORIZATION, bearer(otherUser)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userDetailsService, modelService);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /quran/progress/1",
            "GET, /tasks/user/1",
            "POST, /memo/save?id=1&page=1&last=5",
            "PUT, /tasks/10/complete",
            "GET, /recitations/user/1",
            "GET, /recitations/user/1/stats",
            "GET, /recitations/user/1/mistakes",
            "GET, /reviews/user/1",
            "GET, /reviews/user/1/today"
    })
    void userCanAccessOwnData(String method, String url) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(method), url)
                        .header(HttpHeaders.AUTHORIZATION, bearer(owner)))
                .andExpect(status().isOk());
    }

    @Test
    void missingTaskIsForbidden() throws Exception {
        mockMvc.perform(put("/tasks/999/complete").header(HttpHeaders.AUTHORIZATION, bearer(owner)))
                .andExpect(status().isForbidden());
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    private static User user(long id) {
        User user = new User("user" + id, "secret123", "user" + id + "@example.com");
        user.setId(id);
        return user;
    }
}
