package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.usuarios;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UsuarioInputDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String contrasenia;
    private LocalDate fecha_nacimiento;
}
