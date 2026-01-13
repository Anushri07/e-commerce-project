package com.ecommerce.AuthenticationService;


import com.ecommerce.AuthenticationService.jwt.JwtHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JwtHelperTest {

    private JwtHelper jwtHelper;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtHelper = new JwtHelper();
        userDetails = new User("testUser", "password", Collections.emptyList());
    }

    @Test
    void testGenerateToken_ShouldReturnValidToken() {
        String token = jwtHelper.generateToken(userDetails);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testGetUsernameFromToken_ShouldReturnCorrectUsername() {
        String token = jwtHelper.generateToken(userDetails);
        String username = jwtHelper.getUsernameFromToken(token);
        assertEquals("testUser", username);
    }

    @Test
    void testValidateToken_ShouldReturnTrueForValidToken() {
        String token = jwtHelper.generateToken(userDetails);
        assertTrue(jwtHelper.validateToken(token, userDetails));
    }

    @Test
    void testValidateToken_ShouldReturnFalseForWrongUser() {
        String token = jwtHelper.generateToken(userDetails);
        UserDetails wrongUser = new User("wrongUser", "password", Collections.emptyList());
        assertFalse(jwtHelper.validateToken(token, wrongUser));
    }

    @Test
    void testTokenExpiration_ShouldBeFalseForNewToken() {
        String token = jwtHelper.generateToken(userDetails);
        assertFalse(jwtHelper.getExpirationDateFromToken(token).before(new java.util.Date()));
    }
}

