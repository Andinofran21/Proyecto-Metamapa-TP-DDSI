package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaCategoriaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaColeccionDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaHechosCategoriaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaSpamDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GestionEstadisticasService {
    private static WebApiCallerService webApiCallerService = null;
    private final String estadisticasServiceUrl;

    @Autowired
    public GestionEstadisticasService(WebApiCallerService webApiCallerService,
                                      @Value("${estadisticas.service.url}") String estadisticasServiceUrl) {
        this.webApiCallerService = webApiCallerService;
        this.estadisticasServiceUrl = estadisticasServiceUrl;
    }


    //5 para mostrar inicialmente en dash
    public List<EstadisticaColeccionDTO> obtenerEstadisticasColeccion() {
        String url = estadisticasServiceUrl + "/colecciones?size=5";
        List<EstadisticaColeccionDTO> response = webApiCallerService.getListNoAuth(url, EstadisticaColeccionDTO.class);
        return response != null ? response : List.of();
    }

    //boton ver mas
    public List<EstadisticaColeccionDTO> obtenerTodasEstadisticasColeccion() {
        String url = estadisticasServiceUrl + "/colecciones";
        return webApiCallerService.getListNoAuth(url, EstadisticaColeccionDTO.class);
    }

    //5 para mostrar inicialmente en dash
    public List<EstadisticaCategoriaDTO> obtenerEstadisticasCategoria() {
        String url = estadisticasServiceUrl + "/categorias?size=5";
        List<EstadisticaCategoriaDTO> response = webApiCallerService.getListNoAuth(url, EstadisticaCategoriaDTO.class);
        return response != null ? response : List.of();
    }

    //boton ver mas
    public List<EstadisticaCategoriaDTO> obtenerTodasEstadisticasCategoria() {
        String url = estadisticasServiceUrl + "/categorias";
        return webApiCallerService.getListNoAuth(url, EstadisticaCategoriaDTO.class);
    }

    public EstadisticaHechosCategoriaDTO obtenerCategoriaConMasHechos() {
        String url = estadisticasServiceUrl + "/categoria/hechos";
        return webApiCallerService.getNoAuth(url, EstadisticaHechosCategoriaDTO.class);
    }

    public EstadisticaSpamDTO obtenerEstadisticasSpam() {
        String url = estadisticasServiceUrl + "/solicitudesSpam";
        return webApiCallerService.getNoAuth(url, EstadisticaSpamDTO.class);
    }

    //botones de exportar
    public String getUrlExportarColecciones() {
        return estadisticasServiceUrl + "/exportar/colecciones";
    }

    public String getUrlExportarCategorias() {
        return estadisticasServiceUrl + "/exportar/categorias";
    }

}
