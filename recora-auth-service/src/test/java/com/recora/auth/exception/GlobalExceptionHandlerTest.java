package com.recora.auth.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    private BindingResult bindingResult = null;
    private MethodArgumentNotValidException exception = null;

    @BeforeEach
    void setup() {
        exception = mock(MethodArgumentNotValidException.class);
        bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
    }

    @Test
    void shouldHandleSingleValidationError() {
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("registerUserRequest",
                        "email", "Invalid email address")
        ));

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertEquals(
                Map.of("email", "Invalid email address"),
                response.getBody());
    }

    @Test
    void shouldHandleMultipleValidationErrors() {

        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("registerUserRequest",
                        "name", "Name is required"),
                new FieldError("registerUserRequest",
                        "email", "Email is required"),
                new FieldError("registerUserRequest",
                        "password", "Password is required")
        ));

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertEquals(Map.of(
                "name", "Name is required",
                "email", "Email is required",
                "password", "Password is required"
        ), response.getBody());
    }
}
