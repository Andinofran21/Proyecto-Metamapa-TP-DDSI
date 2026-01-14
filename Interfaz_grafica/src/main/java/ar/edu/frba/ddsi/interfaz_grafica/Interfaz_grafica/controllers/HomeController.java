package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.controllers;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.colecciones.ColeccionOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.ColeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class HomeController {
  private ColeccionService coleccionService;

  public HomeController(ColeccionService coleccionService) {
    this.coleccionService = coleccionService;
  }

  @GetMapping("/metamapa")
  public String home(Model model) {
    List<ColeccionOutputDTO> coleccionesDestacadas = this.coleccionService.obtenerColeccionesDestacadas();
    Boolean tieneImagen = coleccionesDestacadas.stream().anyMatch(c -> c.getImagen_url() != null && !c.getImagen_url().isEmpty());
    model.addAttribute("titulo", "MetaMapa");
    model.addAttribute("coleccionesDestacadas", coleccionesDestacadas);
    model.addAttribute("tieneImagen", tieneImagen);
    model.addAttribute("esLanding", true);



    return "landing/landing";
  }

  @GetMapping("/")
  public String landing(RedirectAttributes redirectAttributes) {
    redirectAttributes.addFlashAttribute("mensaje", "¡Bienvenido a MetaMapa!");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/metamapa";
  }

}
