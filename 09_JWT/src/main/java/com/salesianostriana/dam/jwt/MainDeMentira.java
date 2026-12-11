package com.salesianostriana.dam.jwt;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

@Component
public class MainDeMentira {

    @Autowired
    JwtProvider jwtProvider;

    @Autowired
    JwtValidator jwtValidator;

    @PostConstruct
    public void init() throws InterruptedException {
        SecretKey secretKey = JwtKeyManager.obtenerClaveSecreta();
        String token = jwtProvider
                .generarToken("admin", "admin", secretKey);
        System.out.println("token: " + token);
        Thread.sleep(2000);
        String resultado = jwtValidator
                .validateToken(token, secretKey)
                ? "Válido" : "No válido";
        System.out.println("resultado: " + resultado);
        String username = jwtValidator
                .getUsernameFromToken(token, secretKey);
        System.out.println("username: " + username);
    }

}
