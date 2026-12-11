package com.salesianostriana.dam.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtProvider {

    public String generarToken(String username,
                               String rol,
                               SecretKey claveSecreta) {
        return Jwts.builder()
                .subject(username)
                .claim("role", rol)
                //.id(UUID.randomUUID().toString()) ID token, no de user
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(5)))
                .signWith(claveSecreta)
                .compact();



    }

}
