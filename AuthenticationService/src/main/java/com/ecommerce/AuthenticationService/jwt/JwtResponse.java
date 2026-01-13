package com.ecommerce.AuthenticationService.jwt;

import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class JwtResponse {
    private String token;
    private String username;
    private String roles;
    private String expiresIn;
    private String message;

}
