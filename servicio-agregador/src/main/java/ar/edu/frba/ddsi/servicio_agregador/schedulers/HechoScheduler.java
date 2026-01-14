package ar.edu.frba.ddsi.servicio_agregador.schedulers;

import ar.edu.frba.ddsi.servicio_agregador.services.IHechosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
@Slf4j
public class HechoScheduler {
  private final IHechosService hechosService;
  private final CacheManager cacheManager;
  private Boolean actualizacionHechosEnProceso = true;

  public HechoScheduler(IHechosService hechosService, CacheManager cacheManager) {
    this.hechosService = hechosService;
      this.cacheManager = cacheManager;
  }

  /*@Scheduled(fixedRate = 60000) // cada 1 min
  public void obtenerHechosFuenteProxy() {
    this.hechosService.actualizarHechosProxyMetamapa();
  }*/
  @Scheduled(fixedRate = 60000 * 15) // cada 15 min
  @CacheEvict(value = "mapaHechos", allEntries = true)
  public void actualizarHechos() {
    //this.hechosService.actualizarHechos();
    this.hechosService.actualizarYCargarNuevosHechos()
        .doOnSuccess(v -> {
          log.info("Procesamiento de hechos completado. Limpiando caché...");

          // BORRADO MANUAL PARA EVITAR INCOSISTENCIA DE DATOS EN CASOS BORDER DE CACHE SE LLENA CON DATOS VIEJOS
          // Y JUSTO SE ACTUALIZAN LA BD CON LOS NUEVOS HECHOS
          // Solo borramos si la actualización de la DB fue exitosa
          if (cacheManager.getCache("mapaHechos") != null) {
            Objects.requireNonNull(cacheManager.getCache("mapaHechos")).clear();
            log.info("--- SCHEDULER: Caché 'mapaHechos' refrescada ---");
          }
        })
        .doOnError(e -> log.error("Error en el procesamiento de hechos: {}", e.getMessage()))
        .subscribe();
    actualizacionHechosEnProceso = false;
  }

  // todos los dias a las 3am
  @Scheduled(cron = "0 0 3 * * *")
  public void aplicarAlgoritmoDeConsenso() {
    log.info("Aplicacion de algoritmos de hechos en proceso.");
    this.hechosService.aplicarAlgoritmoDeConsenso();
    log.info("Aplicacion de algoritmos de hechos finalizado.");
  }

  @Scheduled(fixedRate = 60000 * 10) // cada 10 min
  public void cargarProvincias(){
    if(actualizacionHechosEnProceso) {
      log.warn("Actualización de hechos en proceso. Se pospone la carga de provincias.");
      return;
    }
    this.hechosService.cargarProvinciasEnHechosSinUbicacion();
    actualizacionHechosEnProceso = true;
  }
}
