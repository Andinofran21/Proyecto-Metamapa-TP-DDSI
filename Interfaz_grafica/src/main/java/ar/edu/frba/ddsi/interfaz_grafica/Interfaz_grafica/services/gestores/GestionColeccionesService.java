package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.PageColeccionResponseDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.PageColeccionDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ProvinciaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.FiltroHechosDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.PageHechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.NotFoundException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestionColeccionesService {
  private static final Logger log = LoggerFactory.getLogger(GestionColeccionesService.class);
  private WebApiCallerService webApiCallerService = null;
  private final String authServiceUrl;
  private String coleccionesAgregadorServiceUrl;
  private GestionCategoriasService gestionCategoriasService;



  @Autowired
  public GestionColeccionesService(WebApiCallerService webApiCallerService,
                              @Value("${auth.service.url}") String authServiceUrl,
                              @Value("${agregador.service.url}") String agregadorServiceUrl){
    this.webApiCallerService = webApiCallerService;
    this.authServiceUrl = authServiceUrl;
    this.coleccionesAgregadorServiceUrl = agregadorServiceUrl + "/colecciones";
  }

  public List<ColeccionOutputDTO> obtenerTodasLasColecciones() {
    // llamado normal, sin token
    List<ColeccionOutputDTO> response = webApiCallerService.getListNoAuth(coleccionesAgregadorServiceUrl, ColeccionOutputDTO.class);
    return response != null ? response : List.of();
  }

  public List<ColeccionOutputDTO> obtenerColeccionesDestacadas() {
    // llamado normal, sin token
    List<ColeccionOutputDTO> response = webApiCallerService.getListNoAuth(coleccionesAgregadorServiceUrl + "/destacadas", ColeccionOutputDTO.class);
    return response != null ? response : List.of();
  }

  public PageColeccionResponseDTO obtenerColeccionesPaginadoPersonalizado(Integer page, Integer size, String sortBy, String sortDir) {
    String url = String.format(coleccionesAgregadorServiceUrl + "?page=%d&size=%d&sortBy=%s&sortDir=%s", page, size, sortBy, sortDir);
    PageColeccionResponseDTO response = webApiCallerService.getNoAuth(url, PageColeccionResponseDTO.class);
    return response;
  }

  public PageColeccionDTO obtenerColeccionesPaginado(Integer page, Integer size, String sortBy, String sortDir) {
    String url = String.format(coleccionesAgregadorServiceUrl + "?page=%d&size=%d&sortBy=%s&sortDir=%s", page, size, sortBy, sortDir);
    PageColeccionDTO response = webApiCallerService.getNoAuth( url, PageColeccionDTO.class);
    return response;
  }

  public ColeccionOutputDTO obtenerColeccionPorId(Long id) {
    try {
      String url = String.format(coleccionesAgregadorServiceUrl + "/%d", id);

      ColeccionOutputDTO response = webApiCallerService.getNoAuth(url, ColeccionOutputDTO.class);
      if(response == null){
        throw new NotFoundException("Coleccion", id);
      }
      return response;
    } catch (Exception e) {
      log.error("Error al obtener la colección con id: {}", id, e);
      throw new RuntimeException("Error al obtener la colección con id: " + id, e);
    }
  }

  public PageHechoDTO obtenerHechosPaginadosDeColeccion(Long idColeccion, FiltroHechosDTO filtroHechos, Pageable pageable) {
    try {
      String url = String.format(coleccionesAgregadorServiceUrl + "/%d/hechos", idColeccion);

      // Agregar parámetros de filtro al URL
      StringBuilder urlWithParams = new StringBuilder(url);
      urlWithParams.append("?navegacionCurada=").append(filtroHechos.getNavegacionCurada() != null ? filtroHechos.getNavegacionCurada() : false);
      if (filtroHechos.getFechaDesde() != null) {
        urlWithParams.append("&fechaDesde=").append(filtroHechos.getFechaDesde());
      }
      if (filtroHechos.getFechaHasta() != null) {
        urlWithParams.append("&fechaHasta=").append(filtroHechos.getFechaHasta());
      }
      if (filtroHechos.getCategoriaId() != null) {
        urlWithParams.append("&categoriaId=").append(filtroHechos.getCategoriaId());
      }
      if (filtroHechos.getProvincia() != null) {
        urlWithParams.append("&provincia=").append(filtroHechos.getProvincia());
      }
      if (filtroHechos.getFuenteId() != null) {
        urlWithParams.append("&fuenteId=").append(filtroHechos.getFuenteId());
      }

      // Parámetros de paginación
      urlWithParams.append("&page=").append(pageable.getPageNumber());
      urlWithParams.append("&size=").append(pageable.getPageSize());

      log.info("Llamando a URL para obtener hechos paginados de colección: {}", urlWithParams.toString());

      return webApiCallerService.getNoAuth(urlWithParams.toString(), PageHechoDTO.class);
    } catch (Exception e) {
      log.error("Error al obtener los hechos de la colección con id: {}", idColeccion, e);
      throw new RuntimeException("Error al obtener los hechos de la colección con id: " + idColeccion, e);
    }
  }


  public List<ProvinciaDTO> getProvinciasDeColeccion(Long id) {
    try {
      String url = String.format(coleccionesAgregadorServiceUrl + "/%d/hechos/provincias", id);
      List<ProvinciaDTO> response = webApiCallerService.getListNoAuth(url, ProvinciaDTO.class);

      return response != null ? response : List.of();
    } catch (Exception e) {
      log.error("Error al obtener las provincias de la colección con id: {}", id, e);
      throw new RuntimeException("Error al obtener las provincias de la colección con id: " + id, e);
    }
  }

  public List<CategoriaOutputDTO> obtenerCategoriasDeColeccion(Long id) {
    try {
      String url = String.format(coleccionesAgregadorServiceUrl + "/%d/hechos/categorias", id);
      List<CategoriaOutputDTO> response = webApiCallerService.getListNoAuth(url, CategoriaOutputDTO.class);
      return response != null ? response : List.of();
    } catch (Exception e) {
      log.error("Error al obtener las categorías de la colección con id: {}", id, e);
      throw new RuntimeException("Error al obtener las categorías de la colección con id: " + id, e);
    }
  }

  public ColeccionOutputDTO crearColeccion(ColeccionInputDTO coleccionDTO) {
    try {
      ColeccionOutputDTO response = webApiCallerService.postNoAuth(this.coleccionesAgregadorServiceUrl, coleccionDTO, ColeccionOutputDTO.class);
      if (response == null) {
        throw new RuntimeException("Error al crear colección en el servicio externo");
      }
      return response;
    } catch (Exception e) {
      log.error("Error al crear la colección: {}", e.getMessage(), e);
      throw new RuntimeException("Error al crear la colección: " + e.getMessage(), e);
    }
  }

  public void eliminarColeccion(Long id) {
    try {
      String url = String.format(coleccionesAgregadorServiceUrl + "/%d", id);
      webApiCallerService.deleteNoAuth(url);
      log.info("Colección con id: {} eliminada exitosamente", id);
    } catch (Exception e) {
      log.error("Error al eliminar la colección con id: {}", id, e);
      throw new RuntimeException("Error al eliminar la colección con id: " + id, e);
    }
  }

  public ColeccionOutputDTO actualizarColeccion(Long id, ColeccionInputDTO coleccionInputDTO) {
    try {
      String url = String.format(coleccionesAgregadorServiceUrl + "/%d", id);
      ColeccionOutputDTO response = webApiCallerService.putNoAuth(url, coleccionInputDTO, ColeccionOutputDTO.class);
      if (response == null) {
        throw new RuntimeException("Error al actualizar colección en el servicio externo");
      }
      return response;
    } catch (Exception e) {
      log.error("Error al actualizar la colección con id: {}", id, e);
      throw new RuntimeException("Error al actualizar la colección con id: " + id, e);
    }
  }
}
