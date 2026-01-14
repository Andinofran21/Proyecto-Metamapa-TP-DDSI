package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CriterioDePertenenciaDTO {
  private TipoCriterio tipo;
  private Long idCategoria;
  private String titulo;
  private String descripcion;
  private LocalDateTime desde;
  private LocalDateTime hasta;
  private Double latitud;
  private Double longitud;
  private String provincia;
}
