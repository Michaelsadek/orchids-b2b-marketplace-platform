package com.teleport.marketplace.config;

import com.teleport.marketplace.entity.Role;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.VerificationStatus;
import com.teleport.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Data Seeder for Development
 * 
 * Creates initial admin user for testing.
 * Only runs in dev profile.
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Admin email for enterprise dashboard access
    private static final String ADMIN_EMAIL = "admin@teleport.io";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final String ADMIN_NAME = "System Administrator";

    @Override
    public void run(String... args) throws Exception {
        seedAdminUser();
    }

    private void seedAdminUser() {
        String emailHash = hashEmail(ADMIN_EMAIL);

        if (userRepository.existsByEmailHash(emailHash)) {
            log.info("Admin user already exists: {}", ADMIN_EMAIL);
            return;
        }

        User admin = User.builder()
                .email(ADMIN_EMAIL)
                .emailHash(emailHash)
                .password(passwordEncoder.encode(ADMIN_PASSWORD))
                .name(ADMIN_NAME)
                .role(Role.ADMIN)
                .verificationStatus(VerificationStatus.APPROVED)
                .isActive(true)
                .emailVerified(true)
                .build();

        userRepository.save(admin);
        log.info("╔═══════════════════════════════════════════════════════════╗");
        log.info("║              ADMIN USER CREATED SUCCESSFULLY              ║");
        log.info("╠═══════════════════════════════════════════════════════════╣");
        log.info("║  Email:    {}                           ║", ADMIN_EMAIL);
        log.info("║  Password: {}                               ║", ADMIN_PASSWORD);
        log.info("║                                                           ║");
        log.info("║  Access the Enterprise Admin Dashboard at:                ║");
        log.info("║  http://localhost:3000/admin/enterprise                   ║");
        log.info("╚═══════════════════════════════════════════════════════════╝");
    }

    private String hashEmail(String email) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(email.toLowerCase().getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
