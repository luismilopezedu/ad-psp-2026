package com.salesianostriana.dam.jwt.dto;

public record LoginRequest(
        String username,
        String password
) {
}
