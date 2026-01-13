package com.ecommerce.ApiGateway.components;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;





@Component
public class JwtUtil {

    // SAME secret as Auth Service
    public static final String SECRET = "afafasfafafasfasfasfafacasdasfasxASFACASDFACASDFASFASFDAFASFASDAADSCSDFADCVSGCFVADXCcadwavfsfarvf";

    public void validateToken(final String token) {
        Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token); // throws exception if invalid
    }

    private Key getSignKey() {
        byte[] keyBytes = SECRET.getBytes(); // or use Base64 decode if encoded
        return Keys.hmacShaKeyFor(keyBytes);
    }
}



