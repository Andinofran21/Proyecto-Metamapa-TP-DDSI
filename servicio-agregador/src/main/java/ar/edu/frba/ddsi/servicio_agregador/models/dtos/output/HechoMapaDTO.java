package ar.edu.frba.ddsi.servicio_agregador.models.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechoMapaDTO {
    private Long id;
    private String titulo;
    private String categoria;
    private Double latitud;
    private Double longitud;
}