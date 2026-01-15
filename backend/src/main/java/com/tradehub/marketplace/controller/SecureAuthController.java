package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.AuthDTO;
import com.tradehub.marketplace.entity.AuditLog;
import com.tradehub.marketplace.entity.Role;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.exception.BadRequestException;
import com.tradehub.marketplace.repository.UserRepository;
import com.tradehub.marketplace.security.FraudDetectionService;
import com.tradehub.marketplace.security.JwtTokenProvider;
import com.tradehub.marketplace.service.AuditLogService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import com.tradehub.marketplace.security.RateLimit;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class SecureAuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final FraudDetectionService fraudDetectionService;
    private final org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    @PostMapping("/login")
    @com.tradehub.marketplace.security.RateLimit(limit = 5, windowSeconds = 300) // 5 attempts per 5 minutes
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse response) {

        String clientIP = getClientIP(httpRequest);

        // Check for suspicious IP activity
        var ipCheck = fraudDetectionService.checkIpActivity(clientIP);
        if (ipCheck.isShouldBlock()) {
            auditLogService.logAuthEvent(
                    AuditLog.AuditAction.LOGIN_FAILURE,
                    request.getEmail(),
                    false,
                    "IP blocked due to suspicious activity");
            throw new BadRequestException("Too many failed attempts. Please try again later.");
        }

        // Check for excessive failed logins for this email
        if (auditLogService.hasExcessiveFailedLogins(request.getEmail(), 5, 15)) {
            auditLogService.logBruteForceAttempt(request.getEmail(), clientIP);
            throw new BadRequestException("Account temporarily locked due to multiple failed login attempts.");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate token pair
            JwtTokenProvider.TokenPair tokens = tokenProvider.generateTokenPair(authentication);

            // Log successful login
            auditLogService.logAuthEvent(
                    AuditLog.AuditAction.LOGIN_SUCCESS,
                    request.getEmail(),
                    true,
                    null);

            // Set refresh token as HTTP-only cookie for security
            Cookie refreshCookie = new Cookie("refresh_token", tokens.getRefreshToken());
            refreshCookie.setHttpOnly(true);
            refreshCookie.setSecure(true); // Enable in production with HTTPS
            refreshCookie.setPath("/api/auth/refresh");
            refreshCookie.setMaxAge((int) (tokens.getRefreshTokenExpiresIn() / 1000));
            response.addCookie(refreshCookie);

            // Get User entity securely
            Object principal = authentication.getPrincipal();
            Long userId;
            String userEmail;
            String userName;
            String userRole;
            Long companyId = null;

            if (principal instanceof com.tradehub.marketplace.security.UserDetailsImpl userDetailsImpl) {
                userId = userDetailsImpl.getId();
                userEmail = userDetailsImpl.getEmail();
                userName = userDetailsImpl.getUsername(); // Assuming username is email or name
                userRole = userDetailsImpl.getAuthorities().stream().findFirst().map(a -> a.getAuthority())
                        .orElse("USER");
                // companyId from userDetailsImpl if available
            } else {
                // Fallback if principal is User entity or other
                // Force fetching from DB to be safe and get Company ID
                String pEmail = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
                User user = userRepository.findByEmail(pEmail).orElseThrow();
                userId = user.getId();
                userEmail = user.getEmail();
                userName = user.getName();
                userRole = user.getRole().name();
                companyId = user.getCompany() != null ? user.getCompany().getId() : null;
            }

            return ResponseEntity.ok(LoginResponse.builder()
                    .accessToken(tokens.getAccessToken())
                    .tokenType(tokens.getTokenType())
                    .expiresIn(tokens.getAccessTokenExpiresIn())
                    .user(UserInfo.builder()
                            .id(userId)
                            .email(userEmail)
                            .name(userName)
                            .role(userRole)
                            .companyId(companyId)
                            .build())
                    .build());

        } catch (BadCredentialsException e) {
            auditLogService.logAuthEvent(
                    AuditLog.AuditAction.LOGIN_FAILURE,
                    request.getEmail(),
                    false,
                    "Invalid credentials");
            throw new BadRequestException("Invalid email or password");

        } catch (LockedException e) {
            auditLogService.logAuthEvent(
                    AuditLog.AuditAction.LOGIN_FAILURE,
                    request.getEmail(),
                    false,
                    "Account locked");
            throw new BadRequestException("Account is locked. Please contact support.");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @CookieValue(name = "refresh_token", required = false) String refreshToken,
            @RequestBody(required = false) RefreshRequest requestBody) {

        // Get refresh token from cookie or request body
        String token = refreshToken != null ? refreshToken
                : (requestBody != null ? requestBody.getRefreshToken() : null);

        if (token == null || !tokenProvider.validateRefreshToken(token)) {
            throw new BadRequestException("Invalid or expired refresh token");
        }

        String email = tokenProvider.getEmailFromToken(token);

        // Use UserDetailsService to load UserDetails (which handles UserDetailsImpl
        // conversion)
        org.springframework.security.core.userdetails.UserDetails userDetails = userDetailsService
                .loadUserByUsername(email);

        if (!userDetails.isEnabled()) {
            throw new BadRequestException("Account is disabled");
        }

        // Revoke old refresh token
        tokenProvider.revokeToken(token);

        // Generate new token pair
        JwtTokenProvider.TokenPair tokens = tokenProvider.generateTokenPair(userDetails);

        auditLogService.logAuthEvent(
                AuditLog.AuditAction.TOKEN_REFRESH,
                email,
                true,
                null);

        return ResponseEntity.ok(Map.of(
                "accessToken", tokens.getAccessToken(),
                "tokenType", tokens.getTokenType(),
                "expiresIn", tokens.getAccessTokenExpiresIn()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @CookieValue(name = "refresh_token", required = false) String refreshToken,
            HttpServletResponse response) {

        // Revoke access token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);
            tokenProvider.revokeToken(accessToken);

            String email = tokenProvider.getEmailFromToken(accessToken);
            auditLogService.logAuthEvent(
                    AuditLog.AuditAction.LOGOUT,
                    email,
                    true,
                    null);
        }

        // Revoke refresh token
        if (refreshToken != null) {
            tokenProvider.revokeToken(refreshToken);
        }

        // Clear refresh token cookie
        Cookie clearCookie = new Cookie("refresh_token", "");
        clearCookie.setHttpOnly(true);
        clearCookie.setSecure(true);
        clearCookie.setPath("/api/auth/refresh");
        clearCookie.setMaxAge(0);
        response.addCookie(clearCookie);

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/register")
    @RateLimit(limit = 3, windowSeconds = 3600) // 3 registrations per hour per IP
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        // Validate password strength
        validatePasswordStrength(request.getPassword());

        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.valueOf(request.getRole()))
                .isActive(true)
                .build();

        user = userRepository.save(user);

        auditLogService.logAuditEvent(
                AuditLog.AuditAction.USER_CREATED,
                "User",
                user.getId(),
                "User registered",
                true);

        return ResponseEntity.ok(Map.of(
                "message", "Registration successful",
                "userId", user.getId()));
    }

    @PostMapping("/change-password")
    @RateLimit(limit = 2, windowSeconds = 300) // 2 password changes per 5 minutes
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Validate new password
        validatePasswordStrength(request.getNewPassword());

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all existing tokens
        tokenProvider.revokeAllUserTokens(user.getEmail());

        auditLogService.logAuthEvent(
                AuditLog.AuditAction.PASSWORD_CHANGE,
                user.getEmail(),
                true,
                null);

        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    private void validatePasswordStrength(String password) {
        if (password.length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new BadRequestException("Password must contain at least one uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new BadRequestException("Password must contain at least one lowercase letter");
        }
        if (!password.matches(".*\\d.*")) {
            throw new BadRequestException("Password must contain at least one digit");
        }
        if (!password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new BadRequestException("Password must contain at least one special character");
        }
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    // Request/Response DTOs
    @lombok.Data
    public static class LoginRequest {
        @NotBlank
        @Email
        private String email;
        @NotBlank
        private String password;
    }

    @lombok.Data
    @lombok.Builder
    public static class LoginResponse {
        private String accessToken;
        private String tokenType;
        private long expiresIn;
        private UserInfo user;
    }

    @lombok.Data
    @lombok.Builder
    public static class UserInfo {
        private Long id;
        private String email;
        private String name;
        private String role;
        private Long companyId;
    }

    @lombok.Data
    public static class RefreshRequest {
        private String refreshToken;
    }

    @lombok.Data
    public static class RegisterRequest {
        @NotBlank
        @Email
        private String email;
        @NotBlank
        @Size(min = 2, max = 100)
        private String name;
        @NotBlank
        @Size(min = 8)
        private String password;
        @NotBlank
        private String role;
    }

    @lombok.Data
    public static class ChangePasswordRequest {
        @NotBlank
        private String currentPassword;
        @NotBlank
        @Size(min = 8)
        private String newPassword;
    }
}
