package com.masterforge.controller;

import com.masterforge.dto.request.LoginRequest;
import com.masterforge.dto.request.RegisterRequest;
import com.masterforge.dto.response.AuthResponse;
import com.masterforge.dto.response.UserResponse;
import com.masterforge.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, sign in, and retrieve the current user.")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a user", description = "Creates an account and returns a bearer access token.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Account created; bearer access token returned."),
        @ApiResponse(responseCode = "400", description = "Request fields failed validation."),
        @ApiResponse(responseCode = "409", description = "Email or username is already registered.")
    })
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Log in", description = "Checks the email and password and returns a bearer access token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Credentials accepted; bearer access token returned."),
        @ApiResponse(responseCode = "400", description = "Request fields failed validation."),
        @ApiResponse(responseCode = "401", description = "Email or password is incorrect.")
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get the current user", description = "Returns the profile for the user in the access token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Current user profile."),
        @ApiResponse(responseCode = "401", description = "Missing or invalid bearer access token.")
    })
    public UserResponse currentUser(Authentication authentication) {
        return authService.currentUser(authentication.getName());
    }
}
