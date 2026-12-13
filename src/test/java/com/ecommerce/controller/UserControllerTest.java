package com.ecommerce.controller;

import com.ecommerce.service.JwtService;
import com.ecommerce.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;



    @Test
    void registerUser_shouldReturnCreated_whenRegistrationIsSuccessful() throws Exception {
        // Arrange
        when(userService.registerUser(any())).thenReturn("User Registered Successfully");

        // Act & Assert
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "name": "Suvathi",
                                "email": "test@gmail.com",
                                "password": "password123"
                            }
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().string("User Registered Successfully"));
        verify(userService).registerUser(any());
    }


    @Test
    void loginUser_shouldReturnOk_whenCredentialsAreValid() throws Exception {

        // Arrange
        when(userService.loginUser(any()))
                .thenReturn("sample-jwt-token");

        // Act & Assert
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "test@gmail.com",
                                "password": "password123"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(content().string("sample-jwt-token"));

        verify(userService).loginUser(any());
    }

}
