package com.salesianostriana.dam.seguridadbasica;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controlador {

    @GetMapping("/user")
    public String user() {
        return "Hola user";
    }

    @GetMapping("/admin")
    public String admin() {
        return "Hola admin";
    }

    @GetMapping("/publico")
    public String publico() {
        return "Hola mundo";
    }




}
