package com.ecommerce.AuthenticationService.jwt;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Data
@ToString
public class JwtRequest {
    private String username;
    private String password;

}
