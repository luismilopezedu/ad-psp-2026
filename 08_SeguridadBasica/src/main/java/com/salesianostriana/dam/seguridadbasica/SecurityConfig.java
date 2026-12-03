package com.salesianostriana.dam.seguridadbasica;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 1. Codificador de contraseñas mediante algoritmo BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        //return new BCryptPasswordEncoder();
        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    // 2. Definición del UserDetailsService con usuarios guardados en memoria
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails usuarioEstandar = User.builder()
                .username("juan")
                .password(passwordEncoder.encode("user123"))
                .roles("USER")
                .build();

        UserDetails usuarioAdmin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("USER", "ADMIN")
                .build();

        return new InMemoryUserDetailsManager(usuarioEstandar, usuarioAdmin);
    }

    // 3. Configuración de reglas de acceso y habilitación de HTTP Basic
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Desactivado para simplificar peticiones de prueba
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/publico/**").permitAll()          // Acceso libre
                        .requestMatchers("/usuario/**").hasRole("USER")       // Requiere rol USER o ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")        // Requiere exclusivamente rol ADMIN
                        .anyRequest().authenticated()                         // Cualquier otra ruta requiere estar autenticado
                )
                .httpBasic(Customizer.withDefaults());                    // Habilita autenticación HTTP Basic

        return http.build();
    }


}
