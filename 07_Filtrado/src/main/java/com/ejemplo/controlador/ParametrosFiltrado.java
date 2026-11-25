package com.ejemplo.controlador;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ParametrosFiltrado {

        private String nombre;
        @Builder.Default
        private List<RangoFiltrado> rangos = new ArrayList<>();


}
