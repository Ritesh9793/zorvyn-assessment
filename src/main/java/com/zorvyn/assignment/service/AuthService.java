package com.zorvyn.assignment.service;

import com.zorvyn.assignment.dto.request.LoginRequest;
import com.zorvyn.assignment.dto.response.AuthTokenResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AuthTokenService authTokenService;
    private final UserService userService;

    public AuthService(AuthenticationManager authenticationManager, AuthTokenService authTokenService, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.authTokenService = authTokenService;
        this.userService = userService;
    }

    public AuthTokenResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (Exception exception) {
            throw new BadCredentialsException("Invalid username or password");
        }

        AuthTokenService.TokenDetails tokenDetails = authTokenService.issueToken(request.username());
        return new AuthTokenResponse(
                tokenDetails.accessToken(),
                "Bearer",
                tokenDetails.expiresAt(),
                userService.getUserByUsername(request.username())
        );
    }
}
