package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones;

import lombok.Data;
import java.util.List;

@Data
public class ColeccionInputDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private List<CriterioDePertenenciaDTO> criterios;
  private List<Long> fuentesAsociadas;
  private TipoAlgoritmoConsenso algoritmoDeConsenso;
}
