package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HechoOutputDTO {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private UbicacionDto ubicacion;
  private LocalDateTime fechaCreacion;
  private LocalDateTime fechaAcontecimiento;
  private List<MultimediaResponseDTO> archivosMultimedia;
  private List<String> etiquetas;
  private OrigenFuenteDTO origen;

  public String getImagenPortada() {
    if (this.archivosMultimedia != null && !this.archivosMultimedia.isEmpty()) {
      // Buscamos el primer archivo que sea de tipo imagen
      return this.archivosMultimedia.stream()
          .filter(m -> m.getTipoArchivo() != null && m.getTipoArchivo().startsWith("image"))
          .map(MultimediaResponseDTO::getRutaArchivo) // O el nombre del campo que tenga la URL
          .findFirst()
          .orElse("/images/landing/mapa.png"); // Si hay multimedia pero no son imágenes (ej. solo videos)
    }
    // Si la lista es nula o vacía
    return "/images/landing/mapa.png";
  }
}
