package com.example.thresholdalert.service;

import com.example.thresholdalert.dto.auth.AuthResponse;
import com.example.thresholdalert.dto.auth.LoginRequest;
import com.example.thresholdalert.dto.auth.RegisterRequest;
import com.example.thresholdalert.exception.ConflictException;
import com.example.thresholdalert.exception.ForbiddenException;
import com.example.thresholdalert.mapper.DtoMapper;
import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.enums.Role;
import com.example.thresholdalert.repository.UserRepository;
import com.example.thresholdalert.security.CustomUserDetailsService;
import com.example.thresholdalert.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final String adminRegistrationKey;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       CustomUserDetailsService userDetailsService,
                       JwtService jwtService,
                       @Value("${app.admin.registration-key}") String adminRegistrationKey) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.adminRegistrationKey = adminRegistrationKey == null ? "" : adminRegistrationKey;
    }

    public AuthResponse register(RegisterRequest request) {
        Role role = request.role() == null ? Role.OPERATOR : request.role();

        if (role == Role.ADMIN && !isValidAdminKey(request.adminKey())) {
            throw new ForbiddenException("Valid adminKey is required to register as ADMIN");
        }

        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                role
        );

        User saved;
        try {
            saved = userRepository.save(user);
        } catch (DuplicateKeyException ex) {
            throw new ConflictException("Email is already registered");
        }

        return createResponse(new CustomUserDetailsService.UserPrincipal(saved), saved);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return createResponse(new CustomUserDetailsService.UserPrincipal(user), user);
    }

    public AuthResponse refresh(String refreshToken) {
        try {
            String userId = jwtService.extractUserId(refreshToken);
            String email = jwtService.extractUsername(refreshToken);
            CustomUserDetailsService.UserPrincipal details = userId != null
                    ? userDetailsService.loadUserById(userId)
                    : userDetailsService.loadUserByUsername(email);

            if (!jwtService.isValid(refreshToken, details, "REFRESH")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
            }
            User user = userRepository.findById(details.getId())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            return createResponse(details, user);
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }
    }

    private boolean isValidAdminKey(String providedKey) {
        if (adminRegistrationKey.isBlank() || providedKey == null || providedKey.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                adminRegistrationKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8)
        );
    }

    private AuthResponse createResponse(CustomUserDetailsService.UserPrincipal principal, User user) {
        return new AuthResponse(
                jwtService.generateAccessToken(principal),
                jwtService.generateRefreshToken(principal),
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                DtoMapper.user(user)
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
