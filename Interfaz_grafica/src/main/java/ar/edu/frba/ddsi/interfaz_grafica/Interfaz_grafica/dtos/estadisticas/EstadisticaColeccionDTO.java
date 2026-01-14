package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas;

import lombok.Data;

@Data
public class EstadisticaColeccionDTO {
    private Long id_coleccion;
    private String titulo_coleccion;
    private Long cantidad_hechos;
    private String provincia;
}