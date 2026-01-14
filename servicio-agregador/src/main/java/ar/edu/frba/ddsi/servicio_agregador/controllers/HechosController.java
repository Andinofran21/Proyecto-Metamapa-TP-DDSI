package ar.edu.frba.ddsi.servicio_agregador.controllers;

import ar.edu.frba.ddsi.servicio_agregador.models.dtos.external.OrigenFuenteDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.input.HechoFilterDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.CategoriaOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.HechoMapaDTO;
import ar.edu.frba.ddsi.servicio_agregador.models.dtos.output.HechoOutputDTO;
import ar.edu.frba.ddsi.servicio_agregador.services.IHechosService;
import ar.edu.frba.ddsi.servicio_agregador.services.impl.HechosService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/agregador/hechos")
public class HechosController {
  private IHechosService hechosService;

  public HechosController(IHechosService hechosService) {
    this.hechosService = hechosService;
  }

  //temporal por ahi conviene con seederService
  @GetMapping("/inicializar")
  public boolean inicializarDatos() {
    this.hechosService.actualizarYCargarNuevosHechos();
    return true;
  }

  @GetMapping
  public ResponseEntity<Page<HechoOutputDTO>> getHechos(
      @RequestParam(defaultValue = "false") Boolean navegacionCurada,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaDesde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHasta,
      @RequestParam(required = false) String provincia,
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) String titulo,
      @RequestParam(required = false) Long fuenteId,
      // Paginación
      @PageableDefault(size = 12, sort = "id", direction = Sort.Direction.ASC)
      Pageable pageable) {
    // 1. Crear el DTO de filtro
    HechoFilterDTO filtro = HechoFilterDTO.builder()
        .navegacionCurada(navegacionCurada)
        .fechaDesde(fechaDesde)
        .fechaHasta(fechaHasta)
        .provincia(provincia)
        .categoriaId(categoriaId)
        .fuenteId(fuenteId)
        .titulo(titulo)
        .build();

    return ResponseEntity.ok(this.hechosService.getHechosPaginados(filtro, pageable));
  }

  @GetMapping("/{id}")
  public ResponseEntity<HechoOutputDTO> getHechoById(@PathVariable Long id) {
    return ResponseEntity.ok(this.hechosService.getHechoById(id));
  }

  @GetMapping("/provincias")
  public ResponseEntity<List<String>> getProvincias() {
    return ResponseEntity.ok(this.hechosService.getProvinciasDeHechos());
  }

  @GetMapping("/categorias")
  public ResponseEntity<List<CategoriaOutputDTO>> getCategorias() {
    return ResponseEntity.ok(this.hechosService.getCategoriasDeHechos());
  }

  @GetMapping("/mapa")
  @Cacheable(value = "mapaHechos")
  public ResponseEntity<List<HechoMapaDTO>> getHechosParaMapa() {
    return ResponseEntity.ok(this.hechosService.getHechosParaMapa());
  }

}
