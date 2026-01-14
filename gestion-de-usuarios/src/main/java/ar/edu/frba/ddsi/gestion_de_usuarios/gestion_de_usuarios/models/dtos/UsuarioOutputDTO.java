package ar.edu.frba.ddsi.gestion_de_usuarios.gestion_de_usuarios.models.dtos;

import ar.edu.frba.ddsi.gestion_de_usuarios.gestion_de_usuarios.models.entities.usuarios.Permiso;
import ar.edu.frba.ddsi.gestion_de_usuarios.gestion_de_usuarios.models.entities.usuarios.TipoRol;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Builder
@Data
public class UsuarioOutputDTO {
  private Long id;
  private String nombre;
  private String apellido;
  private String email;
  private LocalDate fecha_nacimiento;
  private TipoRol rol;
  private List<Permiso> permisos;
}
