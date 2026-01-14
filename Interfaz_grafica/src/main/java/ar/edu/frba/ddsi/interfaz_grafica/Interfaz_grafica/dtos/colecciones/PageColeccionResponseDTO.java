package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.BasePageResponseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

// Sacado de desastres naturales
@EqualsAndHashCode(callSuper = true)
@Data
public class PageColeccionResponseDTO extends BasePageResponseDTO {
  private List<ColeccionOutputDTO> content;
}
