package com.recora.auth.controller;

import com.recora.auth.model.LoginUserRequest;
import com.recora.auth.model.RegisterUserRequest;
import com.recora.auth.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @MockitoBean
    private AuthService authService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private static final String BASE_URL = "/api/v1/auth";


    @Nested
    @DisplayName("Register API")
    class RegisterApiTests {

        @ParameterizedTest
        @CsvSource({"name, emailexample.com, password12345678, email, invalid email address",
                ", email@example.com, password12345678, name,  Name is required",
                "name, , password12345678, email, Email is required",
                "name, email@example.com, , password, password is required"
        })
        void userRegisterValidationFailureTest(String name, String email, String password,
                                               String errorField, String errorMessage) throws Exception {

            RegisterUserRequest request =
                    new RegisterUserRequest(name, email, password);

            callRegisterApiAndVerifyErrorMessage(errorField, errorMessage, request);

            verifyNoInteractions(authService);
        }

        @ParameterizedTest
        @ValueSource(ints = {14, 129})
        void userRegisterShouldRejectInvalidPasswordLength(int passwordLength)
                throws Exception {

            RegisterUserRequest request = new RegisterUserRequest(
                    "Test User",
                    "test@example.com",
                    "a".repeat(passwordLength));

            callRegisterApiAndVerifyErrorMessage("password",
                    "Password must be between 15 and 128 characters", request
            );

            verifyNoInteractions(authService);
        }

        @Test
        void userRegisterValidationSuccessTest() throws Exception {
            RegisterUserRequest request =
                    new RegisterUserRequest("name", "email@example.com", "password12345678");

            mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }
    }

    @Nested
    @DisplayName("Login API")
    class LoginApiTests {
        @ParameterizedTest
        @CsvSource({"emailexample.com, password12345678, email, invalid email address",
                " , password12345678, email, Email is required",
                "email@example.com, , password, password is required"
        })
        void loginAuthValidationFailureTest(String email, String password,
                                            String errorField, String errorMessage) throws Exception {
            LoginUserRequest request =
                    new LoginUserRequest(email, password);
            callLoginApiAndVerifyErrorMessage(errorField, errorMessage, request);

            verifyNoInteractions(authService);
        }

        @Test
        void loginShouldRejectInvalidPasswordLength() throws Exception {

            LoginUserRequest request =
                    new LoginUserRequest("email@example.com", "a".repeat(129));

            callLoginApiAndVerifyErrorMessage("password", "Password is too long", request);

            verifyNoInteractions(authService);
        }

        @Test
        void loginAuthValidationSuccessTest() throws Exception {

            LoginUserRequest request =
                    new LoginUserRequest("email@example.com", "password12345678");

            mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Logout API")
    class LogoutApiTests {
        @Test
        @DisplayName("Should reject request without refresh token cookie")
        void refreshTokenMissingCookieTest() throws Exception {

            mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/refresh"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }
    }


    private void callLoginApiAndVerifyErrorMessage(String errorField, String errorMessage,
                                                   LoginUserRequest request)
            throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$." + errorField).value(errorMessage));
    }


    private void callRegisterApiAndVerifyErrorMessage(String errorField, String errorMessage,
                                                      RegisterUserRequest request)
            throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$." + errorField).value(errorMessage));
    }



  /*

    @ParameterizedTest
    void logoutAuthValidationFailureTest() {

    }

    @Test
    void logoutAuthValidationSuccessTest() {

    }

    @ParameterizedTest
    void refreshTokenValidationFailureTest() {

    }

    @Test
    void refreshTokenValidationSuccessTest() {

    }*/


}
