package com.observa.authservice.service;


import com.observa.authservice.dto.*;
import com.observa.authservice.model.*;
import com.observa.authservice.repository.*;
import com.observa.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    // REGISTER

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getEmail());

        // Check email exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Create or get organization
        Organization organization = createOrganization(
                request.getOrganizationName()
        );

        // Create user
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .status(UserStatus.ACTIVE)
                .organization(organization)
                .emailVerified(true)
                .build();

        userRepository.save(user);
        log.info("User created: {}", user.getEmail());

        // Generate tokens
        return generateAuthResponse(user);
    }

    // LOGIN

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt: {}", request.getEmail());

        // Authenticate
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Get user
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Check status
        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new RuntimeException("Account suspended");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        log.info("User logged in: {}", user.getEmail());

        // Generate tokens
        return generateAuthResponse(user);
    }

    // REFRESH TOKEN

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository
                .findByToken(refreshToken)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        if (token.isRevoked() || token.isExpired()) {
            throw new RuntimeException("Refresh token expired");
        }

        User user = token.getUser();
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getEmail());

        // Generate new access token
        Map<String, Object> claims = buildClaims(user);
        String newAccessToken =
                jwtService.generateToken(userDetails, claims);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .user(buildUserDto(user))
                .build();
    }

    // LOGOUT

    @Transactional
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        refreshTokenRepository.revokeAllUserTokens(user);
        log.info("User logged out: {}", email);
    }

    // PRIVATE HELPERS

    private Organization createOrganization(String name) {
        String slug = name.toLowerCase()
                .replaceAll("\\s+", "-")
                .replaceAll("[^a-z0-9-]", "");

        // Make slug unique
        if (organizationRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 4);
        }

        Organization org = Organization.builder()
                .name(name)
                .slug(slug)
                .status(OrganizationStatus.ACTIVE)
                .maxUsers(50)
                .maxServers(100)
                .build();

        return organizationRepository.save(org);
    }

    private AuthResponse generateAuthResponse(User user) {
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getEmail());

        Map<String, Object> claims = buildClaims(user);

        String accessToken =
                jwtService.generateToken(userDetails, claims);
        String refreshToken =
                jwtService.generateRefreshToken(userDetails);

        // Save refresh token
        RefreshToken token = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();

        refreshTokenRepository.save(token);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .user(buildUserDto(user))
                .build();
    }

    private Map<String, Object> buildClaims(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("userId", user.getId().toString());
        claims.put("orgId", user.getOrganization() != null ?
                user.getOrganization().getId().toString() : null);
        claims.put("firstName", user.getFirstName());
        return claims;
    }

    private AuthResponse.UserDto buildUserDto(User user) {
        return AuthResponse.UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .organizationName(user.getOrganization() != null ?
                        user.getOrganization().getName() : null)
                .organizationId(user.getOrganization() != null ?
                        user.getOrganization().getId().toString() : null)
                .build();
    }
}
