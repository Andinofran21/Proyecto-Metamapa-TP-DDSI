package ar.edu.frba.ddsi.servicio_agregador.models.dtos.external;

import ar.edu.frba.ddsi.servicio_agregador.models.entities.Fuente;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class OrigenFuenteDTO {
  private Long id;
  private String fuente;
  private Fuente tipoFuente;
}
