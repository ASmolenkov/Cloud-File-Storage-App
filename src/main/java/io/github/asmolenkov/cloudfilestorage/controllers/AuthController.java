package io.github.asmolenkov.cloudfilestorage.controllers;

import io.github.asmolenkov.cloudfilestorage.dto.request.AuthorizationRequest;
import io.github.asmolenkov.cloudfilestorage.dto.request.RegisterRequest;
import io.github.asmolenkov.cloudfilestorage.dto.response.AuthResponse;
import io.github.asmolenkov.cloudfilestorage.security.SessionAuthenticator;
import io.github.asmolenkov.cloudfilestorage.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final SessionAuthenticator sessionAuthenticator;

    @PostMapping("/sign-up")
    public ResponseEntity<AuthResponse> signUp(@Valid @RequestBody RegisterRequest registerRequest,
                                               HttpServletRequest request, HttpServletResponse response) {
        AuthResponse authResponse = authService.singUp(registerRequest);
        sessionAuthenticator.authenticate(registerRequest.getUsername(), registerRequest.getPassword(), request,
                                          response);

        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<AuthResponse> signIn(@Valid @RequestBody AuthorizationRequest authorizationRequest,
                                               HttpServletRequest request, HttpServletResponse response) {
        sessionAuthenticator.authenticate(authorizationRequest.getUsername(), authorizationRequest.getPassword(),
                                          request, response);
        return ResponseEntity.ok().body(new AuthResponse(authorizationRequest.getUsername()));
    }

}
