package com.salesianostriana.dam.jwt;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

@Component
public class JwtValidator {

    public boolean validateToken(String token, SecretKey secretKey) {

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

    public String getUsernameFromToken(String token, SecretKey secretKey) {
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
