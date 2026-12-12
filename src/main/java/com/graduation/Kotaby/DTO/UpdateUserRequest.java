package com.graduation.Kotaby.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "Please enter your name")
        @Size(max = 100, message = "Name cannot be longer than 100 characters") String userName,
        @Pattern(regexp = "^$|^[\\s\\S]{8,72}$", message = "Password must be between 8 and 72 characters") String password) {
}
