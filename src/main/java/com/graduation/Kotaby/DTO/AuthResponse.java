package com.graduation.Kotaby.DTO;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

public class AuthResponse {

    private final String token;

    @JsonUnwrapped
    private final UserDTO user;

    public AuthResponse(String token, UserDTO user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public UserDTO getUser() {
        return user;
    }
}
