package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.LoginRequest;
import com.masterforge.dto.request.RegisterRequest;
import com.masterforge.dto.response.AuthResponse;
import com.masterforge.dto.response.UserResponse;
import com.masterforge.entity.User;
import com.masterforge.repository.UserRepository;
import com.masterforge.security.JwtTokenService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenService jwtTokenService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userRepository,
                passwordEncoder,
                authenticationManager,
                jwtTokenService);
    }

    @Test
    void registerStoresNormalizedAccountAndPasswordHash() {
        RegisterRequest request = new RegisterRequest(
                " Alex ", " Morgan ", "AlexMorgan", "Alex@Example.com", "example-password");
        when(userRepository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("alexmorgan")).thenReturn(false);
        when(passwordEncoder.encode("example-password")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtTokenService.createAccessToken(any(User.class))).thenReturn(authResponse());

        authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("Alex", savedUser.getName());
        assertEquals("Morgan", savedUser.getLastName());
        assertEquals("alexmorgan", savedUser.getUsername());
        assertEquals("alex@example.com", savedUser.getEmail());
        assertEquals("bcrypt-hash", savedUser.getPasswordHash());
    }

    @Test
    void loginAuthenticatesEmailAndReturnsAnAccessToken() {
        User user = new User("Alex", "Morgan", "alexmorgan", "alex@example.com", "bcrypt-hash");
        Authentication authentication = new UsernamePasswordAuthenticationToken("alex@example.com", null);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(jwtTokenService.createAccessToken(user)).thenReturn(authResponse());

        AuthResponse response = authService.login(new LoginRequest("Alex@Example.com", "example-password"));

        assertEquals("signed-access-token", response.accessToken());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    private static AuthResponse authResponse() {
        return new AuthResponse(
                "signed-access-token",
                "Bearer",
                900,
                new UserResponse(1L, "Alex", "Morgan", "alexmorgan", "alex@example.com", Instant.EPOCH));
    }
}
