package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.controllers;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaCategoriaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaColeccionDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaHechosCategoriaDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.EstadisticaSpamDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionEstadisticasService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/estadisticas")
public class EstadisticasController {

    private final GestionEstadisticasService gestionEstadisticasService;

    public EstadisticasController(GestionEstadisticasService gestionEstadisticasService) {
        this.gestionEstadisticasService = gestionEstadisticasService;
    }

    @GetMapping
    public String verEstadisticas(Model model) {
        List<EstadisticaColeccionDTO> estColecciones = gestionEstadisticasService.obtenerEstadisticasColeccion();
        List<EstadisticaCategoriaDTO> estCategorias = gestionEstadisticasService.obtenerEstadisticasCategoria();
        EstadisticaHechosCategoriaDTO estCatMasHechos = gestionEstadisticasService.obtenerCategoriaConMasHechos();
        EstadisticaSpamDTO estSpam = gestionEstadisticasService.obtenerEstadisticasSpam();

        model.addAttribute("titulo", "Panel de Estadísticas");
        model.addAttribute("estColecciones", estColecciones);
        model.addAttribute("estCategorias", estCategorias);
        model.addAttribute("estCatMasHechos", estCatMasHechos);
        model.addAttribute("estSpam", estSpam);
        model.addAttribute("urlExportarColecciones", gestionEstadisticasService.getUrlExportarColecciones());
        model.addAttribute("urlExportarCategorias", gestionEstadisticasService.getUrlExportarCategorias());

        return "estadisticas/estadisticas";
    }

    @GetMapping("/colecciones")
    public String verTodasEstadisticasColecciones(Model model) {
        List<EstadisticaColeccionDTO> estColecciones = gestionEstadisticasService.obtenerTodasEstadisticasColeccion();

        model.addAttribute("titulo", "Todas las Estadísticas de Colecciones");
        model.addAttribute("estColecciones", estColecciones);
        model.addAttribute("urlExportarColecciones", gestionEstadisticasService.getUrlExportarColecciones());

        return "estadisticas/estadisticas-colecciones";
    }


    @GetMapping("/categorias")
    public String verTodasEstadisticasCategorias(Model model) {
        List<EstadisticaCategoriaDTO> estCategorias = gestionEstadisticasService.obtenerTodasEstadisticasCategoria();

        model.addAttribute("titulo", "Todas las Estadísticas de Categorías");
        model.addAttribute("estCategorias", estCategorias);
        model.addAttribute("urlExportarCategorias", gestionEstadisticasService.getUrlExportarCategorias());

        return "estadisticas/estadisticas-categoria";
    }
}