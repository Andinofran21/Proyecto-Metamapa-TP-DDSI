package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.controllers;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.CategoriaOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.FiltroHechosDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.FuenteOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.HechoOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.dinamica.HechoDinamicaInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.solicitudes.SolicitudEliminacionInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.DuplicateHechoException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.exceptions.ValidationException;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.ColeccionService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.HechosService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionCategoriasService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
@RequestMapping("/hechos")
public class HechoController {
  private final HechosService hechosService;
  private final ColeccionService coleccionService;
  private GestionCategoriasService categoriasService;

  public HechoController(HechosService hechosService, ColeccionService coleccionService, GestionCategoriasService categoriasService) {
    this.hechosService = hechosService;
    this.coleccionService = coleccionService;
    this.categoriasService = categoriasService;
  }

  @GetMapping("/nuevo")
  @PreAuthorize("hasRole('ADMIN, SUPER_ADMIN, CONTRIB')")
  public String mostrarFormularioCrear(Model model) {
    List<CategoriaOutputDTO> categoriasDisponibles = this.categoriasService.obtenerTodasLasCategorias();

    model.addAttribute("hecho", new HechoDinamicaInputDTO());
    model.addAttribute("titulo", "Crear Nuevo Hecho");
    model.addAttribute("categoriasDisponibles", categoriasDisponibles);
    return "hechos/crear-hecho";
  }

  @PostMapping("/crear")
  @PreAuthorize("hasRole('ADMIN, SUPER_ADMIN, CONTRIB')")
  public String crearHecho(@ModelAttribute("hecho") HechoDinamicaInputDTO hechoDTO,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes,
                           HttpSession session) {
    try {
      Long userId = (Long) session.getAttribute("idUsuario");
      if(userId != null) {
        hechoDTO.setIdContribuyente(userId);
      }
      hechosService.crearHecho(hechoDTO);
      redirectAttributes.addFlashAttribute("mensaje", "Hecho creado exitosamente, lo podes ver cuando se actualicen los hechos cada 5 minutos.");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");
      return "redirect:/usuarios/mis-contribuciones";
    } catch (DuplicateHechoException ex) {
      bindingResult.rejectValue("titulo", "error.titulo", ex.getMessage());
      cargarDatosFormulario(model);
      return "hechos/crear-hecho";
    } catch (ValidationException e) {
      convertirValidationExceptionABindingResult(e, bindingResult);
      cargarDatosFormulario(model);
      return "hechos/crear-hecho";
    } catch (Exception e) {
      model.addAttribute("error", "Error al crear el hecho: " + e.getMessage());
      cargarDatosFormulario(model);
      return "redirect:/home/404";
    }
  }


  @PostMapping("/eliminar/{id}")
  public String eliminarHecho(@ModelAttribute("id") Long id,
                              RedirectAttributes redirectAttributes) {
    try {
      hechosService.eliminarHecho(id);
      redirectAttributes.addFlashAttribute("mensaje", "Hecho eliminado exitosamente");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");
      return "redirect:/hechos";
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el hecho: " + e.getMessage());
      redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
      return "redirect:/hechos";
    }
  }

  @PreAuthorize("permitAll()")
  @GetMapping("/detalle/{id}")
  public String verDetalleHecho(@PathVariable Long id,
                                @RequestParam(required = false) String source,    // Nuevo parámetro
                                @RequestParam(required = false) Long sourceId,
                                Model model) {
    // Llamás al servicio para obtener el hecho
    HechoOutputDTO hecho = hechosService.obtenerHechoPorId(id);
    if (hecho.getArchivosMultimedia() != null) {
      hecho.getArchivosMultimedia().stream().filter(m -> m.getTipoArchivo().startsWith("image")).findFirst()
          .ifPresentOrElse(
              img -> model.addAttribute("imagenPortada", img.getRutaArchivo()),
              () -> model.addAttribute("imagenPortada", "/images/default-image.png")
          );
    }

    String backUrl = "/metamapa";
    String backText = "Volver al menu";

    if ("coleccion".equals(source) && sourceId != null) {
      backUrl = "/colecciones/" + sourceId;
      backText = "Volver a la Colección";
    } else if ("mapa".equals(source)) {
      if (sourceId != null) {
        // Si venimos del mapa de una colección específica
        backUrl = "/hechos/mapa?coleccionId=" + sourceId;
        backText = "Volver al Mapa de la Colección";
      } else {
        // Mapa general
        backUrl = "/hechos/mapa";
        backText = "Volver al Mapa";
      }
    }

    // Agregamos los atributos al modelo
    model.addAttribute("backUrl", backUrl);
    model.addAttribute("backText", backText);

    model.addAttribute("hecho", hecho);
    model.addAttribute("titulo", "Detalle del Hecho");
    SolicitudEliminacionInputDTO solicitud = new SolicitudEliminacionInputDTO();
    solicitud.setId_hecho(id); // Cargamos el ID del hecho en la solicitud
    model.addAttribute("solicitud", solicitud);

    return "hechos/detalle-hecho";
  }


  @PostMapping("/solicitar-eliminacion")
  public String procesarSolicitudEliminacion(
      @ModelAttribute("solicitud") SolicitudEliminacionInputDTO solicitud,
      RedirectAttributes redirectAttributes) {
    try {
      hechosService.crearSolicitudEliminacion(solicitud);
      redirectAttributes.addFlashAttribute("mensaje",
          "✅ Solicitud de eliminación enviada exitosamente. Será revisada por un administrador.");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");

      return "redirect:/hechos/detalle/" + solicitud.getId_hecho();
    } catch (RuntimeException e) {

      redirectAttributes.addFlashAttribute("mensaje",
          "❌ Error al enviar la solicitud: " + e.getMessage());
      redirectAttributes.addFlashAttribute("tipoMensaje", "danger");

      return "redirect:/hechos/detalle/" + solicitud.getId_hecho();
    } catch (Exception e) {

      redirectAttributes.addFlashAttribute("mensaje",
          "❌ Error inesperado al procesar la solicitud. Por favor, intente nuevamente.");
      redirectAttributes.addFlashAttribute("tipoMensaje", "danger");

      return "redirect:/hechos/detalle/" + solicitud.getId_hecho();
    }
  }

  @GetMapping("/mapa")
  public String verMapa(
      @RequestParam(required = false) Long coleccionId,
      @RequestParam(required = false) Long hechoId,
      Model model) {

    model.addAttribute("cssExtra", "hechos/mapa");
    model.addAttribute("extraJs", "hechos/mapa");

    model.addAttribute("coleccionId", coleccionId);
    model.addAttribute("hechoId", hechoId);

    List<HechoOutputDTO> listaHechos;

    try {
      if (coleccionId != null) {
        model.addAttribute("titulo", "Mapa de la Colección");
        Pageable pageable = PageRequest.of(0, 10000);
        FiltroHechosDTO filtro = FiltroHechosDTO.builder().build();

        listaHechos = coleccionService.obtenerHechosPaginadosDeColeccion(coleccionId, filtro, pageable).getContent();

      } else if (hechoId != null) {
        model.addAttribute("titulo", "Ubicación del Hecho");
        HechoOutputDTO hecho = hechosService.obtenerHechoPorId(hechoId);
        listaHechos = List.of(hecho);

      } else {
        model.addAttribute("titulo", "Mapa Global de Hechos");
        listaHechos = hechosService.obtenerTodos();
      }
    } catch (Exception e) {
      listaHechos = List.of();
      System.err.println("Error recuperando datos para el mapa: " + e.getMessage());
    }

    model.addAttribute("listaHechos", listaHechos);

    return "hechos/mapa";
  }


  @GetMapping("/admin/importar")
  public String vistaImportar(Model model) {
    model.addAttribute("titulo", "Importar Hechos");
    return "admin/importar";
  }

  @PostMapping("/admin/importar")
  public String procesarImportacion(@RequestParam("file") MultipartFile file, RedirectAttributes attr, RedirectAttributes redirectAttributes) {
    try {
      hechosService.importarCsv(file);
      attr.addFlashAttribute("success", "Archivo subido. El procesamiento continuará en segundo plano.");
      redirectAttributes.addFlashAttribute("mensaje", "Csv Importado con con éxito");
      redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    } catch (Exception e) {
      attr.addFlashAttribute("error", "Error: " + e.getMessage());
    }
    return "redirect:/hechos/admin/importar";
  }


  @GetMapping("/admin/solicitudes")
  public String vistaSolicitudes(Model model) {
    model.addAttribute("titulo", "Gestion Solicitudes");
    model.addAttribute("solicitudes", hechosService.obtenerSolicitudes());
    return "admin/solicitudes";
  }

  @PostMapping("/admin/solicitudes/resolver")
  public String resolverSolicitud(@RequestParam Long id, @RequestParam boolean aceptado, RedirectAttributes attr) {
    try {
      hechosService.resolverSolicitud(id, aceptado);
      attr.addFlashAttribute("success", "Solicitud " + (aceptado ? "aprobada" : "rechazada") + ".");
    } catch (Exception e) {
      attr.addFlashAttribute("error", "Error: " + e.getMessage());
    }
    return "redirect:/hechos/admin/solicitudes";
  }

  // --- 3. PANTALLA: FUENTES (Estilo Gestión) ---
  @GetMapping("/admin/fuentes")
  public String vistaFuentes(Model model) {
    model.addAttribute("titulo", "Fuentes");
    model.addAttribute("fuentes", hechosService.obtenerFuentes());
    model.addAttribute("nuevaFuente", new FuenteOutputDTO());
    return "admin/fuentes";
  }

  @PostMapping("/admin/fuentes/crear")
  public String crearFuente(@ModelAttribute FuenteOutputDTO fuente, RedirectAttributes attr) {
    try {
      hechosService.crearFuente(fuente);
      attr.addFlashAttribute("success", "Fuente creada.");
    } catch (Exception e) {
      attr.addFlashAttribute("error", "Error: " + e.getMessage());
    }
    return "redirect:/hechos/admin/fuentes";
  }

  @PostMapping("/admin/fuentes/eliminar")
  public String eliminarFuente(@RequestParam Long id, RedirectAttributes attr) {
    try {
      hechosService.eliminarFuente(id);
      attr.addFlashAttribute("success", "Fuente eliminada.");
    } catch (Exception e) {
      attr.addFlashAttribute("error", "Error al eliminar.");
    }
    return "redirect:/hechos/admin/fuentes";
  }


  private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult) {
    if (e.hasFieldErrors()) {
      e.getFieldErrors().forEach((field, error) -> bindingResult.rejectValue(field, "error." + field, error));
    }
  }

  private void cargarDatosFormulario(Model model) {
    List<CategoriaOutputDTO> categorias = hechosService.obtenerCategorias();
    model.addAttribute("categoriasDisponibles", categorias);
  }
}