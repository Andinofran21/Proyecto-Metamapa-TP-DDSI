package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.controllers;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.PageColeccionDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ProvinciaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.TipoAlgoritmoConsenso;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.TipoCriterio;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.FiltroHechosDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.OrigenFuenteDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.PageHechoDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.NotFoundException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.ValidationException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.ColeccionService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionCategoriasService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionFuentesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/colecciones")
public class ColeccionController {
  private ColeccionService coleccionService;

  @Autowired
  private GestionCategoriasService categoriasService;

  @Autowired
  private GestionFuentesService fuentesService;


  public ColeccionController(ColeccionService coleccionService) {
    this.coleccionService = coleccionService;
  }

  @GetMapping
  @PreAuthorize("permitAll()")
  public String listarColecciones(
      @RequestParam(defaultValue = "0") Integer page, // valor por defecto = 1
      @RequestParam(defaultValue = "12") Integer size,
      @RequestParam(defaultValue = "id") String sortBy,
      @RequestParam(defaultValue = "asc") String sortDir,
      Model model) {

    /*// Convertimos a 0-based para Spring Data
    int page0 = page - 1;*/

    /*PageColeccionResponseDTO pageResponse = this.coleccionService.obtenerColeccionesPaginadoPersonalizado(page0, size, sortBy, sortDir);
    pageResponse.setPath("/colecciones");

    model.addAttribute("titulo", "Listado de Colecciones");
    model.addAttribute("colecciones", pageResponse.getContent());
    model.addAttribute("page", pageResponse);*/
    PageColeccionDTO pageResponse = this.coleccionService.obtenerColeccionesPaginado(page, size, sortBy, sortDir);
    model.addAttribute("titulo", "Listado de Colecciones");
    model.addAttribute("colecciones", pageResponse.getContent());
    model.addAttribute("page", pageResponse);

    return "colecciones/lista";
  }

  @GetMapping("/nuevo")
  @PreAuthorize("hasRole('ADMIN, SUPER_ADMIN')")
  public String mostrarFolmularioCrearColeccion(Model model) {
    List<CategoriaOutputDTO> categoriasDisponibles = this.categoriasService.obtenerTodasLasCategorias();
    List<OrigenFuenteDTO> fuentesDisponibles = this.fuentesService.obtenerTodasLasFuentes();
    List<String> provinciasDisponibles = this.coleccionService.obtenerProvincias();

    model.addAttribute("titulo", "Crear Nueva Colección");
    model.addAttribute("coleccion", new ColeccionInputDTO());
    model.addAttribute("algoritmosDeConsenso", TipoAlgoritmoConsenso.values());
    model.addAttribute("tiposCriterio", TipoCriterio.values());
    model.addAttribute("fuentesDisponibles", fuentesDisponibles);
    model.addAttribute("categoriasDisponibles", categoriasDisponibles);
    model.addAttribute("provinciasDisponibles", provinciasDisponibles);
    return "colecciones/crear";
  }

  @PostMapping("/crear")
  @PreAuthorize("hasRole('ADMIN')")
  public String crearColeccion(@ModelAttribute("coleccion") ColeccionInputDTO coleccionInputDTO,
                               Model model,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
    try {
      // Llama a tu servicio gestor para enviar el DTO al backend
      ColeccionOutputDTO coleccionDTO = this.coleccionService.crearColeccion(coleccionInputDTO);

      redirectAttributes.addFlashAttribute("mensaje", "Colección creada con éxito");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");
      return "redirect:/colecciones/" + coleccionDTO.getId().toString();
    }
    catch (ValidationException e){
      convertirValidationExceptionABindingResult(e, bindingResult);
      model.addAttribute("titulo", "Crear Nueva Colección");
      // Recargar datos necesarios para el formulario
      this.recargarFormularioConErrores(model);
      return "colecciones/crear";
    }
    catch (Exception e) {
      redirectAttributes.addFlashAttribute("mensaje", "Error al crear: " + e.getMessage());
      redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
      return "colecciones/crear";
    }
  }

  @PostMapping("/{id}/eliminar")
  @PreAuthorize("hasRole('ADMIN, SUPER_ADMIN')")
  public String eliminarColeccion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      this.coleccionService.eliminarColeccion(id);
      redirectAttributes.addFlashAttribute("mensaje", "Colección eliminada con éxito");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");
      return "redirect:/colecciones";

    }
    catch (NotFoundException ex) {
      redirectAttributes.addFlashAttribute("mensaje", ex.getMessage());
      return "redirect:/404";
    }
    catch (Exception e) {
      redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar la colección: " + e.getMessage());
      redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
      return "redirect:/colecciones/" + id;
    }
  }

  @GetMapping("/{id}/editar")
  @PreAuthorize("hasRole('ADMIN, SUPER_ADMIN')")
  public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
    try {
      ColeccionOutputDTO coleccionDTO = coleccionService.obtenerColeccionPorId(id);

      ColeccionInputDTO coleccionInputDTO = this.coleccionService.convertirADTODeInput(coleccionDTO);

      model.addAttribute("titulo", "Editar Colección");
      model.addAttribute("coleccion", coleccionInputDTO);

      this.recargarFormularioConErrores(model);

      return "colecciones/editar";
    }
    catch (NotFoundException ex) {
      redirectAttributes.addFlashAttribute("mensaje", ex.getMessage());
      return "redirect:/404";
    }
  }


  @PostMapping("/{id}/actualizar")
  @PreAuthorize("hasRole('ADMIN, SUPER_ADMIN')")
  public String actualizarColeccion(
      @PathVariable Long id,
      @ModelAttribute("coleccion") ColeccionInputDTO coleccionInputDTO,
      Model model,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    try {
      ColeccionOutputDTO coleccionActualizada = this.coleccionService.actualizarColeccion(id, coleccionInputDTO);

      redirectAttributes.addFlashAttribute("mensaje", "Colección actualizada con éxito");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");
      return "redirect:/colecciones/" + coleccionActualizada.getId().toString();
    }
    catch (ValidationException e){
      convertirValidationExceptionABindingResult(e, bindingResult);
      model.addAttribute("titulo", "Editar Colección");
      // Recargar datos necesarios para el formulario
      this.recargarFormularioConErrores(model);
      return "colecciones/editar";
    }
    catch (NotFoundException ex) {
      redirectAttributes.addFlashAttribute("mensaje", ex.getMessage());
      redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
      return "redirect:/404";
    }
    catch (Exception e) {
      redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar la colección: " + e.getMessage());
      redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
      return "redirect:/colecciones/" + id.toString() + "/editar";
    }
  }


  // Detalle de una coleccion
  @GetMapping("/{id}")
  @PreAuthorize("permitAll()")
  public String verDetalleDeColeccion(
      @PathVariable Long id, Model model,
      // Filtros de hechos
      @RequestParam(required = false, defaultValue = "false") Boolean navegacionCurada,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime fechaDesde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime fechaHasta,
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) String provincia,
      @RequestParam(required = false) Long fuenteId,
      // Paginación de hechos
      @PageableDefault(size = 12, page = 0) Pageable pageable
  ) {
    ColeccionOutputDTO coleccionOutputDTO = this.coleccionService.obtenerColeccionPorId(id);

    FiltroHechosDTO filtroHechos = FiltroHechosDTO.builder()
        .navegacionCurada(navegacionCurada)
        .fechaDesde(fechaDesde)
        .fechaHasta(fechaHasta)
        .categoriaId(categoriaId)
        .provincia(provincia)
        .fuenteId(fuenteId)
        .pageable(pageable)
        .build();

    PageHechoDTO pageHechos = coleccionService.obtenerHechosPaginadosDeColeccion(id, filtroHechos, pageable);

    // TODO cambiar para que los filtros muestren las opciones de provincias, categorias y fuentes disponibles en los hechos de la coleccion,
    //  no de todos los hechos del sistema. Podria haber un endpoint en el bacck que devuelva esas listas filtradas por coleccion.
    // Ej: GET /colecciones/{id}/hechos/provincias
    // Ej: GET /colecciones/{id}/hechos/categorias
    // Ej: GET /colecciones/{id}/hechos/fuentes

    List<ProvinciaDTO> provinciasDisponibles = coleccionService.getProvinciasDeColeccion(id);
    /*List<String> provinciasDisponibles = coleccionService.obtenerProvincias();*/
    List<CategoriaOutputDTO> categoriasDisponibles = coleccionService.obtenerCategoriasDeColeccion(id);

    /*List<String> fuentesDisponibles = Stream.of(Fuente.values())
        .map(Enum::toString)
        .filter(fuente -> pageHechos.getContent().stream()
            .anyMatch(hecho -> fuente.equalsIgnoreCase(hecho.getOrigen().getTipoFuente().toString())))
        .toList();*/

    List<OrigenFuenteDTO> fuentesDisponibles = coleccionOutputDTO.getFuentes();

    // Listas para los filtros
    model.addAttribute("provinciasDisponibles", provinciasDisponibles);
    model.addAttribute("categoriasDisponibles", categoriasDisponibles);
    model.addAttribute("fuentesDisponibles", fuentesDisponibles);

    model.addAttribute("titulo", "Detalle de la coleccion");
    model.addAttribute("coleccion", coleccionOutputDTO);
    model.addAttribute("page", pageHechos); // El objeto Page con los hechos
    // Añadimos el DTO "filtro" al modelo para que Thymeleaf pueda "recordar" los valores seleccionados en el formulario.
    model.addAttribute("filtro", filtroHechos);
    return "colecciones/detalle-coleccion";
  }

  /*@GetMapping("/{id}/hechos")
  @PreAuthorize("permitAll()")
  public String verHechosDeColeccion(@RequestParam Long id, Model model) {
    ColeccionDTO coleccionDTO = this.coleccionService.obtenerColeccionPorId(id);
    model.addAttribute("titulo", "Hechos de la Colección: " + coleccionDTO.getNombre());
    model.addAttribute("hechos", coleccionDTO.getHechos());
    return "colecciones/hechos_de_coleccion";
  }*/

  private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult) {
    if(e.hasFieldErrors()) {
      e.getFieldErrors().forEach((field, error) -> bindingResult.rejectValue(field, "error." + field, error));
    }
  }

  private void recargarFormularioConErrores(Model model) {
    List<CategoriaOutputDTO> categoriasDisponibles = this.categoriasService.obtenerTodasLasCategorias();
    List<OrigenFuenteDTO> fuentesDisponibles = this.fuentesService.obtenerTodasLasFuentes();
    List<String> provinciasDisponibles = this.coleccionService.obtenerProvincias();

    model.addAttribute("algoritmosDeConsenso", TipoAlgoritmoConsenso.values());
    model.addAttribute("tiposCriterio", TipoCriterio.values());
    model.addAttribute("fuentesDisponibles", fuentesDisponibles);
    model.addAttribute("categoriasDisponibles", categoriasDisponibles);
    model.addAttribute("provinciasDisponibles", provinciasDisponibles);
  }

}
