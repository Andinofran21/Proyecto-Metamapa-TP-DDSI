package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.internal.WebApiCallerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Slf4j
public class GestionCategoriasService {
  private WebApiCallerService webApiCallerService;
  private final String categoriasService;

  public GestionCategoriasService(WebApiCallerService webApiCallerService,
                                  @Value("${categorias.service.url}") String authServiceUrl) {
    this.categoriasService = authServiceUrl;
    this.webApiCallerService = webApiCallerService;
  }

  public List<CategoriaOutputDTO> obtenerTodasLasCategorias() {
    // llamado normal, sin token
    List<CategoriaOutputDTO> response = webApiCallerService.getListNoAuth(categoriasService, CategoriaOutputDTO.class);
    return response != null ? response : List.of();
  }
}
