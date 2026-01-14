package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.Fuente;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.HechoMapaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.HechoOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.MultimediaHechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.PageHechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.UbicacionDto;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.dinamica.HechoDinamicaInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes.SolicitudEliminacionInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes.SolicitudEliminacionOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.EntitieCreateException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.NotFoundException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.internal.WebApiCallerService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class GestionHechosService {
    private static final Logger log = LoggerFactory.getLogger(GestionHechosService.class);
    private static WebApiCallerService webApiCallerService = null;
    private final String authServiceUrl;
    private static String hechosServiceUrl;
    private static String estaticaServiceUrl;
    private String dinamicaServiceUrl;
    private static String solicitudesServiceUrl;



    @Autowired
    public GestionHechosService(WebApiCallerService webApiCallerService,
                                @Value("${auth.service.url}") String authServiceUrl,
                                @Value("${hechos.service.url}") String hechosServiceUrl,
                                @Value("${estatica.service.url}") String fuenteEstaticaUrl,
                                @Value("${dinamica.service.url}") String dinamicaServiceUrl,
                                @Value("${solicitudes.service.url}") String solicitudesServiceUrl){
        this.webApiCallerService = webApiCallerService;
        this.authServiceUrl = authServiceUrl;
        this.hechosServiceUrl = hechosServiceUrl;
        this.estaticaServiceUrl = fuenteEstaticaUrl;
        this.dinamicaServiceUrl = dinamicaServiceUrl;
        this.solicitudesServiceUrl = solicitudesServiceUrl;
    }

    public HechoOutputDTO obtenerHechoPorId(Long id) {
        HechoOutputDTO response = webApiCallerService.getNoAuth(hechosServiceUrl + "/" + id, HechoOutputDTO.class);
        if (response == null) {
            throw new NotFoundException("Hecho", id);
        }
        return response;
    }

    public boolean existeHecho(Long id) {
        try {
            this.obtenerHechoPorId(id);
            return true;
        } catch (NotFoundException e) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar existencia del alumno: " + e.getMessage(), e);
        }
    }

    public void crearHecho(HechoDinamicaInputDTO hechoDTO) {
      Object response = webApiCallerService.postNoAuth(dinamicaServiceUrl + "/hechos", hechoDTO, Object.class);
      if (response == null) {
        throw new RuntimeException("Error al crear hecho en el servicio externo");
      }
    }

    public void eliminarHecho(Long id) {
        webApiCallerService.delete(hechosServiceUrl + id);
    }

    public boolean buscarCategoriaPorId(Long idCategoria) {
        try {
            obtenerCategoriaPorId(idCategoria);
            return true;
        } catch (NotFoundException e) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar existencia de la categoria: " + e.getMessage(), e);
        }
    }

    //TODO POR AHI TIENE QUE HABER UN CONTROLLER DE CATEGORIAS PARA VER SI EXISTEN
    private void obtenerCategoriaPorId(Long idCategoria) {
        String response = webApiCallerService.get(hechosServiceUrl + "/categoria/" + idCategoria, String.class);
        if (response == null) {
            throw new NotFoundException("Categoria", idCategoria);
        }
    }

  public SolicitudEliminacionOutputDTO solicitarEliminacionHecho(SolicitudEliminacionInputDTO soliditudDTO
  ) {
    SolicitudEliminacionOutputDTO response = webApiCallerService
        .postNoAuth(solicitudesServiceUrl, soliditudDTO, SolicitudEliminacionOutputDTO.class);
    if (response == null) {
      throw new EntitieCreateException("Solicitud de eliminacion de hecho");
    }

    return response;
  }

    public List<String> obtenerProvincias() {
        try {

            List<String> response = webApiCallerService.getNoAuth(hechosServiceUrl + "/provincias", List.class);
            // Separar el primer elemento (unico string) en una lista usando el separador coma y eliminar las comillas de cada provincia

            return response != null ? response : List.of();
        } catch (Exception e) {
            log.error("Error al obtener la lista de provincias: " + e.getMessage());
            throw new RuntimeException("Error al obtener la lista de provincias: " + e.getMessage(), e);
        }
    }

  public List<CategoriaOutputDTO> obtenerCategorias() {
    try {
      String url = String.format(hechosServiceUrl + "/categorias");
      List<CategoriaOutputDTO> response = webApiCallerService.getListNoAuth(url, CategoriaOutputDTO.class);
      return response != null ? response : List.of();
    } catch (Exception e) {
      log.error("Error al obtener las categorías de colecciones", e);
      throw new RuntimeException("Error al obtener las categorías de colecciones: " + e.getMessage(), e);
    }
  }

  public List<Fuente> obtenerFuentes() {
    try {
      String url = String.format(hechosServiceUrl + "/fuentes");
      List<Fuente> response = webApiCallerService.getListNoAuth(url, Fuente.class);
      return response != null ? response : List.of();
    } catch (Exception e) {
      log.error("Error al obtener las fuentes de colecciones", e);
      throw new RuntimeException("Error al obtener las fuentes de colecciones: " + e.getMessage(), e);
    }
  }

    public List<HechoOutputDTO> hechos() {
        List<HechoMapaDTO> response = webApiCallerService.getListNoAuth(hechosServiceUrl + "/mapa", HechoMapaDTO.class);
        if (response == null) {
            throw new NotFoundException("Hechos no cargados");
        }
        return response.stream().map(h-> {
          UbicacionDto ubi = new UbicacionDto();
          ubi.setLatitud(h.getLatitud());
          ubi.setLongitud(h.getLongitud());

          HechoOutputDTO hecho = new HechoOutputDTO();
          hecho.setId(h.getId());
          hecho.setTitulo(h.getTitulo());
          hecho.setUbicacion(ubi);
          return hecho;
        }).toList();
    }

    public void importarCsv(MultipartFile file) {
        try {
            // URL directa al servicio de fuente estática
            // Basado en tu archivo: MultimediaHechosService.java -> @RequestMapping("/estatica/multimedia/hechos")
            String url = estaticaServiceUrl + "/multimedia/hechos/upload";

            // Preparamos el recurso del archivo para enviarlo
            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename(); // Es vital mantener el nombre para que el backend lo lea
                }
            };

            // Creamos el cuerpo 'multipart/form-data'
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileResource);

            // Llamada POST. WebClient maneja el content-type multipart automáticamente al ver el MultiValueMap
            webApiCallerService.postNoAuth(url, body, Object.class);

        } catch (Exception e) {
            log.error("Error en importación CSV: " + e.getMessage());
            throw new RuntimeException("Falló la importación del archivo CSV. Verifique que el servicio estático esté activo.", e);
        }
    }

    public List<SolicitudEliminacionOutputDTO> obtenerSolicitudesEliminacion() {
        try {
            // Llama al Agregador: SolicitudDeEliminacionController.getSolicitudesDeEliminacion()
            List<SolicitudEliminacionOutputDTO> response = webApiCallerService.getListNoAuth(solicitudesServiceUrl, SolicitudEliminacionOutputDTO.class);
            return response != null ? response : List.of();
        } catch (Exception e) {
            log.error("Error al obtener solicitudes: " + e.getMessage());
            return List.of();
        }
    }

    public void resolverSolicitudEliminacion(Long id, boolean aceptado) {
        try{
            webApiCallerService.patchNoAuth(solicitudesServiceUrl + "/" + id+ "?aceptado=" + aceptado, null, Void.class);
        }
        catch (Exception e) {
            log.error("Error al resolver solicitud: " + e.getMessage());
            throw new RuntimeException("Error al resolver solicitud: " + e.getMessage(), e);
        }
    }

  public boolean existeHechoByTitulo(String titulo) {
    try {
      PageHechoDTO response = webApiCallerService.getNoAuth(hechosServiceUrl + "?titulo=" + titulo, PageHechoDTO.class);
      return !response.getContent().isEmpty();
    } catch (Exception e) {
      throw new RuntimeException("Error al verificar existencia del hecho por título: " + e.getMessage(), e);
    }
  }

  public List<MultimediaHechoDTO> cargarMultimediaHecho(List<MultipartFile> archivosMultimedia) {
    try {
      List<MultimediaHechoDTO> multimediaHechoDTOS = new ArrayList<>();

      // Preparamos los recursos de los archivos para enviarlos
      for (MultipartFile archivo : archivosMultimedia) {
        if(archivo.isEmpty()) {
          continue; // Saltar archivos vacíos
        }
        // Preparamos el recurso del archivo para enviarlo
        ByteArrayResource fileResource = new ByteArrayResource(archivo.getBytes()) {
          @Override
          public String getFilename() {
            return archivo.getOriginalFilename(); // Es vital mantener el nombre para que el backend lo lea
          }
        };

        // Creamos el cuerpo 'multipart/form-data'
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileResource);

        // Llamada POST. WebClient maneja el content-type multipart automáticamente al ver el MultiValueMap
        MultimediaHechoDTO respuesta = webApiCallerService.postNoAuth(dinamicaServiceUrl + "/multimedia", body, MultimediaHechoDTO.class);

        if (respuesta != null) {
          multimediaHechoDTOS.add(respuesta);
        }
      }
      return multimediaHechoDTOS;

    } catch (Exception e) {
      log.error("Error en carga múltiple de multimedia: " + e.getMessage());
      throw new RuntimeException("Falló la carga múltiple de archivos multimedia. Verifique que el servicio estático esté activo.", e);
    }
  }

  public List<HechoOutputDTO> obtenerHechosPorUsuario(Long id) {
    try {
      String url = String.format(dinamicaServiceUrl + "/hechos/usuario/%d", id);
      List<HechoOutputDTO> response = webApiCallerService.getListNoAuth(url, HechoOutputDTO.class);
      return response != null ? response : List.of();
    } catch (Exception e) {
      log.error("Error al obtener los hechos del usuario con id {}: {}", id, e.getMessage());
      throw new RuntimeException("Error al obtener los hechos del usuario: " + e.getMessage(), e);
    }
  }
}
