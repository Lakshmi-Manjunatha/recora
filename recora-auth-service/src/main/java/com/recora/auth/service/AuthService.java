package com.recora.auth.service;

import com.recora.auth.model.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public String registerUser(RegisterUserRequest registerUser) {
        return null;
    }

    public LoginUserResponse loginUser(LoginUserRequest loginUser, HttpServletResponse httpresponse) {
        return null;
    }

    public String logout(String userId, HttpServletResponse response) {
        return userId;
    }

    public void refreshToken(String refreshToken, HttpServletResponse response) {
    }
}
