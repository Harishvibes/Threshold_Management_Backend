package com.example.thresholdalert.config;

import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.enums.Role;
import com.example.thresholdalert.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Seeds one default ADMIN user at startup when no ADMIN account exists yet,
 * using ADMIN_EMAIL and ADMIN_PASSWORD from environment variables.
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    private static final String DEV_PASSWORD = "Admin@12345";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String name;
    private final String email;
    private final String password;

    public AdminInitializer(UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.name}") String name,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.name = name;
        this.email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        this.password = password == null ? "" : password;
    }

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(Role.ADMIN) > 0) {
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            log.warn("Skipping default ADMIN seed because ADMIN_EMAIL or ADMIN_PASSWORD is blank.");
            return;
        }
        if (userRepository.existsByEmail(email)) {
            log.warn("No ADMIN exists and {} is already registered as a non-ADMIN account.", email);
            return;
        }
        userRepository.save(new User(name.trim(), email, passwordEncoder.encode(password), Role.ADMIN));
        log.info("Seeded default ADMIN account: {}", email);
        if (DEV_PASSWORD.equals(password)) {
            log.warn("Default ADMIN is using the development fallback password. Set ADMIN_PASSWORD in .env.");
        }
    }
}
