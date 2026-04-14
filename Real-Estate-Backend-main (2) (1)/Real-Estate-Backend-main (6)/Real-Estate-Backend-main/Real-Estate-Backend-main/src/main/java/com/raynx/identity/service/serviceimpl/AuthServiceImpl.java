package com.raynx.identity.service.serviceimpl;

import com.raynx.common.exception.BadRequestException;
import com.raynx.common.security.JwtProvider;
import com.raynx.identity.dto.*;
import com.raynx.identity.entity.RefreshToken;
import com.raynx.identity.repository.RefreshTokenRepository;
import com.raynx.identity.service.AuthService;
import com.raynx.identity.service.EmailService;
import com.raynx.identity.service.RefreshTokenService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;


    @Override
    public AuthResponse register(RegisterRequest request) {

        //  CHECK IF EMAIL EXISTS
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());

        if (existingUser.isPresent()) {
            User user = existingUser.get();

            //  If already verified -- block
            if (user.isEnabled()) {
                throw new BadRequestException("Email already registered and verified");
            }

            // If NOT verified -- resend OTP
            String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

            user.setEmailOtp(otp);
            user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));

            userRepository.save(user);

            emailService.sendEmail(
                    user.getEmail(),
                    "Your Verification OTP",
                    "Your OTP is: " + otp
            );

            return new AuthResponse(
                    user.getId(),
                    "OTP resent. Please verify your email.",
                    user.getRole().name(),
                    null,
                    null
            );
        }

        //  NORMAL REGISTRATION FLOW
        if (request.getRole().name().equals("ADMIN") ||
                request.getRole().name().equals("FINANCE_ADMIN") ||
                request.getRole().name().equals("AGENT") ||
                request.getRole().name().equals("SUPER_ADMIN")) {

            throw new BadRequestException("Must be created by SUPER_ADMIN");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        user.setEmailOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        user.setEnabled(false);

        userRepository.save(user);

        emailService.sendEmail(
                user.getEmail(),
                "Your Verification OTP",
                "Your OTP is: " + otp
        );

        return new AuthResponse(
                user.getId(),
                "OTP sent to your email. Please verify.",
                user.getRole().name(),
                null,
                null
        );
    }
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        // ✅ Prevent login if email is not verified
        if (!user.isEnabled()) {
            throw new BadRequestException("Email not verified. Please verify your email before logging in.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");

        }

        String accessToken = jwtProvider.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);


        String message = user.getRole().name() + " login successfully";

        return new AuthResponse(
                user.getId(),
                message,
                user.getRole().name(),
                accessToken,
                refreshToken.getToken()
        );
    }
    @Override
    public void logout() {
        // Later: invalidate refresh token
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() ->
                        new BadRequestException("Invalid refresh token"));

        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadRequestException("Refresh token expired");
        }

        User user = refreshToken.getUser();

        String newAccessToken = jwtProvider.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        //  Rotate refresh token (more secure)
        String newRefreshTokenValue = UUID.randomUUID().toString();
        refreshToken.setToken(newRefreshTokenValue);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(
                user.getId(),
                "Token refreshed successfully",
                user.getRole().name(),
                newAccessToken,
                newRefreshTokenValue
        );
    }
    @Override
    public void verifyEmail(EmailVerificationRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (user.isEnabled()) {
            throw new BadRequestException("Email already verified");
        }

        if (user.getEmailOtp() == null ||
                !user.getEmailOtp().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP");
        }

        if (user.getOtpExpiry() == null ||
                user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }

        user.setEnabled(true);
        user.setEmailOtp(null);
        user.setOtpExpiry(null);

        userRepository.save(user);
    }
    @Override
    public void forgotPassword(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        //  Generate OTP
        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        user.setResetOtp(otp);
        user.setResetOtpExpiry(LocalDateTime.now().plusMinutes(5));

        userRepository.save(user);

        //  Send Email
        emailService.sendEmail(
                user.getEmail(),
                "Password Reset OTP",
                "Your OTP is: " + otp + "\nValid for 5 minutes"
        );
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (user.getResetOtp() == null ||
                !user.getResetOtp().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP");
        }

        if (user.getResetOtpExpiry() == null ||
                user.getResetOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetOtp(null);
        user.setResetOtpExpiry(null);

        userRepository.save(user);
    }
}