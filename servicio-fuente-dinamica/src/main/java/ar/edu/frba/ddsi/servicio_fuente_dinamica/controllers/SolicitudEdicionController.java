package ar.edu.frba.ddsi.servicio_fuente_dinamica.controllers;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.input.SolicitudEdicionInputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.output.SolicitudEdicionOutputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.revision.EstadoRevision;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.services.ISolicitudEdicionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/dinamica/solicitudes-edicion")
public class SolicitudEdicionController {
  private ISolicitudEdicionService solicitudEdicionService;

  public SolicitudEdicionController(ISolicitudEdicionService solicitudEdicionService) {
    this.solicitudEdicionService = solicitudEdicionService;
  }

  @PostMapping
  public SolicitudEdicionOutputDTO crearSolicitudEdicion(@RequestBody SolicitudEdicionInputDTO solicitudEdicionInputDTO) {
    return solicitudEdicionService.crearSolicitudEdicion( solicitudEdicionInputDTO);
  }

  @GetMapping
  public List<SolicitudEdicionOutputDTO> obtenerSolicitudesEdicion() {
    return solicitudEdicionService.buscarTodas();
  }

  @PatchMapping("/{id}")
  public SolicitudEdicionOutputDTO actualizarSolicitudEdicion(@PathVariable Long id, @RequestParam EstadoRevision estadoSolicitud) {
    return this.solicitudEdicionService.actualizarEstadoDeSolicitud(id, estadoSolicitud);
  }
}
