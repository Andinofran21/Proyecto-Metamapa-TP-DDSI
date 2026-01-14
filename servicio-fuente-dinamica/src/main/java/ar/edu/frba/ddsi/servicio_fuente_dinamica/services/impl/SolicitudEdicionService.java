package ar.edu.frba.ddsi.servicio_fuente_dinamica.services.impl;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia.NotFoundException;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia.ValidacionException;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.UbicacionDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.input.SolicitudEdicionInputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.output.SolicitudEdicionOutputDTO;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.Hecho;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.SolicitudEdicion;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.hechos.Categoria;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.hechos.Ubicacion;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.entities.utils.revision.EstadoRevision;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.repositories.IHechosRepository;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.models.repositories.ISolicitudEdicionRepository;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.services.ICategoriaService;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.services.ISolicitudEdicionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
public class SolicitudEdicionService implements ISolicitudEdicionService {
  private ISolicitudEdicionRepository solicitudEdicionRepository;
  private IHechosRepository hechosRepository;
  private ICategoriaService categoriaService;

  public SolicitudEdicionService(ISolicitudEdicionRepository solicitudEdicionRepository, IHechosRepository hechosService, ICategoriaService categoriaService) {
    this.solicitudEdicionRepository = solicitudEdicionRepository;
    this.hechosRepository = hechosService;
    this.categoriaService = categoriaService;
  }

  @Override
  public SolicitudEdicionOutputDTO crearSolicitudEdicion(SolicitudEdicionInputDTO solicitudEdicionInputDTO) {
    this.validarDatosBasicos(solicitudEdicionInputDTO);

    log.info("Creando solicitud de edición para el hecho con ID: {}", solicitudEdicionInputDTO.getHechoId());
    Hecho hecho = this.hechosRepository.findById(solicitudEdicionInputDTO.getHechoId())
        .orElseThrow(() -> new NotFoundException("Hecho", solicitudEdicionInputDTO.getHechoId().toString()));

    Categoria categoria = this.categoriaService.buscarPorNombreOCrear(solicitudEdicionInputDTO.getCategoriaPropuesta());

    SolicitudEdicion solicitudEdicion = getSolicitudEdicion(solicitudEdicionInputDTO, hecho, categoria);

    log.info("Guardando solicitud de edición para el hecho con ID: {}", solicitudEdicionInputDTO.getHechoId());
    SolicitudEdicion solicitudGuardada = this.solicitudEdicionRepository.save(solicitudEdicion);
    log.info("Solicitud de edición creada con ID: {}", solicitudGuardada.getId());
    return this.mapToOutputDTO(solicitudGuardada);
  }

  private static SolicitudEdicion getSolicitudEdicion(SolicitudEdicionInputDTO solicitudEdicionInputDTO, Hecho hecho, Categoria categoria) {
    Ubicacion nuevaUbicacion = new Ubicacion(
        solicitudEdicionInputDTO.getUbicacionPropuesta().getLatitud(),
        solicitudEdicionInputDTO.getUbicacionPropuesta().getLongitud()
    );

    SolicitudEdicion solicitudEdicion = new SolicitudEdicion();
    solicitudEdicion.setIdContribuyente(solicitudEdicionInputDTO.getIdContribuyente());
    solicitudEdicion.setHechoOriginal(hecho);
    solicitudEdicion.setTituloPropuesto(solicitudEdicionInputDTO.getTituloPropuesta());
    solicitudEdicion.setDescripcionPropuesta(solicitudEdicionInputDTO.getDescripcionPropuesta());
    solicitudEdicion.setCategoriaPropuesta(categoria);
    solicitudEdicion.setUbicacionPropuesta(nuevaUbicacion);
    solicitudEdicion.setFechaAcontencimientoPropuesta(solicitudEdicionInputDTO.getFechaAcontencimientoPropuesta());
    return solicitudEdicion;
  }

  @Override
  public List<SolicitudEdicionOutputDTO> buscarTodas() {
    log.info("Buscando todas las solicitudes de edición.");
    return this.solicitudEdicionRepository.findAll().stream()
        .map(this::mapToOutputDTO)
        .toList();
  }

  @Override
  public SolicitudEdicionOutputDTO actualizarEstadoDeSolicitud(Long id, EstadoRevision estadoRevision) {
    log.info( "Actualizando estado de la solicitud de edición con ID: {}", id);
    SolicitudEdicion solicitudEdicion = this.solicitudEdicionRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("SolicitudEdicion", id.toString()));

    if( solicitudEdicion.getEstado() != EstadoRevision.PENDIENTE) {
      throw new ValidacionException("Solo se pueden actualizar solicitudes en estado PENDIENTE.");
    }

    if( estadoRevision == null ) {
      throw new ValidacionException("El nuevo estado no puede ser nulo.");
    }

    if( estadoRevision == EstadoRevision.PENDIENTE ) {
      throw new ValidacionException("El estado no puede ser cambiado a PENDIENTE.");
    }

    if (estadoRevision == EstadoRevision.ACEPTADO) {
      log.info( "Aceptando cambios para la solicitud de edición con ID: {}", id);
      Hecho hecho = solicitudEdicion.aceptarCambios();
      this.hechosRepository.save(hecho);
    }
    solicitudEdicion.setEstado(estadoRevision);
    solicitudEdicion.setFechaResolucion(java.time.LocalDateTime.now());
    SolicitudEdicion solicitudActualizada = this.solicitudEdicionRepository.save(solicitudEdicion);

    log.info( "Solicitud de edición con ID: {} actualizada al estado: {}", id, estadoRevision);
    return this.mapToOutputDTO(solicitudActualizada);
  }

  private void validarDatosBasicos(SolicitudEdicionInputDTO solicitudEdicionInputDTO) {
    if (solicitudEdicionInputDTO.getIdContribuyente() == null) {
      throw new ValidacionException("El ID del contribuyente no puede ser nulo.");
    }
    if (solicitudEdicionInputDTO.getHechoId() == null) {
      throw new ValidacionException("El ID del hecho no puede ser nulo.");
    }
    if( solicitudEdicionInputDTO.getTituloPropuesta() == null || solicitudEdicionInputDTO.getTituloPropuesta().isEmpty()) {
      throw new ValidacionException("El nuevo título no puede ser nulo o vacío.");
    }
    if( solicitudEdicionInputDTO.getDescripcionPropuesta() == null || solicitudEdicionInputDTO.getDescripcionPropuesta().isEmpty()) {
      throw new ValidacionException("La nueva descripción no puede ser nula o vacía.");
    }
    if( solicitudEdicionInputDTO.getCategoriaPropuesta() == null || solicitudEdicionInputDTO.getCategoriaPropuesta().isEmpty()) {
      throw new ValidacionException("La nueva categoría no puede ser nula o vacía.");
    }
    if( solicitudEdicionInputDTO.getUbicacionPropuesta().getLatitud() == null || solicitudEdicionInputDTO.getUbicacionPropuesta().getLongitud() == null) {
      throw new ValidacionException("La nueva ubicación no puede ser nula.");
    }
  }

  private SolicitudEdicionOutputDTO mapToOutputDTO(SolicitudEdicion solicitudEdicion) {
    return SolicitudEdicionOutputDTO.builder()
        .id(solicitudEdicion.getId())
        .fechaCreacion(solicitudEdicion.getFechaCreacion())
        .idContribuyente(solicitudEdicion.getIdContribuyente())
        .estadoRevision(solicitudEdicion.getEstado())
        .fechaResolucion(solicitudEdicion.getFechaResolucion())
        .hechoId(solicitudEdicion.getHechoOriginal().getId())
        .tituloOriginal(solicitudEdicion.getHechoOriginal().getTitulo())
        .tituloPropuesta(solicitudEdicion.getTituloPropuesto())
        .descripcionOriginal(solicitudEdicion.getHechoOriginal().getDescripcion())
        .descripcionPropuesta(solicitudEdicion.getDescripcionPropuesta())
        .categoriaOriginal(solicitudEdicion.getHechoOriginal().getCategoria().getNombre())
        .categoriaPropuestaId(solicitudEdicion.getCategoriaPropuesta().getId())
        .categoriaPropuestaNombre(solicitudEdicion.getCategoriaPropuesta().getNombre())
        .ubicacionOriginal(new UbicacionDTO(
            solicitudEdicion.getHechoOriginal().getUbicacion().getLatitud(),
            solicitudEdicion.getHechoOriginal().getUbicacion().getLongitud()
        ))
        .ubicacionPropuesta(new UbicacionDTO(
            solicitudEdicion.getUbicacionPropuesta().getLatitud(),
            solicitudEdicion.getUbicacionPropuesta().getLongitud()
        ))
        .fechaAcontencimientoOriginal(solicitudEdicion.getHechoOriginal().getFechaAcontencimiento())
        .FechaAcontencimientoPropuesta(solicitudEdicion.getFechaAcontencimientoPropuesta())
        .build();
  }
}
