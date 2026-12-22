package com.graduation.Kotaby.config;

import com.graduation.Kotaby.controller.QuranController;
import com.graduation.Kotaby.service.AccessService;
import com.graduation.Kotaby.service.MemorizationService;
import com.graduation.Kotaby.service.TaskService;
import com.graduation.Kotaby.service.WordsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = QuranController.class, properties = {
        "jwt.secret=test-secret-that-is-long-enough-123",
        "jwt.expiration=1h",
        "cors.allowed-origins=https://kotaby.app, http://localhost:3000"})
@Import({SecurityConfig.class, AccessService.class})
class CorsTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private WordsService wordsService;
    @MockitoBean
    private MemorizationService memorizationService;
    @MockitoBean
    private TaskService taskService;

    @Test
    void allowedOriginCanCallTheApi() throws Exception {
        mockMvc.perform(options("/quran/progress/1")
                        .header(HttpHeaders.ORIGIN, "https://kotaby.app")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://kotaby.app"));
    }

    @Test
    void secondAllowedOriginWorksToo() throws Exception {
        mockMvc.perform(get("/quran/page/1").header(HttpHeaders.ORIGIN, "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"));
    }

    @Test
    void otherOriginIsBlocked() throws Exception {
        mockMvc.perform(options("/quran/progress/1")
                        .header(HttpHeaders.ORIGIN, "https://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void requestWithoutOriginIsNotAffected() throws Exception {
        mockMvc.perform(get("/quran/page/1")).andExpect(status().isOk());
    }
}
