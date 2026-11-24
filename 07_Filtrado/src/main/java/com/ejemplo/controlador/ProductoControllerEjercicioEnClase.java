package com.ejemplo.controlador;

import com.ejemplo.modelo.Producto;
import lombok.extern.java.Log;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Log
@RestController
@Validated
@RequestMapping("/api/v2/productos")
public class ProductoControllerEjercicioEnClase {


    @GetMapping("/todojunto")
    public List<Producto> listarv1(
            @RequestParam(name = "query", required = false) String q
    ) {
        //nombre:perfum,precio:25::50,,50::100

        String[] pares = q.split("(?<!,),(?!,)");

        for (String par : pares) {
            // 2. Dividir solo por el primer ':', preservando los '::' del valor
            String[] claveValor = par.split(":", 2);
            if (claveValor.length != 2) {
                throw new IllegalArgumentException("Formato clave:valor inválido en: " + par);
            }

            String clave = claveValor[0].trim().toLowerCase();
            String valor = claveValor[1].trim();

            if (clave.equalsIgnoreCase("precio")) {
                Arrays.stream(valor.split(",,"))
                        .map(rangoStr -> {
                            String[] limites = rangoStr.split("::", -1);
                            if (limites.length != 2) {
                                throw new IllegalArgumentException("Rango de precio inválido: " + rangoStr);
                            }

                            try {
                                BigDecimal min = StringUtils.hasText(limites[0]) ? new BigDecimal(limites[0].trim()) : null;
                                BigDecimal max = StringUtils.hasText(limites[1]) ? new BigDecimal(limites[1].trim()) : null;
                                log.info("Limites min: " + min + " max: " + max);
                                return List.of(min,max);
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("Valores numéricos inválidos en el rango: " + rangoStr, e);
                            }
                        })
                        .toList();
            }


            /*switch (clave) {


                case "nombre" -> nombre = valor;
                case "precio" -> rangosPrecio = parsearRangosPrecio(valor);
                default -> throw new IllegalArgumentException("Parámetro de filtrado no soportado: " + clave);
            }*/

            log.info("%s: %s".formatted(clave, valor));
        }


        return List.of();
    }

    @GetMapping("/todoseparado")
    public List<Producto> listarv2(
            @RequestParam MultiValueMap<String, String> queryParams
    ){
        ParametrosFiltrado parametrosFiltrado = new ParametrosFiltrado();

        queryParams.forEach((key, values) -> {

            if (key.equalsIgnoreCase("nombre")) {
                parametrosFiltrado.setNombre(values.get(0));
            }

            // Cómo construir los rangos buscando los minX y maxX



        });
        return List.of();
    }


}
