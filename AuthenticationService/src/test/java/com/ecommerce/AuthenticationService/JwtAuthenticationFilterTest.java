package com.ecommerce.AuthenticationService;


import com.ecommerce.AuthenticationService.jwt.JwtAuthenticationFilter;
import com.ecommerce.AuthenticationService.jwt.JwtHelper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.Collections;

import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    @Mock
    private JwtHelper jwtHelper;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext(); // ✅ Clear context before each test
    }

    @Test
    void testDoFilterInternal_SkipForLoginAndRegister() throws Exception {
        when(request.getServletPath()).thenReturn("/auth/login");

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        verifyNoInteractions(jwtHelper, userDetailsService);
    }

    @Test
    void testDoFilterInternal_ValidToken() throws Exception {
        when(request.getServletPath()).thenReturn("/orders");
        when(request.getHeader("Authorization")).thenReturn("Bearer validToken");
        when(jwtHelper.getUsernameFromToken("validToken")).thenReturn("testUser");

        UserDetails userDetails = new User("testUser", "password", Collections.emptyList());
        when(userDetailsService.loadUserByUsername("testUser")).thenReturn(userDetails);
        when(jwtHelper.validateToken("validToken", userDetails)).thenReturn(true);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assert(SecurityContextHolder.getContext().getAuthentication() != null);
    }

    @Test
    void testDoFilterInternal_InvalidToken() throws Exception {
        when(request.getServletPath()).thenReturn("/orders");
        when(request.getHeader("Authorization")).thenReturn("Bearer invalidToken");
        when(jwtHelper.getUsernameFromToken("invalidToken")).thenThrow(new RuntimeException("Invalid token"));

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assert(SecurityContextHolder.getContext().getAuthentication() == null);
    }

    @Test
    void testDoFilterInternal_NoAuthorizationHeader() throws Exception {
        when(request.getServletPath()).thenReturn("/orders");
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assert(SecurityContextHolder.getContext().getAuthentication() == null);
    }
}

