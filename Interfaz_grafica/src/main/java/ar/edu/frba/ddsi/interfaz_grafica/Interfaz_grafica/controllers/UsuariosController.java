package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.controllers;

import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.estadisticas.ResumenDashboardDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos.HechoOutputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.rolesYPermisos.Rol;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.usuarios.UsuarioDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.usuarios.UsuarioInputDTO;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.DashService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.HechosService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.UsuariosService;
import ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.services.gestores.GestionUsuariosService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class UsuariosController {

    private final GestionUsuariosService gestionUsuariosService;
    private final UsuariosService usuariosService;
    private final DashService dashService;
    private HechosService hechosService;

    @Autowired
    public UsuariosController(GestionUsuariosService gestionUsuariosService, UsuariosService usuariosService, DashService dashService, HechosService hechosService) {
        this.gestionUsuariosService = gestionUsuariosService;
        this.usuariosService = usuariosService;
        this.dashService = dashService;
        this.hechosService = hechosService;
    }

    @GetMapping("/register")
    @PreAuthorize("permitAll()")
    public String crearUsuario(Model model) {
        model.addAttribute("titulo", "Registro de Usuario");
        model.addAttribute("usuario", new UsuarioDTO(Rol.CONTRIBUYENTE));
        return "register";
    }

    @PostMapping("/crear")
    public String crearUsuario(@ModelAttribute("usuario") UsuarioDTO usuarioDTO,
                                @RequestParam("confirmPassword") String confirmPassword,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            UsuarioDTO usuarioCreado = usuariosService.crearUsuario(usuarioDTO);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario creado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            // return "redirect:/usuarios/" + usuarioCreado.getId(); //TODO
            return "/login";
        }
        catch (Exception ex) {
            model.addAttribute("mensaje", ex.getMessage());
            model.addAttribute("tipoMensaje", "danger");
            model.addAttribute("titulo", "Registro de Usuario");
            return "register";
        }
    }

    @GetMapping("/perfil")
    @PreAuthorize("isAuthenticated()")
    public String verPerfil(Model model) {
        UsuarioDTO usuario = gestionUsuariosService.obtenerMiPerfil();
        if (usuario == null) {
            return "redirect:/login";
        }

        // TODO agregar los hechos que cargó el usuario. Si dinamica está caido, try catchear el error
        model.addAttribute("usuario", usuario);
        model.addAttribute("titulo", "Mi Perfil");

        return "usuario/perfil";
    }

    @GetMapping("/perfil/editar")
    @PreAuthorize("isAuthenticated()")
    public String editarPerfil(Model model) {
        UsuarioDTO usuario = gestionUsuariosService.obtenerMiPerfil();
        if (usuario == null) {
            return "redirect:/login";
        }

        usuario.setContrasenia(null);

        model.addAttribute("usuario", usuario);
        model.addAttribute("titulo", "Editar Perfil");

        return "usuario/editar_perfil";
    }

    @PostMapping("/perfil/editar")
    @PreAuthorize("isAuthenticated()")
    public String guardarPerfil(@ModelAttribute("usuario") UsuarioInputDTO usuarioDTO,
                                @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                                RedirectAttributes redirectAttributes) {

        // Validación de contraseña
        if (usuarioDTO.getContrasenia() != null && !usuarioDTO.getContrasenia().isEmpty()) {
            if (!usuarioDTO.getContrasenia().equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("mensajeError", "Las contraseñas no coinciden.");
                return "redirect:/usuarios/perfil/editar";
            }
        } else {
            // la ponemos en null para que el back no la actualice
            usuarioDTO.setContrasenia(null);
        }

        if(usuarioDTO.getApellido().trim().isEmpty()){
            usuarioDTO.setApellido(null);
        }

        try {
            gestionUsuariosService.actualizarMiPerfil(usuarioDTO);
            redirectAttributes.addFlashAttribute("mensajeExito", "¡Perfil actualizado con éxito!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al actualizar: " + e.getMessage());
            return "redirect:/usuarios/perfil/editar";
        }
        return "redirect:/usuarios/perfil";
    }

  @PreAuthorize("hasAnyRole('CONTRIBUYENTE,ADMIN,SUPER_ADMIN')")
  @GetMapping("/mis-contribuciones")
  public String verHechosPorUsuario(HttpSession session, Model model) {
    try {
      Long userId = (Long) session.getAttribute("idUsuario");
      if (userId == null) {
        return "redirect:/login";
      }

      List<HechoOutputDTO> hechosUsuario = this.hechosService.obtenerHechosPorUsuario(userId);
      model.addAttribute("hechosUsuario", hechosUsuario);
      model.addAttribute("titulo", "Hechos del Usuario");
      return "usuario/hechos-usuario";
    } catch (Exception e) {
      model.addAttribute("error", "Error al cargar los hechos del usuario: " + e.getMessage());
      return "redirect:/home/404";
    }
  }


    @GetMapping("/admin/resumen")
    public String verResumenActividad(Model model) {
        model.addAttribute("titulo", "Resumen de Actividad");

        // Obtenemos los datos
        ResumenDashboardDTO resumen = dashService.obtenerResumenDashboard();

        model.addAttribute("resumen", resumen);

        return "admin/resumen";
    }

}
