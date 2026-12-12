package com.graduation.Kotaby.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {
    @NotBlank(message = "Please enter your email")
    @Email(message = "Please enter a valid email address")
    private String email;
    @NotBlank(message = "Please enter a new password")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    public ResetPasswordRequest() {}

    public ResetPasswordRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
