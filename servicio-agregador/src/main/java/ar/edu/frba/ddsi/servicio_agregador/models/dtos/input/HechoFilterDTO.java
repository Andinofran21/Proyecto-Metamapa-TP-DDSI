package ar.edu.frba.ddsi.servicio_agregador.models.dtos.input;

import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.algoritmos.TipoAlgoritmoDeConsenso;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class HechoFilterDTO {

  // Filtros de la colección
  private Long coleccionId;
  private Boolean navegacionCurada;
  private TipoAlgoritmoDeConsenso algoritmoConsenso; // El servicio lo poblará
  // Filtros del request
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private LocalDateTime fechaDesde;
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private LocalDateTime fechaHasta;
  private String provincia;
  private Long categoriaId;
  private Long fuenteId;
  private String titulo;
}
