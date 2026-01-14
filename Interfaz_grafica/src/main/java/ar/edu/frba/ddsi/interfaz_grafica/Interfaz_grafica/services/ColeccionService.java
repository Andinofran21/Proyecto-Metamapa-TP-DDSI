package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.PageColeccionResponseDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.PageColeccionDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ProvinciaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.FiltroHechosDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.Fuente;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.OrigenFuenteDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.PageHechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.ValidationException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionCategoriasService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionColeccionesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ColeccionService {
  @Autowired
  private GestionCategoriasService categoriaService;

  @Autowired
  private GestionColeccionesService gestionColeccionesService;

  @Autowired
  private HechosService hechosService;

  public List<ColeccionOutputDTO> obtenerTodasLasColecciones() {
    return this.gestionColeccionesService.obtenerTodasLasColecciones();
  }

  public List<ColeccionOutputDTO> obtenerColeccionesDestacadas() {
    return this.gestionColeccionesService.obtenerColeccionesDestacadas();
  }

  public PageColeccionResponseDTO obtenerColeccionesPaginadoPersonalizado(Integer page, Integer size, String sortBy, String sortDir) {
    return this.gestionColeccionesService.obtenerColeccionesPaginadoPersonalizado(page, size, sortBy, sortDir);
  }

  public PageColeccionDTO obtenerColeccionesPaginado(Integer page, Integer size, String sortBy, String sortDir) {
    PageColeccionDTO coleccionesPage = this.gestionColeccionesService.obtenerColeccionesPaginado(page, size, sortBy, sortDir);
    return coleccionesPage;
  }

  public ColeccionOutputDTO obtenerColeccionPorId(Long id) {
    try {
      if(id == null) {
        throw new ValidationException("El id de la colección no puede ser nulo");
      }
      return this.gestionColeccionesService.obtenerColeccionPorId(id);
    }
    catch (Exception e) {
      throw new RuntimeException("Error al obtener la colección con id: " + id, e);
    }
  }

  public PageHechoDTO obtenerHechosPaginadosDeColeccion(Long idColeccion, FiltroHechosDTO filtroHechos, Pageable pageable) {
    try {
      if(idColeccion == null) {
        throw new ValidationException("El id de la colección no puede ser nulo");
      }
      return this.gestionColeccionesService.obtenerHechosPaginadosDeColeccion(idColeccion, filtroHechos, pageable);
    }
    catch (Exception e) {
      throw new RuntimeException("Error al obtener los hechos de la colección con id: " + idColeccion, e);
    }
  }

  public List<String> obtenerProvincias() {
    return this.hechosService.obtenerProvincias();
  }

  public List<CategoriaOutputDTO> obtenerCategorias() {
    return this.hechosService.obtenerCategorias();
  }

  public List<Fuente> obtenerFuentes() {
    return this.hechosService.obtenerFuentes();
  }

  public List<ProvinciaDTO> getProvinciasDeColeccion(Long id) {
    try {
      if(id == null) {
        throw new ValidationException("El id de la colección no puede ser nulo");
      }
      return this.gestionColeccionesService.getProvinciasDeColeccion(id);
    }
    catch (Exception e) {
      throw new RuntimeException("Error al obtener las provincias de la colección con id: " + id, e);
    }
  }

  public List<CategoriaOutputDTO> obtenerCategoriasDeColeccion(Long id) {
    try {
      return this.gestionColeccionesService.obtenerCategoriasDeColeccion(id);
    }
    catch (Exception e) {
      throw new RuntimeException("Error al obtener las categorías de la colección", e);
    }
  }

  public ColeccionOutputDTO crearColeccion(ColeccionInputDTO coleccionDTO) {
    try {
      this.validarDatosBasicos(coleccionDTO);
      this.validarDatosFuente(coleccionDTO);
      // TODO validar los criterios
      return this.gestionColeccionesService.crearColeccion(coleccionDTO);
    }
    catch (ValidationException ve) {
      throw ve;
    }
    catch (Exception e) {
      throw new RuntimeException("Error al crear la colección: " + e.getMessage(), e);
    }
  }

  private void validarDatosFuente(ColeccionInputDTO coleccionDTO) {
    if(coleccionDTO.getFuentesAsociadas().isEmpty()) {
      ValidationException ex = new ValidationException("Error de validación en fuentes");
      ex.addFieldError("fuentesAsociadas", "Debe seleccionar al menos una fuente de datos.");
      throw ex;
    }
  }

  private void validarDatosBasicos(ColeccionInputDTO coleccionDTO) {
    if (coleccionDTO.getTitulo() == null || coleccionDTO.getTitulo().trim().isEmpty()) {
      ValidationException ex = new ValidationException("Error de validación en datos básicos");
      ex.addFieldError("nombre", "El nombre de la colección es obligatorio.");
      throw ex;
    }

    if (coleccionDTO.getDescripcion() == null || coleccionDTO.getDescripcion().trim().isEmpty()) {
      ValidationException ex = new ValidationException("Error de validación en datos básicos");
      ex.addFieldError("descripcion", "La descripción de la colección es obligatoria.");
      throw ex;
    }
  }

  public void eliminarColeccion(Long id) {
    try {
      if(id == null) {
        throw new ValidationException("El id de la colección no puede ser nulo");
      }
      this.gestionColeccionesService.eliminarColeccion(id);
    }
    catch (Exception e) {
      throw new RuntimeException("Error al eliminar la colección con id: " + id, e);
    }
  }

  public ColeccionInputDTO convertirADTODeInput(ColeccionOutputDTO coleccionDTO) {
    ColeccionInputDTO coleccionInputDTO = new ColeccionInputDTO();

    coleccionInputDTO.setId(coleccionDTO.getId());
    coleccionInputDTO.setTitulo(coleccionDTO.getTitulo());
    coleccionInputDTO.setDescripcion(coleccionDTO.getDescripcion());
    coleccionInputDTO.setCriterios(coleccionDTO.getCriteriosDePertenencia());
    coleccionInputDTO.setAlgoritmoDeConsenso(coleccionDTO.getTipoAlgoritmoDeConsenso());
    coleccionInputDTO.setFuentesAsociadas(coleccionDTO.getFuentes().stream().map(OrigenFuenteDTO::getId).collect(Collectors.toList()));
    return coleccionInputDTO;
  }

  public ColeccionOutputDTO actualizarColeccion(Long id, ColeccionInputDTO coleccionInputDTO) {
    try {
      this.validarDatosBasicos(coleccionInputDTO);
      this.validarDatosFuente(coleccionInputDTO);
      // TODO validar los criterios
      return this.gestionColeccionesService.actualizarColeccion(id, coleccionInputDTO);
    }
    catch (ValidationException ve) {
      throw ve;
    }
    catch (Exception e) {
      throw new RuntimeException("Error al actualizar la colección: " + e.getMessage(), e);
    }
  }
}
