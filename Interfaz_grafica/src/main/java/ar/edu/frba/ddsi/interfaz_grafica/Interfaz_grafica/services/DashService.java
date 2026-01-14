package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.ResumenDashboardDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionHechosService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.internal.WebApiCallerService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DashService {
    private static final Logger log = LoggerFactory.getLogger(GestionHechosService.class);
    private static WebApiCallerService webApiCallerService = null;
    private final String authServiceUrl;
    private static String agregadorServiceUrl;

    @Autowired
    public DashService(WebApiCallerService webApiCallerService, @Value("${agregador.service.url}") String agregadorServiceUrl,@Value("${auth.service.url}") String authServiceUrl) {
        this.authServiceUrl = authServiceUrl;
        this.webApiCallerService = webApiCallerService;
        this.agregadorServiceUrl = agregadorServiceUrl;
    }


    public ResumenDashboardDTO obtenerResumenDashboard() {
        try {
            // Llamada al endpoint nuevo
            String url = agregadorServiceUrl + "/estadisticas/dashboard";

            return webApiCallerService.getNoAuth(url, ResumenDashboardDTO.class);
        } catch (Exception e) {
            log.error("Error obteniendo resumen dashboard", e);
            // Retornamos ceros en caso de error para que cargue la página igual
            return new ResumenDashboardDTO(0, 0, 0);
        }
    }

}
