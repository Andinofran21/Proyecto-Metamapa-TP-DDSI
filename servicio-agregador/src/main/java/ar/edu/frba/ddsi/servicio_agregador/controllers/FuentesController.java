package ar.edu.frba.ddsi.servicio_agregador.controllers;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.OrigenFuenteDTO;
import ar.edu.frba.ddsi.servicio_agregador.services.IFuentesService;
import ar.edu.frba.ddsi.servicio_agregador.services.IHechosService;
import ar.edu.frba.ddsi.servicio_agregador.services.impl.HechosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/agregador/fuentes")
public class FuentesController {
  private IFuentesService fuentesService;
  private IHechosService  hechosService;

  public FuentesController(IFuentesService fuentesService) {
    this.fuentesService = fuentesService;
  }

  @GetMapping
  public ResponseEntity<List<OrigenFuenteDTO>> getAllFuentes() {
    List<OrigenFuenteDTO> fuentes = this.fuentesService.obtenerTodasLasFuentes();
    return ResponseEntity.ok(fuentes);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminarFuente(@PathVariable Long id) {
    this.hechosService.eliminarHechosPorFuente(id);
    this.fuentesService.eliminarFuente(id);
    return ResponseEntity.noContent().build();
  }
}
