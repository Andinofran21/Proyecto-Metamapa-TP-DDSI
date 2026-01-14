package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas;

import lombok.Data;

@Data
public class EstadisticaCategoriaDTO {
    private String categoria;
    private String provincia;
    private Long cantidad_hechos_provincia;
    private Integer hora;
    private Long cantidad_hechos_hora;
}
