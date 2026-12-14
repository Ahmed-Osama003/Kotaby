package com.graduation.Kotaby.config;

import com.graduation.Kotaby.controller.QuranController;
import com.graduation.Kotaby.controller.UserController;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.service.AccessService;
import com.graduation.Kotaby.service.JwtService;
import com.graduation.Kotaby.service.PasswordResetService;
import com.graduation.Kotaby.service.MemorizationService;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.TaskService;
import com.graduation.Kotaby.service.UserDetailsService;
import com.graduation.Kotaby.service.UserService;
import com.graduation.Kotaby.service.WordsService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UserController.class, QuranController.class},
        properties = {"jwt.secret=test-secret-that-is-long-enough-123", "jwt.expiration=1h"})
@Import({SecurityConfig.class, JwtService.class, AccessService.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private JwtDecoder jwtDecoder;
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

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mockMvc.perform(get("/quran/progress/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithValidTokenIsAccepted() throws Exception {
        mockMvc.perform(get("/quran/progress/1").header(HttpHeaders.AUTHORIZATION, bearer(jwtService)))
                .andExpect(status().isOk());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("1")
                .issuedAt(now.minus(Duration.ofHours(2)))
                .expiresAt(now.minus(Duration.ofHours(1)))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        mockMvc.perform(get("/quran/progress/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        SecretKeySpec otherKey = new SecretKeySpec(
                "another-secret-that-is-long-enough-1".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtService attacker = new JwtService(new NimbusJwtEncoder(new ImmutableSecret<>(otherKey)), Duration.ofHours(1));

        mockMvc.perform(get("/quran/progress/1").header(HttpHeaders.AUTHORIZATION, bearer(attacker)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicEndpointsDoNotNeedToken() throws Exception {
        mockMvc.perform(get("/quran/page/1")).andExpect(status().isOk());
        mockMvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON).content("not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void preflightRequestDoesNotNeedToken() throws Exception {
        mockMvc.perform(options("/quran/progress/1")
                        .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk());
    }

    @Test
    void tokenContainsUserId() {
        assertEquals("1", jwtDecoder.decode(jwtService.generateToken(user())).getSubject());
    }

    @Test
    void shortSecretIsRejected() {
        assertThrows(IllegalStateException.class, () -> new SecurityConfig().jwtSecretKey("short"));
    }

    private String bearer(JwtService service) {
        return "Bearer " + service.generateToken(user());
    }

    private User user() {
        User user = new User("user", "secret123", "user@example.com");
        user.setId(1L);
        return user;
    }
}
