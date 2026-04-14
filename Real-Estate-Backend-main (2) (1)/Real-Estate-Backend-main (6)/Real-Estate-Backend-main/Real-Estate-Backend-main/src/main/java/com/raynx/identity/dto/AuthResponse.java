package com.raynx.identity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String message;
    private String role;
    private String accessToken;
    private String refreshToken;

}