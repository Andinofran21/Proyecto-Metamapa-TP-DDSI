package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.Fuente;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.FuenteOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.HechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.HechoOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.MultimediaHechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.dinamica.HechoDinamicaInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes.SolicitudEliminacionInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes.SolicitudEliminacionOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.DuplicateHechoException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.EntitieCreateException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.ValidationException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionHechosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Slf4j
@Service
public class HechosService {
    @Autowired
    private GestionHechosService gestionHechosService;

  public void crearHecho(HechoDinamicaInputDTO hechoDTO) {
    // Validar datos del dto
    validarDuplicidadDeHecho(hechoDTO);
    validarDatosBasicos(hechoDTO);

    // 2. Subir Archivos (Si existen)
    if (hechoDTO.getFiles() != null && !hechoDTO.getFiles().isEmpty()) {
      List<MultimediaHechoDTO> multimedias =  this.gestionHechosService.cargarMultimediaHecho(hechoDTO.getFiles());
      //hechoDTO.setArchivosMultimedia(multimedias);
      hechoDTO.setArchivosMultimedia(multimedias.stream().map(MultimediaHechoDTO::getId).toList());
      hechoDTO.setFiles(null);
    }
    // crear
    this.gestionHechosService.crearHecho(hechoDTO);
  }

    public HechoOutputDTO obtenerHechoPorId(Long id) {
        return gestionHechosService.obtenerHechoPorId(id);
    }

    public List<HechoOutputDTO> obtenerTodos(){
        return  gestionHechosService.hechos();
    }

    public void eliminarHecho(Long id) {
        gestionHechosService.obtenerHechoPorId(id); // Verificar que existe
        gestionHechosService.eliminarHecho(id);
    }

  private void validarDatosBasicos(HechoDinamicaInputDTO hecho){
    ValidationException validationException = new ValidationException("Errores de validación");
    boolean tieneErrores = false;

    if (hecho.getTitulo() == null || hecho.getTitulo().trim().isEmpty()) {
      validationException.addFieldError("titulo", "El titulo es obligatorio");
      tieneErrores = true;
    }

    if (hecho.getDescripcion() == null || hecho.getDescripcion().trim().isEmpty()) {
      validationException.addFieldError("descripcion", "La descripcion es obligatoria");
      tieneErrores = true;
    }

    if (hecho.getFechaAcontecimiento() == null || hecho.getFechaAcontecimiento().toString().trim().isEmpty()) {
      validationException.addFieldError("fecha_acontecimiento", "La fecha del acontecimiento es obligatoria");
      tieneErrores = true;
    }

    if (hecho.getCategoria() == null || hecho.getCategoria().trim().isEmpty()) {
      validationException.addFieldError("id_categoria", "La categoría seleccionada no es válida o es obligatoria");
      tieneErrores = true;
    }

    if (tieneErrores) {
      throw validationException;
    }
  }

  private void validarDuplicidadDeHecho(HechoDinamicaInputDTO hechoDTO) {
    if (this.gestionHechosService.existeHechoByTitulo(hechoDTO.getTitulo())) {
      throw new DuplicateHechoException(hechoDTO.getTitulo());
    }
  }

  public void crearSolicitudEliminacion(SolicitudEliminacionInputDTO solicitud) {
    try {
      log.info("Creando solicitud de eliminacion para el hecho con id: {} ", solicitud.getId_hecho());

      // Validar que el fundamento tenga al menos 500 caracteres
      if (solicitud.getFundamento() == null || solicitud.getFundamento().isEmpty()) {
        throw new ValidationException("El fundamento debe tener al menos 1 caracter");
      }
      if (solicitud.getFundamento().length() < 500) {
        throw new ValidationException("El fundamento debe tener, al menos, 500 caracteres");
      }

      SolicitudEliminacionOutputDTO solicitudDTO = gestionHechosService.solicitarEliminacionHecho(solicitud);

      log.info("Solicitud de eliminacion creada exitosamente con id: {}", solicitudDTO.getId());

    }
    catch (EntitieCreateException e) {
      throw new RuntimeException("Error al crear la solicitud de eliminación: ya existe una solicitud para este hecho.");
    }
    catch (Exception e) {
      log.error("Error al crear solicitud de eliminacion: " + e.getMessage());
      throw new RuntimeException("Error al crear la solicitud de eliminación: " + e.getMessage(), e);
    }
  }

  public List<String> obtenerProvincias() {
      try {
          return gestionHechosService.obtenerProvincias();
      } catch (Exception e) {
          log.error("Error al obtener las provincias: " + e.getMessage());
          throw new RuntimeException("Error al obtener las provincias: " + e.getMessage(), e);
      }
  }

  public List<CategoriaOutputDTO> obtenerCategorias() {
      try {
          return gestionHechosService.obtenerCategorias();
      } catch (Exception e) {
          log.error("Error al obtener las categorias: " + e.getMessage());
          throw new RuntimeException("Error al obtener las categorias: " + e.getMessage(), e);
      }
  }

  public List<Fuente> obtenerFuentes() {
      try {
          return gestionHechosService.obtenerFuentes();
      } catch (Exception e) {
          log.error("Error al obtener las fuentes: " + e.getMessage());
          throw new RuntimeException("Error al obtener las fuentes: " + e.getMessage(), e);
      }
  }

    public List<SolicitudEliminacionOutputDTO> obtenerSolicitudes() {
        try {
            return gestionHechosService.obtenerSolicitudesEliminacion();
        } catch (Exception e) {
            log.error("Error al obtener las solicitudes de eliminacion: " + e.getMessage());
            throw new RuntimeException("Error al obtener las solicitudes de eliminacion: " + e.getMessage(), e);
        }
    }

    public void resolverSolicitud(Long id, boolean aceptado) {
        try {
            gestionHechosService.resolverSolicitudEliminacion(id, aceptado);
        } catch (Exception e) {
            log.error("Error al resolver solicitud de eliminacion: " + e.getMessage());
            throw new RuntimeException("Error al resolver solicitud de eliminacion: " + e.getMessage(), e);
        }
    }

    public void crearFuente(FuenteOutputDTO fuente) {
    }

    public void eliminarFuente(Long id) {
    }

    public void importarCsv(MultipartFile file) {
        try {
            gestionHechosService.importarCsv(file);
        } catch (Exception e) {
            log.error("Error al importar csv: " + e.getMessage());
            throw new RuntimeException("Error al importar csv: " + e.getMessage(), e);
        }
    }

  public List<HechoOutputDTO> obtenerHechosPorUsuario(Long id) {
    try {
      return gestionHechosService.obtenerHechosPorUsuario(id);
    } catch (Exception e) {
      log.error("Error al obtener los hechos del usuario con id {}: {}", id, e.getMessage());
      throw new RuntimeException("Error al obtener los hechos del usuario: " + e.getMessage(), e);
    }
  }
}
