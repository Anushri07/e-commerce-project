package com.ecommerce.AuthenticationService;


import com.ecommerce.AuthenticationService.entity.User;
import com.ecommerce.AuthenticationService.exception.UserAlreadyExistsException;
import com.ecommerce.AuthenticationService.repository.UserRepository;
import com.ecommerce.AuthenticationService.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;



    @Test
    void testRegister_Success() throws Exception, UserAlreadyExistsException {
        String username = "testUser";
        String password = "password123";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setUsername(username);
        savedUser.setPassword("encodedPassword");
        savedUser.setRole("ROLE_USER");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.register(username, password);

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        assertEquals("encodedPassword", result.getPassword());
        assertEquals("ROLE_USER", result.getRole());
    }



    @Test
    void testRegister_UserAlreadyExists() {
        // Arrange
        String username = "existingUser";
        String password = "password123";

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User()));

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(username, password));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegister_InvalidInput() {
        // Arrange
        String username = "";
        String password = "";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.register(username, password));
        verify(userRepository, never()).save(any(User.class));
    }
}

