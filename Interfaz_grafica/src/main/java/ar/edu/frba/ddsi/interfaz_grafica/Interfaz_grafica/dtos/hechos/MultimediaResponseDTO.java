package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.dtos.hechos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MultimediaResponseDTO {
  private String rutaArchivo;
  private String tipoArchivo;
}
