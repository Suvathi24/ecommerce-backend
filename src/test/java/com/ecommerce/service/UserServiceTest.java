package com.ecommerce.service;


import com.ecommerce.dto.LoginRequestDTO;
import com.ecommerce.dto.RegisterRequestDTO;
import com.ecommerce.entity.User;
import com.ecommerce.exception.DuplicateEmailException;
import com.ecommerce.exception.InvalidCredentialsException;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_registersUserSuccessfully() {

        // Arrange
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setName("Suvathi");
        request.setEmail("suvathi@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("suvathi@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        // Act
        String result = userService.registerUser(request);

        // Assert
        assertEquals("User Registered Successfully", result);

        // Verify
        verify(userRepository).existsByEmail("suvathi@gmail.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_throwsExceptionWhenEmailAlreadyExists() {

        // Arrange
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setName("Suvathi");
        request.setEmail("suvathi@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("suvathi@gmail.com"))
                .thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateEmailException.class, () -> {
            userService.registerUser(request);
        });

        // Verify
        verify(userRepository).existsByEmail("suvathi@gmail.com");

        verify(passwordEncoder, never()).encode(anyString());

        verify(userRepository, never()).save(any(User.class));
    }


    @Test
    void loginUser_shouldReturnToken_whenCredentialsAreValid() {

        // Arrange
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("test@gmail.com");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setEmail("test@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole("ROLE_USER");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("sample-jwt-token");

        // Act
        String result = userService.loginUser(request);

        // Assert
        assertEquals("sample-jwt-token", result);

        verify(userRepository).findByEmail("test@gmail.com");
        verify(passwordEncoder).matches("password123", "encodedPassword");
        verify(jwtService).generateToken(user);
    }


    @Test
    void loginUser_shouldThrowException_whenEmailDoesNotExist() {

        // Arrange
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("unknown@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(request)
        );

        assertEquals("Invalid Username or Password", exception.getMessage());

        verify(userRepository).findByEmail("unknown@gmail.com");

        verify(passwordEncoder, never()).matches(anyString(), anyString());

        verify(jwtService, never()).generateToken(any(User.class));
    }


    @Test
    void loginUser_shouldThrowException_whenPasswordIsIncorrect() {

        // Arrange
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("test@gmail.com");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setId(1L);
        user.setEmail("test@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole("ROLE_USER");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "encodedPassword"))
                .thenReturn(false);

        // Act & Assert
        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(request)
        );

        assertEquals("Invalid Username or Password", exception.getMessage());

        verify(userRepository).findByEmail("test@gmail.com");

        verify(passwordEncoder).matches("wrongPassword", "encodedPassword");

        verify(jwtService, never()).generateToken(any(User.class));
    }



}
