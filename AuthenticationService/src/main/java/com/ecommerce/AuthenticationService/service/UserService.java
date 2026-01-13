package com.ecommerce.AuthenticationService.service;

import com.ecommerce.AuthenticationService.entity.User;
import com.ecommerce.AuthenticationService.exception.AuthenticationException;
import com.ecommerce.AuthenticationService.exception.UserAlreadyExistsException;
import com.ecommerce.AuthenticationService.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ✅ Register User
    public User register(String username, String password) throws UserAlreadyExistsException {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("Username already exists");
        }
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be empty");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // BCrypt hashing
        user.setRole("ROLE_USER");
        return userRepository.save(user);
    }
}