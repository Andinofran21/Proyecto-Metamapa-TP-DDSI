package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.OrigenFuenteDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GestionFuentesService {
  private WebApiCallerService webApiCallerService;
  private final String fuentesService;

  public GestionFuentesService(WebApiCallerService webApiCallerService,
                                  @Value("${agregador.service.url}") String fuentesService) {
    this.fuentesService = fuentesService + "/fuentes";
    this.webApiCallerService = webApiCallerService;
  }

  public List<OrigenFuenteDTO> obtenerTodasLasFuentes() {
    // llamado normal, sin token
    List<OrigenFuenteDTO> response = webApiCallerService.getListNoAuth(fuentesService, OrigenFuenteDTO.class);
    return response != null ? response : List.of();
  }
}
