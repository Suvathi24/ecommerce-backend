package com.ecommerce.service;

import com.ecommerce.dto.LoginRequestDTO;
import com.ecommerce.dto.RegisterRequestDTO;
import com.ecommerce.entity.User;
import com.ecommerce.exception.DuplicateEmailException;
import com.ecommerce.exception.InvalidCredentialsException;
import com.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {
    private static final Logger logger=LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
    }

    public String registerUser(RegisterRequestDTO request) {
        logger.info("User Registration Started");
        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration failed: Email already exists");
            throw new DuplicateEmailException("Email already registered");
        }
        User user=new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");
        userRepository.save(user);
        logger.info("User registered successfully");
        return "User Registered Successfully";
    }

    public String loginUser(LoginRequestDTO request) {
        logger.info("User login started");
        User user=userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    logger.warn("Login failed: User not found");
                    return new InvalidCredentialsException("Invalid Username or Password");
                });
        boolean passwordMatches=passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!passwordMatches) {
            logger.warn("Login failed: Invalid password");
            throw new InvalidCredentialsException("Invalid Username or Password");
        }
        String token = jwtService.generateToken(user);
        logger.info("User login successful");
        return token;
    }
}
