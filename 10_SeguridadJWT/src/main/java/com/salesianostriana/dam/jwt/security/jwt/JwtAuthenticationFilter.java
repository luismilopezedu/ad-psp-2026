package com.salesianostriana.dam.jwt.security.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtAccessTokenService jwtAccessTokenService;
    private final UserDetailsService userDetailsService;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver exceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        /*
            TAREAS DEL FILTRO
            - Extraer el token del encabezado
            - Validarlo
            - Extraer los claims, entre ellos el sub
            - Obtener el usuario a partir del sub
            - Guardarlo en el contexto de seguridad

         */
        // - Extraer el token del encabezado
        String token = getJwtAccessTokenFromRequest(request);
        // Validarlo

        try {

            if (StringUtils.hasText(token)
                    && jwtAccessTokenService.validateToken(token)) {

                // Extraer los claims, entre ellos el sub
                String username = jwtAccessTokenService.getUsernameFromToken(token);

                // Obtener el usuario a partir del sub
                UserDetails user = userDetailsService.loadUserByUsername(username);

                // Guardarlo en el contexto de seguridad
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                user.getAuthorities());
                // ¿Para qué sirve esta línea de código?
                authentication.setDetails(new WebAuthenticationDetails(request));

                // Por último, guardamos al usuario autenticado en el contexto de seguridad
                SecurityContextHolder.getContext().setAuthentication(authentication);


            }


            filterChain.doFilter(request, response);

        } catch (JwtException ex) {
            //throw ex;
            exceptionResolver.resolveException(request, response, null, ex);
        }


    }

    private String getJwtAccessTokenFromRequest(HttpServletRequest request) {
        // Authorization: Bearer eyJ0eXBlIjoiSldUIawiYWxnIjoiSFMyNTYifQ.eyJzdWIiOiJqdWFuIiwicm9sZSI6IltST0xFX1VTRVJdIiwiaWF0IjoxNzk3MjUwNDA4LCJleHAiOjE3OTczMzY4MDh9.Tf0kZpHIuiq9G80kSdT1nwE5197fM6vV3p4ghcZQaSw
        String bearerToken = request.getHeader(JwtAccessTokenService.TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken)
                && bearerToken.startsWith(JwtAccessTokenService.TOKEN_PREFIX)) {
            return bearerToken.substring(JwtAccessTokenService.TOKEN_PREFIX.length());
            // Si va bien, estamos devolviendo => eyJ0eXBlIjoiSldUIawiYWxnIjoiSFMyNTYifQ.eyJzdWIiOiJqdWFuIiwicm9sZSI6IltST0xFX1VTRVJdIiwiaWF0IjoxNzk3MjUwNDA4LCJleHAiOjE3OTczMzY4MDh9.Tf0kZpHIuiq9G80kSdT1nwE5197fM6vV3p4ghcZQaSw
        }
        return null;
    }


}
