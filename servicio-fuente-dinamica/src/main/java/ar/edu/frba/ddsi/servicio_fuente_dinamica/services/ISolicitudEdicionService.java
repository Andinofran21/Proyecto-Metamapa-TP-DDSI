package ar.edu.frba.ddsi.servicio_fuente_dinamica.services;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.input.SolicitudEdicionInputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.output.SolicitudEdicionOutputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.revision.EstadoRevision;
import java.util.List;

public interface ISolicitudEdicionService {
  SolicitudEdicionOutputDTO crearSolicitudEdicion(SolicitudEdicionInputDTO solicitudEdicionInputDTO);

  List<SolicitudEdicionOutputDTO> buscarTodas();

  SolicitudEdicionOutputDTO actualizarEstadoDeSolicitud(Long id, EstadoRevision estadoRevision);
}
