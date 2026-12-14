package com.salesianostriana.dam.jwt.security;

import com.salesianostriana.dam.jwt.dto.LoginRequest;
import com.salesianostriana.dam.jwt.dto.LoginResponse;
import com.salesianostriana.dam.jwt.security.jwt.JwtAccessTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtAccessTokenService jwtAccessTokenService;

    public LoginResponse doLogin(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username(), loginRequest.password()
                )
        );

        // Aquí crearemos el token.
        String accessToken = jwtAccessTokenService.generateAccessToken(authentication);
        return new LoginResponse(accessToken);

    }



}
