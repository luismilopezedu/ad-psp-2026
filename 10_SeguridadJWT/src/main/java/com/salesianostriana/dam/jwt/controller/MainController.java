package com.salesianostriana.dam.jwt.controller;

import com.salesianostriana.dam.jwt.model.Producto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/producto")
public class MainController {


    @GetMapping
    public List<Producto> getAll() {
        return List.of(Producto.builder()
                        .id(1L)
                        .nombre("Bocata de jamón")
                .build());
    }

}
