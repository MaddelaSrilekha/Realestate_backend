package com.raynx.identity.service;

import com.raynx.identity.dto.*;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    void logout();

    AuthResponse refreshToken(RefreshTokenRequest request);

    void verifyEmail(EmailVerificationRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);
}