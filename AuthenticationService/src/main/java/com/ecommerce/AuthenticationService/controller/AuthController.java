package com.ecommerce.AuthenticationService.controller;

import com.ecommerce.AuthenticationService.exception.UserAlreadyExistsException;
import com.ecommerce.AuthenticationService.jwt.JwtHelper;
import com.ecommerce.AuthenticationService.jwt.JwtRequest;
import com.ecommerce.AuthenticationService.jwt.JwtResponse;
import com.ecommerce.AuthenticationService.jwt.RegisterRequest;
import com.ecommerce.AuthenticationService.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtHelper jwtHelper;

    @GetMapping("/secure")
    public ResponseEntity<String> secureEndpoint() {
        return ResponseEntity.ok("You have accessed a protected endpoint!");
    }


    // ✅ Register a new user
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) throws UserAlreadyExistsException {
        String result = String.valueOf(userService.register(request.getUsername(), request.getPassword()));
        return ResponseEntity.ok(result);
    }

    // ✅ Login and generate JWT token
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
        try {
            // Authenticate user
            doAuthenticate(request.getUsername(), request.getPassword());

            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());

            // Generate JWT token
            String token = jwtHelper.generateToken(userDetails);

            // Build response
            JwtResponse response = JwtResponse.builder()
                    .token(token)
                    .username(userDetails.getUsername())
                    .roles(userDetails.getAuthorities().toString())
                    .expiresIn(jwtHelper.getExpirationInSeconds())
                    .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(JwtResponse.builder()
                            .token(null)
                            .username(null)
                            .message("Invalid credentials")
                            .build());
        }
    }

    private void doAuthenticate(String username, String password) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, password);
        authenticationManager.authenticate(authentication);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public String exceptionHandler() {
        return "Credentials Invalid !!";
    }
}
