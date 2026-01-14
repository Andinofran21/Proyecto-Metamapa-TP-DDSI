package ar.edu.frba.ddsi.servicio_agregador.schedulers;

import ar.edu.frba.ddsi.servicio_agregador.services.ISolicitudDeEliminacionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SolicitudesDeEliminacionScheduller {
  private ISolicitudDeEliminacionService solicitudDeEliminacionService;

  public SolicitudesDeEliminacionScheduller(ISolicitudDeEliminacionService solicitudDeEliminacionService) {
    this.solicitudDeEliminacionService = solicitudDeEliminacionService;
  }

  @Scheduled(fixedRate = 60000 * 5) //5 min
  public void procesarSolicitudesDeEliminacion() {
    log.info("Procesamiento de solicitudes de eliminacion iniciado.");

    this.solicitudDeEliminacionService.procesarSolicitudesDeEliminacionAceptados()
        .doOnSuccess(v -> log.info("Procesamiento de solicitudes de eliminacion completado"))
        .doOnError(e -> log.error("Error en el procesamiento de solicitudes de eliminacion: {}", e.getMessage()))
        .subscribe();
  }
}
