

¡Hola! Es un placer guiarte paso a paso por los cimientos de **Spring Security**.

A continuación, exploraremos la arquitectura interna y los componentes esenciales que intervienen en la **autenticación** (quién eres) y el **control de acceso/autorización** (qué tienes permitido hacer). Posteriormente, construiremos una configuración práctica y funcional desde cero.

---

## 1. Arquitectura Básica de Spring Security

En aplicaciones Servlet, Spring Security se posiciona como una capa de **filtros HTTP** instalada delante de los servlets de la aplicación [4, 5].

```
[Cliente HTTP] 
      │
      ▼
[DelegatingFilterProxy]
      │
      ▼
[FilterChainProxy] ── delegación a ──► [SecurityFilterChain] 
                                              │
                                              ├── CsrfFilter
                                              ├── BasicAuthenticationFilter
                                              └── AuthorizationFilter
```

1. **DelegatingFilterProxy**: Es el puente que conecta el contenedor de Servlets de Java con el contexto de Spring, delegando el flujo de peticiones a un bean gestionado por Spring [6].
2. **FilterChainProxy**: Es el filtro especial de Spring Security que coordina una o más cadenas de filtros [6].
3. **SecurityFilterChain**: Contiene la lista ordenada de filtros de seguridad que se aplican a una petición según el patrón de la URL [6-8].

> Tienes más información en [https://docs.spring.io/spring-security/reference/servlet/architecture.html#servlet-filters-review](https://docs.spring.io/spring-security/reference/servlet/architecture.html#servlet-filters-review)

---

## 2. Componentes Clave de Autenticación y Control de Acceso

### A. Componentes de Autenticación
* **`SecurityContextHolder`**: Es el almacenamiento central donde Spring Security guarda los detalles del usuario autenticado actualmente en la petición [2, 9].
* **`SecurityContext`**: Obtenido desde el `SecurityContextHolder`, contiene el objeto `Authentication` [2, 10].
* **`Authentication`**: Representa tanto las credenciales proporcionadas para autenticarse como al usuario ya autenticado (contiene el *principal*, las credenciales y sus *autoridades/roles*) [2, 11].
* **`UserDetailsService`**: Interfaz encargada de recuperar los datos del usuario (como nombre, contraseña y permisos) desde un almacén de datos (memoria, base de datos, etc.) a partir del nombre de usuario [12-14].
* **`UserDetails`**: Objeto que encapsula la información del usuario retornada por el `UserDetailsService` [15, 16].
* **`AuthenticationManager`**: La API principal que procesa la autenticación [2, 17]. Su implementación estándar más común es **`ProviderManager`**, la cual delega la validación en uno o más **`AuthenticationProvider`** (como `DaoAuthenticationProvider`) 

### B. Componentes de Control de Acceso (Autorización)
* **`GrantedAuthority`**: Representa los permisos o roles individuales asignados al usuario (por ejemplo, `ROLE_USER` o `ROLE_ADMIN`) [2, 12, 21].
* **`AuthorizationFilter`**: Filtro situado al final de la cadena de seguridad que intercepta la petición HTTP y consulta si el usuario autenticado cumple con las reglas configuradas [22, 23].
* **`AuthorizationManager`**: Componente que toma la decisión final de otorgar o denegar el acceso a un recurso basándose en las autoridades del `Authentication` 

> Todos estos componentes se ven con mayor detalle en el curso de OW [Fundamentos de Spring Security](https://academia.openwebinars.net/portada/fundamentos-de-spring-security/)

---

## 3. Ejemplo Paso a Paso: Autenticación HTTP Basic con Usuarios en Memoria

A continuación, configuraremos un proyecto Spring Boot con autenticación **HTTP Basic** y dos usuarios en memoria con diferentes roles (`USER` y `ADMIN`) [26-29].

### Paso 1: Añadir la dependencia en `pom.xml`
Incluimos el starter de seguridad de Spring Boot [30]:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

---

### Paso 2: Crear la clase de configuración de seguridad (`SecurityConfig.java`)

Configuraremos un `PasswordEncoder` seguro (`BCryptPasswordEncoder`), definiremos un `InMemoryUserDetailsManager` con dos usuarios y estableceremos la `SecurityFilterChain` con HTTP Basic [26-28, 31, 32].

```java
package com.ejemplo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 1. Codificador de contraseñas mediante algoritmo BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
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
```

---

### Paso 3: Probar los endpoints

Si creas un controlador con los endpoints correspondientes, podrás verificar el comportamiento mediante peticiones HTTP (o comandos `curl`) [33-35]:

* **Ruta pública**:
  `GET http://localhost:8080/publico` ➔ **Respuesta 200 OK** (sin credenciales).
* **Ruta restringida para administradores con credenciales de usuario normal**:
  `GET http://localhost:8080/user` enviando `juan:user123` ➔ **Respuesta 200 OK** (Autenticado correctamente con rol `USER`).
* **Ruta restringida para administradores con credenciales de administrador**:
  `GET http://localhost:8080/admin` enviando `admin:admin123` ➔ **Respuesta 200 OK**. Si enviamos `juan:user123` ➔ **Respuesta 403 Forbidden**, autenticado correctamente pero sin privilegios suficientes.

