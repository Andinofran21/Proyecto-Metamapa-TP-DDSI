package ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.input;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.UbicacionDTO;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SolicitudEdicionInputDTO {
  private Long idContribuyente;
  private Long hechoId;
  private String tituloPropuesta;
  private String descripcionPropuesta;
  private String categoriaPropuesta;
  private UbicacionDTO ubicacionPropuesta;
  private LocalDateTime fechaAcontencimientoPropuesta;
  // private List<MultimediaDTO> nuevosMultimedias; // Si es necesario
}
