package ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.output;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.UbicacionDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.revision.EstadoRevision;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class SolicitudEdicionOutputDTO {
  private Long id;
  private LocalDateTime fechaCreacion;
  private Long idContribuyente;
  private EstadoRevision estadoRevision;
  private LocalDateTime fechaResolucion;
  
  private Long hechoId;

  private String tituloOriginal;
  private String tituloPropuesta;

  private String descripcionOriginal;
  private String descripcionPropuesta;

  private String categoriaOriginal;
  private Long categoriaPropuestaId;
  private String categoriaPropuestaNombre;

  private UbicacionDTO ubicacionOriginal;
  private UbicacionDTO ubicacionPropuesta;

  private LocalDateTime fechaAcontencimientoOriginal;
  private LocalDateTime FechaAcontencimientoPropuesta;


}
