package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.OrigenFuenteDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColeccionOutputDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private Integer cantHechos;
  private String imagen_url;
  private List<OrigenFuenteDTO> fuentes;
  private List<CriterioDePertenenciaDTO> criteriosDePertenencia;
  private TipoAlgoritmoConsenso tipoAlgoritmoDeConsenso;
}
