package com.litanocg.digitalcourse.security.utils;


import com.litanocg.digitalcourse.security.model.UserPrincipal;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    private final String secret;
    private final Duration emailTtl;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.email-ttl:PT24H}") Duration emailTtl
    ) {
        this.secret = secret;
        this.emailTtl = emailTtl;
    }


    public String generateToken(UserPrincipal user) {
        return Jwts.builder()
                .subject(user.getId())
                //.claim("email", user.getEmail())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret)))
                .compact();
    }

    public String generateEmailToken(Long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(emailTtl)))
                .signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret)))
                .compact();
    }

    /** Valida firma y expira del token de email y devuelve el subject (userId). */
    public Long parseEmailSubject(String token) {
        return Long.valueOf(
                Jwts.parser()
                        .verifyWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret)))
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .getSubject()
        );
    }
}


