package com.retailinventory.service;

import com.retailinventory.dto.auth.AuthResponse;
import com.retailinventory.dto.auth.LoginRequest;
import com.retailinventory.entity.enums.Role;
import com.retailinventory.repository.PasswordResetTokenRepository;
import com.retailinventory.repository.UserRepository;
import com.retailinventory.security.CustomUserDetails;
import com.retailinventory.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordResetTokenRepository,
                passwordEncoder,
                jwtUtil,
                authenticationManager
        );
    }

    @Test
    void loginUsesCustomUserDetailsWithoutDuplicateUserLookup() {
        LoginRequest req = new LoginRequest();
        req.setEmail("  Admin@RetailHub.Local ");
        req.setPassword("secret123");

        CustomUserDetails principal = new CustomUserDetails(
                1L,
                "System Admin",
                "admin@retailhub.local",
                "$2a$10$hash",
                Role.ADMIN,
                true
        );
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(jwtUtil.generateToken("admin@retailhub.local", "ADMIN")).thenReturn("jwt-token-value");

        AuthResponse response = authService.login(req);

        assertEquals("jwt-token-value", response.getToken());
        assertEquals("admin@retailhub.local", response.getEmail());
        assertEquals("System Admin", response.getName());
        assertEquals("ADMIN", response.getRole());

        // Ensure no redundant second DB lookup occurs after authenticationManager succeeds
        verify(userRepository, never()).findByEmail(any());
    }

    @Test
    void loginPropagatesBadCredentials() {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@example.com");
        req.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThrows(BadCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void loginPropagatesDisabledAccount() {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@example.com");
        req.setPassword("secret123");

        when(authenticationManager.authenticate(any())).thenThrow(new DisabledException("disabled"));

        assertThrows(DisabledException.class, () -> authService.login(req));
    }
}
