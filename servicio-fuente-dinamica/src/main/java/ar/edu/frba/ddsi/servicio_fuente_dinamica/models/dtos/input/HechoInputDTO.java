package ar.edu.frba.ddsi.servicio_fuente_dinamica.models.dtos.input;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor // <--- AGREGAR ESTO (Vital para Jackson)
@AllArgsConstructor
public class HechoInputDTO {
  @NonNull
  private String titulo;
  @NonNull
  private String descripcion;
  @NonNull
  private String categoria;
  @NonNull
  private Double latitud;
  @NonNull
  private Double longitud;
  private List<Long> archivosMultimedia;
  @NonNull
  private LocalDateTime fechaAcontecimiento;
  private Long idContribuyente; // null si es anónimo
  private List<String> etiquetas;
}