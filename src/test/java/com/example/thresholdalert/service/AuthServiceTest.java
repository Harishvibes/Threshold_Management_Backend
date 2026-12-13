package com.example.thresholdalert.service;

import com.example.thresholdalert.dto.auth.AuthResponse;
import com.example.thresholdalert.dto.auth.RegisterRequest;
import com.example.thresholdalert.exception.ConflictException;
import com.example.thresholdalert.exception.ForbiddenException;
import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.enums.Role;
import com.example.thresholdalert.repository.UserRepository;
import com.example.thresholdalert.security.CustomUserDetailsService;
import com.example.thresholdalert.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    private CustomUserDetailsService userDetailsService;
    private JwtService jwtService;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userDetailsService = new CustomUserDetailsService(userRepository);
        jwtService = new JwtService(
                "bXktZGV2ZWxvcG1lbnQtc2VjcmV0LWtleS0zMi1ieXRlcy1sb25nIQ==",
                900000L,
                604800000L
        );
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                authenticationManager,
                userDetailsService,
                jwtService,
                "secret-admin-key"
        );
    }

    @Test
    void registerDefaultsToOperatorWhenRoleOmitted() {
        when(userRepository.existsByEmail("ravi@alertsystem.test")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("665f1a2b3c4d5e6f70000002");
            return u;
        });

        AuthResponse res = authService.register(new RegisterRequest(
                "Ravi Kumar", "Ravi@AlertSystem.test", "Ravi@12345", null, null));

        assertEquals(Role.OPERATOR, res.user().role());
        assertEquals("ravi@alertsystem.test", res.user().email());
        assertNotNull(res.accessToken());
        assertNotNull(res.refreshToken());
    }

    @Test
    void registerAsAdminRequiresMatchingAdminKey() {
        var req = new RegisterRequest("Fake Admin", "fake@alertsystem.test", "Admin@12345", Role.ADMIN, "wrong-key");
        assertThrows(ForbiddenException.class, () -> authService.register(req));
        verifyNoInteractions(userRepository);
    }

    @Test
    void registerAsAdminSucceedsWithMatchingAdminKey() {
        when(userRepository.existsByEmail("priya@alertsystem.test")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("665f1a2b3c4d5e6f70000001");
            return u;
        });

        AuthResponse res = authService.register(new RegisterRequest(
                "Priya Sharma", "priya@alertsystem.test", "Priya@12345", Role.ADMIN, "secret-admin-key"));

        assertEquals(Role.ADMIN, res.user().role());
    }

    @Test
    void registerDuplicateEmailThrowsConflict() {
        when(userRepository.existsByEmail("ravi@alertsystem.test")).thenReturn(true);
        var req = new RegisterRequest("Ravi", "ravi@alertsystem.test", "Ravi@12345", Role.OPERATOR, null);
        assertThrows(ConflictException.class, () -> authService.register(req));
    }
}
