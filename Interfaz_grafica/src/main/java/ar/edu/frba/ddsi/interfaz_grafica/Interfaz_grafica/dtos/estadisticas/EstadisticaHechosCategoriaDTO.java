package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas;

import lombok.Data;

@Data
public class EstadisticaHechosCategoriaDTO {
    private String categoria;
    private Long cantidadHechos;
}
