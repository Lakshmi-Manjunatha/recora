package com.recora.auth.controller;

import com.recora.auth.model.*;
import com.recora.auth.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterUserRequest registerUser) {
        String message = authService.registerUser(registerUser);
        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginUserResponse> loginUser(@Valid @RequestBody LoginUserRequest loginUserRequest,
                                                       HttpServletResponse httpResponse) {
        LoginUserResponse response = authService.loginUser(loginUserRequest, httpResponse);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refreshToken(@CookieValue("refresh_token") String refreshToken,
                                             HttpServletResponse response) {
        authService.refreshToken(refreshToken, response);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(value = "refresh_token", required = false)
                                       String refreshToken,
                                       HttpServletResponse response) {

        authService.logout(refreshToken, response);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
