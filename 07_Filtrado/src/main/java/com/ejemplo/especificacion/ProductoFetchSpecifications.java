package com.ejemplo.especificacion;

import com.ejemplo.modelo.Producto;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.util.ArrayList;
import java.util.List;

public class ProductoFetchSpecifications {

    // Carga la asociación @ManyToOne "categoria"
    public static PredicateSpecification<Producto> fetchCategoria() {
        return (from, builder) -> {
            from.fetch("categoria", JoinType.LEFT);
            return null; // Devuelve null para no añadir ninguna restricción al WHERE
        };
    }


    public static PredicateSpecification<Producto> fetchCombinado(List<String> include) {

        List<PredicateSpecification<Producto>> especificacionesFetch = new ArrayList<>();

        if (include == null) {
            return null;
        }

        if (include.contains("categoria")) {
            especificacionesFetch.add(fetchCategoria());
        }

        if (include.contains("otracosa")) {
            //especificacionesFetch.add(fetchOtraCosa());
        }

        return PredicateSpecification.allOf(especificacionesFetch.toArray(new PredicateSpecification[0]));

    }


}
