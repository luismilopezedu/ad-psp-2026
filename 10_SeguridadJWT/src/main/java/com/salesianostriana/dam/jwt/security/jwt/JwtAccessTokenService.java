package com.salesianostriana.dam.jwt.security.jwt;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Log
@Service
public class JwtAccessTokenService {

    public static final String TOKEN_TYPE = "JWT";
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    // Authorization: Bearer xxx.yyyyyyy.zzzz

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access.duration}")
    private Long jwtLifeInMinutes;


    private JwtParser jwtParser;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {

        secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());

        jwtParser = Jwts.parser()
                .verifyWith(secretKey)
                .build();

        log.info("Duración: %d".formatted(jwtLifeInMinutes*60));

    }

    public String generateAccessToken(Authentication authentication) {
        UserDetails user = (UserDetails) authentication.getPrincipal();
        String username = user.getUsername();
        String role = List.of(user.getAuthorities())
                            .get(0).toString();

        return Jwts.builder()
                        .header()
                        .add("type", TOKEN_TYPE)
                        .and()
                        .subject(username)
                        .claim("role", role)
                        .issuedAt(new Date())
                        .expiration(Date.from(Instant.now()
                                .plusSeconds(jwtLifeInMinutes*60)))
                        .signWith(secretKey)
                        .compact();

    }

    public boolean validateToken(String token) {

        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException ex) {
            System.err.println(ex.getMessage());
            return false;
        }

    }

    public String getUsernameFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    //.getBody()
                    .getPayload()
                    .getSubject();

        } catch (JwtException ex) {
            System.err.println(ex.getMessage());
            throw ex;
        }
    }


}
