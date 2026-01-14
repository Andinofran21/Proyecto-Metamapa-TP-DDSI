package ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UbicacionDTO {
  private Double latitud;
  private Double longitud;
}
