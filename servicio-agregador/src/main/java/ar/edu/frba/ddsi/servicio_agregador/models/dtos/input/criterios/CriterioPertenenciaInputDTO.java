package ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.criterios;

import ar.edu.frba.ddsi.servicio_agregador.models.entities.utils.criterios.TipoCriterio;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CriterioPertenenciaInputDTO {
  private TipoCriterio tipo;
  private Long idCategoria;
  private String titulo;
  private String descripcion;
  private LocalDateTime desde;
  private LocalDateTime hasta;
  private String provincia;
  private Double latitud;
  private Double longitud;
}