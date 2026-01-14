package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechoMapaDTO {
    private Long id;
    private Double latitud;
    private Double longitud;
    private String titulo;
    private String categoria;
}