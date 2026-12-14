package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.DTO.AuthResponse;
import com.graduation.Kotaby.DTO.ForgotPasswordRequest;
import com.graduation.Kotaby.DTO.LoginRequest;
import com.graduation.Kotaby.DTO.ResetPasswordRequest;
import com.graduation.Kotaby.DTO.UpdateUserRequest;
import com.graduation.Kotaby.DTO.UserDTO;
import com.graduation.Kotaby.entity.primary.Streak;
import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.entity.primary.UserDetails;
import com.graduation.Kotaby.exception.NotFoundException;
import com.graduation.Kotaby.service.JwtService;
import com.graduation.Kotaby.service.PasswordResetService;
import com.graduation.Kotaby.service.StreakService;
import com.graduation.Kotaby.service.UserDetailsService;
import com.graduation.Kotaby.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final UserDetailsService userDetailsService;
    private final StreakService streakService;
    private final JwtService jwtService;
    private final PasswordResetService passwordResetService;

    public UserController(UserService userService, UserDetailsService userDetailsService,
                          StreakService streakService, JwtService jwtService,
                          PasswordResetService passwordResetService) {
        this.userService = userService;
        this.userDetailsService = userDetailsService;
        this.streakService = streakService;
        this.jwtService = jwtService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        User user = userService.getUserByEmail(loginRequest.email());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "incorrect email or password"));
        }
        if (!userService.checkPassword(user, loginRequest.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "incorrect email or password"));
        }
        UserDetails userDetails = userDetailsService.getUserDetails(user.getId().intValue());
        Streak streak = streakService.getStreak(user.getId().intValue())
                .orElseGet(() -> null);
        if (streak == null) {
            streakService.create(user.getId().intValue());
        }
        return ResponseEntity.ok(new AuthResponse(jwtService.generateToken(user), new UserDTO(user, userDetails)));
    }

    @PostMapping("/register")
    public ResponseEntity<?> saveUser(@Valid @RequestBody UserDTO userDTO) {
        userDTO.setId(null);
        User user = userService.getUserByEmail(userDTO.getEmail());
        if (user != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email is already registered"));
        }
        user = userDTO.toUser();
        userService.saveUser(user);
        userDTO.setId(user.getId());
        UserDetails userDetails = userDTO.toUserDetails();
        userDetails.setUserId(user.getId());
        userDetailsService.saveUserDetails(userDetails);
        streakService.create(user.getId().intValue());
        return ResponseEntity.ok(new AuthResponse(jwtService.generateToken(user), new UserDTO(user, userDetails)));
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @PostMapping("/{userId}/update")
    public ResponseEntity<?> updateUser(@PathVariable int userId, @Valid @RequestBody UpdateUserRequest request) {
        User existingUser = userService.getUser(userId);
        if (existingUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found"));
        }
        existingUser.setUserName(request.userName());
        if (request.password() != null && !request.password().isEmpty()) {
            userService.changePassword(existingUser, request.password());
        } else {
            userService.updateUser(existingUser);
        }
        UserDetails userDetails = userDetailsService.getUserDetails(userId);
        return ResponseEntity.ok(new UserDTO(existingUser, userDetails));
    }

    @PreAuthorize("@accessService.isCurrentUser(#id)")
    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable int id) {
        User user = userService.getUser(id);
        if (user == null) {
            throw new NotFoundException("User not found");
        }
        UserDetails userDetails = userDetailsService.getUserDetails(id);
        return new UserDTO(user, userDetails);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @PostMapping("/{userId}/photo")
    public ResponseEntity<String> updateUserPhoto(@PathVariable Long userId, @RequestPart("file") MultipartFile file) {
        String imageUrl = userDetailsService.updateProfilePhoto(userId, file);
        return ResponseEntity.ok(imageUrl);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.sendCode(request.email());
        return ResponseEntity.ok(Map.of("message", "If this email is registered, we sent a reset code to it"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.getEmail(), request.getCode(), request.getPassword());
        return ResponseEntity.ok(Map.of("message", "Your password has been reset, you can log in now"));
    }

}
