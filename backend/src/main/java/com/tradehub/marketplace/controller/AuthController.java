package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.entity.Role;
import com.tradehub.marketplace.entity.VerificationStatus;
import com.tradehub.marketplace.repository.UserRepository;
import com.tradehub.marketplace.security.JwtUtils;
import com.tradehub.marketplace.security.RateLimit;
import com.tradehub.marketplace.security.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@SuppressWarnings("null")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;

    public AuthController(AuthenticationManager authenticationManager,
            UserRepository userRepository,
            PasswordEncoder encoder,
            JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/signin")
    @RateLimit(requests = 5, window = 60)
    public ResponseEntity<?> authenticateUser(@RequestBody Map<String, String> loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.get("email"), loginRequest.get("password")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("token", jwt);
        response.put("id", userDetails.getId());
        response.put("email", userDetails.getUsername());
        response.put("role", userDetails.getAuthorities());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> signUpRequest) {
        String email = signUpRequest.get("email");
        if (email == null)
            return ResponseEntity.badRequest().body("Error: Email is required!");

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("Error: Email is already in use!");
        }

        User user = User.builder()
                .email(email)
                .password(encoder.encode(signUpRequest.get("password")))
                .role(Role.valueOf(signUpRequest.get("role")))
                .verificationStatus(VerificationStatus.NOT_STARTED)
                .isActive(true)
                .build();

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully!");
    }
}
